package com.example.data.repository

import com.example.data.local.StalkHistoryDao
import com.example.data.local.StalkHistoryEntity
import com.example.data.remote.NetworkModule
import com.example.data.remote.SearchApiResponse
import com.example.data.remote.StalkApiService
import com.example.data.remote.StalkResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.SocketTimeoutException

sealed class StalkResult {
    data class Success(val data: StalkResponse, val fromLocalCache: Boolean) : StalkResult()
    data class Error(val message: String) : StalkResult()
}

sealed class SearchResult {
    data class Success(
        val payload: SearchApiResponse,
        val fallbackFrom: String? = null,
        val fallbackUsed: String? = null,
    ) : SearchResult()

    data class Error(val message: String) : SearchResult()
}

class StalkRepository(
    private val apiService: StalkApiService,
    private val historyDao: StalkHistoryDao,
) {
    private val responseAdapter = NetworkModule.moshi.adapter(StalkResponse::class.java)
    private val searchAdapter = NetworkModule.moshi.adapter(SearchApiResponse::class.java)

    val historyFlow: Flow<List<StalkHistoryEntity>> = historyDao.observeAll()

    suspend fun searchPlayers(
        query: String,
        limit: Int = 50,
    ): SearchResult = withContext(Dispatchers.IO) {
        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty()) {
            return@withContext SearchResult.Error("Masukkan nickname atau User ID untuk mencari.")
        }

        val cappedLimit = limit.coerceIn(1, 50)
        val candidates = buildSearchCandidates(cleanQuery)
        var lastError: String? = null
        var sawEmptySuccess = false

        for ((index, candidate) in candidates.withIndex()) {
            val isFallback = index > 0
            try {
                val response = apiService.searchPlayers(
                    query = candidate,
                    limit = cappedLimit,
                )
                val bodyString = response.body()?.string()
                    ?: response.errorBody()?.string()
                    ?: ""

                if (!response.isSuccessful) {
                    val parsedErr = try {
                        if (bodyString.isNotBlank()) searchAdapter.fromJson(bodyString) else null
                    } catch (_: Exception) {
                        null
                    }
                    lastError = parsedErr?.message
                        ?: parsedErr?.error
                        ?: "Pencarian gagal (HTTP ${response.code()})."
                    continue
                }

                if (bodyString.isBlank()) {
                    lastError = "Respon pencarian kosong."
                    continue
                }

                val parsed = searchAdapter.fromJson(bodyString)
                if (parsed == null) {
                    lastError = "Format hasil pencarian tidak dapat dibaca."
                    continue
                }

                if (!parsed.ok) {
                    val serverMsg = parsed.message ?: parsed.error ?: ""
                    if (isPlayerNotFoundMessage(serverMsg)) {
                        sawEmptySuccess = true
                    } else {
                        lastError = serverMsg.ifBlank { "Gagal mencari pemain." }
                    }
                    continue
                }

                if (parsed.results.isNotEmpty()) {
                    val rankedResults = if (isFallback) {
                        parsed.results.sortedByDescending { item ->
                            val nick = item.nickname
                            when {
                                nick.equals(cleanQuery, ignoreCase = true) -> 3
                                nick.contains(cleanQuery, ignoreCase = true) -> 2
                                nick.contains(candidate, ignoreCase = true) -> 1
                                else -> 0
                            }
                        }
                    } else {
                        parsed.results
                    }
                    return@withContext SearchResult.Success(
                        payload = parsed.copy(results = rankedResults),
                        fallbackFrom = if (isFallback) cleanQuery else null,
                        fallbackUsed = if (isFallback) candidate else null,
                    )
                }

                sawEmptySuccess = true
            } catch (_: SocketTimeoutException) {
                lastError = "Koneksi pencarian habis waktu (timeout). Silakan coba lagi."
            } catch (_: IOException) {
                return@withContext SearchResult.Error("Tidak dapat terhubung ke server pencarian. Periksa internet kamu.")
            } catch (e: Exception) {
                lastError = "Kesalahan pencarian: ${e.localizedMessage ?: "Tidak diketahui"}"
            }
        }

        if (sawEmptySuccess || isPlayerNotFoundMessage(lastError.orEmpty())) {
            return@withContext SearchResult.Success(
                payload = SearchApiResponse(
                    ok = true,
                    query = cleanQuery,
                    totalFound = 0,
                    total = 0,
                    results = emptyList(),
                ),
            )
        }

        SearchResult.Error(lastError ?: "Terjadi kesalahan saat mencari pemain.")
    }

    private fun isPlayerNotFoundMessage(message: String): Boolean {
        val m = message.lowercase()
        return m.contains("tidak ada balasan dari server game") ||
            m.contains("not found") ||
            m.contains("tidak ditemukan") ||
            m.contains("no results") ||
            m.contains("kosong")
    }

    private fun buildSearchCandidates(rawQuery: String): List<String> {
        val list = mutableListOf(rawQuery)
        val spaced = rawQuery
            .replace(Regex("[^\\p{L}\\p{N}\\s]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        if (spaced.length >= 2 && !list.any { it.equals(spaced, ignoreCase = true) }) {
            list.add(spaced)
        }
        val compact = rawQuery
            .replace(Regex("[^\\p{L}\\p{N}]+"), "")
            .trim()
        if (compact.length >= 2 && !list.any { it.equals(compact, ignoreCase = true) }) {
            list.add(compact)
        }
        val tokens = rawQuery
            .split(Regex("[^\\p{L}\\p{N}]+"))
            .map { it.trim() }
            .filter { it.length >= 2 }
            .sortedByDescending { it.length }
        for (token in tokens) {
            if (!list.any { it.equals(token, ignoreCase = true) }) {
                list.add(token)
            }
        }
        return list.take(4)
    }

    suspend fun fetchAccount(
        userId: String,
        zone: String,
        forceRefresh: Boolean = false,
        saveToHistory: Boolean = true,
    ): StalkResult = withContext(Dispatchers.IO) {
        val cleanId = userId.trim()
        val cleanZone = zone.trim()
        val key = "${cleanId}_$cleanZone"

        val existing = historyDao.getByKey(key)

        try {
            val response = apiService.stalkAccount(cleanId, cleanZone)
            val bodyString = response.body()?.string()
                ?: response.errorBody()?.string()
                ?: ""

            if (!response.isSuccessful) {
                val parsedError = try {
                    if (bodyString.isNotBlank()) responseAdapter.fromJson(bodyString) else null
                } catch (_: Exception) {
                    null
                }
                val errorText = parsedError?.message
                    ?: parsedError?.error
                    ?: "Server mengembalikan status HTTP ${response.code()}."
                return@withContext StalkResult.Error(errorText)
            }

            if (bodyString.isBlank()) {
                return@withContext StalkResult.Error("Respon dari server kosong.")
            }

            val parsed = responseAdapter.fromJson(bodyString)
                ?: return@withContext StalkResult.Error("Format data dari server tidak dapat dibaca.")

            if (!parsed.ok || parsed.profile == null) {
                val msg = parsed.message
                    ?: parsed.error
                    ?: "Akun dengan ID $cleanId ($cleanZone) tidak ditemukan."
                return@withContext StalkResult.Error(msg)
            }

            if (saveToHistory) {
                val profile = parsed.profile
                val entity = StalkHistoryEntity(
                    accountKey = key,
                    userId = cleanId,
                    zone = cleanZone,
                    nickname = profile.nickname,
                    avatarUrl = profile.avatar,
                    rank = profile.rank,
                    level = profile.level,
                    skinsTotal = profile.skinsTotal,
                    regionCode = profile.regionCode,
                    isFavorite = existing?.isFavorite ?: false,
                    lastCheckedAt = System.currentTimeMillis(),
                    cachedJson = bodyString,
                )
                historyDao.upsert(entity)
            }
            StalkResult.Success(data = parsed, fromLocalCache = false)
        } catch (_: SocketTimeoutException) {
            if (!forceRefresh && existing != null) {
                parseSnapshot(existing)?.let {
                    return@withContext StalkResult.Success(data = it, fromLocalCache = true)
                }
            }
            StalkResult.Error("Koneksi habis waktu (timeout). Server mungkin sedang sibuk, silakan coba lagi.")
        } catch (_: IOException) {
            if (!forceRefresh && existing != null) {
                parseSnapshot(existing)?.let {
                    return@withContext StalkResult.Success(data = it, fromLocalCache = true)
                }
            }
            StalkResult.Error("Tidak dapat terhubung ke server. Periksa koneksi internet kamu.")
        } catch (e: Exception) {
            StalkResult.Error("Gagal memproses data: ${e.localizedMessage ?: "Kesalahan tidak diketahui"}")
        }
    }

    suspend fun loadCachedSnapshot(entity: StalkHistoryEntity): StalkResult = withContext(Dispatchers.IO) {
        val parsed = parseSnapshot(entity)
        if (parsed != null) {
            StalkResult.Success(data = parsed, fromLocalCache = true)
        } else {
            fetchAccount(entity.userId, entity.zone, forceRefresh = true)
        }
    }

    fun parseSnapshot(entity: StalkHistoryEntity): StalkResponse? {
        return try {
            responseAdapter.fromJson(entity.cachedJson)?.takeIf { it.ok && it.profile != null }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun toggleFavorite(userId: String, zone: String, currentFavorite: Boolean) {
        withContext(Dispatchers.IO) {
            historyDao.setFavorite("${userId.trim()}_${zone.trim()}", !currentFavorite)
        }
    }

    suspend fun deleteHistory(accountKey: String) {
        withContext(Dispatchers.IO) {
            historyDao.deleteByKey(accountKey)
        }
    }

    suspend fun clearAllHistory() {
        withContext(Dispatchers.IO) {
            historyDao.clearAll()
        }
    }
}
