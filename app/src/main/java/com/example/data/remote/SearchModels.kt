package com.example.data.remote

import com.squareup.moshi.Json

data class SearchApiResponse(
    val ok: Boolean = false,
    val query: String = "",
    val type: String? = null,
    val zone: String? = null,
    @Json(name = "total_found") val totalFound: Int = 0,
    val total: Int = 0,
    val results: List<SearchPlayerItem> = emptyList(),
    val cached: Boolean = false,
    val version: String? = null,
    val ms: Long? = null,
    val error: String? = null,
    val message: String? = null,
)

data class SearchPlayerItem(
    @Json(name = "player_id") val playerId: Long = 0L,
    val server: Long = 0L,
    val zone: Long = 0L,
    val nickname: String = "Tanpa Nama",
    val level: Int = 0,
    val bio: String? = null,
    @Json(name = "country_code") val countryCode: String? = null,
    val country: String? = null,
    @Json(name = "face_id") val faceId: Int? = null,
    @Json(name = "avatar_hero") val avatarHero: String? = null,
    @Json(name = "avatar_hero_url") val avatarHeroUrl: String? = null,
    @Json(name = "avatar_upload") val avatarUpload: String? = null,
    val avatar: String? = null,
    @Json(name = "avatar_source") val avatarSource: String? = null,
    @Json(name = "avatar_is_hd") val avatarIsHd: Boolean = false,
    @Json(name = "current_rank") val currentRank: String? = null,
    @Json(name = "current_rank_points") val currentRankPoints: Int = 0,
    @Json(name = "highest_rank") val highestRank: String? = null,
    @Json(name = "highest_rank_points") val highestRankPoints: Int = 0,
    @Json(name = "skin_count") val skinCount: Int = 0,
    val squad: SearchSquadInfo? = null,
    @Json(name = "last_active") val lastActive: String? = null,
    @Json(name = "last_active_ago") val lastActiveAgo: String? = null,
    @Json(name = "last_logout_ts") val lastLogoutTs: Long? = null,
) {
    val resolvedZone: Long
        get() = if (zone > 0L) zone else server

    val resolvedAvatar: String?
        get() = avatar?.takeIf { it.isNotBlank() }
            ?: avatarUpload?.takeIf { it.isNotBlank() }
            ?: avatarHeroUrl?.takeIf { it.isNotBlank() }
}

data class SearchSquadInfo(
    @Json(name = "has_squad") val hasSquad: Boolean = false,
    val name: String? = null,
    val tag: String? = null,
    @Json(name = "squad_id") val squadId: String? = null,
)
