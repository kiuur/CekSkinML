package com.example.security

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Debug
import android.provider.Settings
import com.example.BuildConfig
import java.io.BufferedReader
import java.io.File
import java.io.FileReader
import java.net.InetSocketAddress
import java.net.Socket

enum class SecurityViolation(val title: String, val detail: String) {
    DEVELOPER_OPTIONS(
        title = "Opsi Pengembang Aktif",
        detail = "Matikan Opsi Pengembang di Pengaturan perangkat untuk melanjutkan.",
    ),
    USB_DEBUGGING(
        title = "USB / Wireless Debugging Aktif",
        detail = "Nonaktifkan Debugging USB atau Nirkabel di Pengaturan perangkat.",
    ),
    DEBUGGER_ATTACHED(
        title = "Debugger Terdeteksi",
        detail = "Aplikasi mendeteksi debugger aktif yang mencoba memeriksa proses.",
    ),
    APP_DEBUGGABLE(
        title = "Build Tidak Aman",
        detail = "Flag debuggable terdeteksi pada versi rilis aplikasi.",
    ),
    HTTP_PROXY(
        title = "Proxy Jaringan Terdeteksi",
        detail = "Matikan proxy HTTP/HTTPS atau alat sniffing jaringan untuk melindungi koneksi.",
    ),
    HOOKING_FRAMEWORK(
        title = "Alat Modifikasi Terdeteksi",
        detail = "Lingkungan hooking atau instrumentasi (seperti Frida/Xposed) terdeteksi.",
    ),
}

data class SecurityReport(
    val violations: List<SecurityViolation>,
    val isEnforced: Boolean,
) {
    val isBlocked: Boolean
        get() = isEnforced && violations.isNotEmpty()
}

/**
 * Runtime Anti-DevTools & anti-inspection guard.
 * Detection checks always work when invoked directly, while UI blocking enforcement
 * is gated behind release builds (`!BuildConfig.DEBUG`) so debug previews stay usable.
 */
object SecurityGuard {

    private val hookingPackages = listOf(
        "de.robv.android.xposed.installer",
        "org.meowcat.edxposed.manager",
        "org.lsposed.manager",
        "io.va.exposed",
        "com.guoshi.httpcanary",
        "com.guoshi.httpcanary.premium",
        "app.greyshirts.sslcapture",
        "com.reqable.android",
        "com.minhui.networkcapture",
        "com.telerik.fiddler",
        "com.charlesproxy.app",
    )

    private val hookingMapTokens = listOf(
        "frida-agent",
        "frida-gadget",
        "linjector",
        "xposedbridge",
        "libxposed",
        "substrate",
        "lsposed",
    )

    private val fridaPorts = listOf(27042, 27043)

    fun inspect(
        context: Context,
        enforceInDebug: Boolean = false,
    ): SecurityReport {
        val violations = mutableListOf<SecurityViolation>()
        val isEnforced = enforceInDebug || !BuildConfig.DEBUG

        if (isDeveloperOptionsEnabled(context)) {
            violations += SecurityViolation.DEVELOPER_OPTIONS
        }
        if (isAdbEnabled(context)) {
            violations += SecurityViolation.USB_DEBUGGING
        }
        if (isDebuggerAttached()) {
            violations += SecurityViolation.DEBUGGER_ATTACHED
        }
        if (!BuildConfig.DEBUG && isAppDebuggable(context)) {
            violations += SecurityViolation.APP_DEBUGGABLE
        }
        if (isHttpProxyConfigured()) {
            violations += SecurityViolation.HTTP_PROXY
        }
        if (hasSuspiciousHookingEnvironment(context)) {
            violations += SecurityViolation.HOOKING_FRAMEWORK
        }

        return SecurityReport(
            violations = violations.distinct(),
            isEnforced = isEnforced,
        )
    }

    internal fun isDeveloperOptionsEnabled(context: Context): Boolean {
        return runCatching {
            Settings.Global.getInt(
                context.contentResolver,
                Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,
                0,
            ) == 1
        }.getOrDefault(false)
    }

    internal fun isAdbEnabled(context: Context): Boolean {
        return runCatching {
            Settings.Global.getInt(
                context.contentResolver,
                Settings.Global.ADB_ENABLED,
                0,
            ) == 1
        }.getOrDefault(false)
    }

    internal fun isDebuggerAttached(): Boolean {
        return Debug.isDebuggerConnected() || Debug.waitingForDebugger()
    }

    internal fun isAppDebuggable(context: Context): Boolean {
        return (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
    }

    internal fun isHttpProxyConfigured(
        hostOverride: String? = System.getProperty("http.proxyHost"),
        httpsHostOverride: String? = System.getProperty("https.proxyHost"),
        portOverride: String? = System.getProperty("http.proxyPort"),
    ): Boolean {
        val hasHost = !hostOverride.isNullOrBlank() || !httpsHostOverride.isNullOrBlank()
        val hasPort = !portOverride.isNullOrBlank() && portOverride != "-1"
        return hasHost && (hasPort || !httpsHostOverride.isNullOrBlank() || !hostOverride.isNullOrBlank())
    }

    private fun hasSuspiciousHookingEnvironment(context: Context): Boolean {
        return hasTracerPid() ||
            hasSuspiciousMapsEntry() ||
            hasKnownInspectionPackage(context) ||
            isFridaServerPortOpen()
    }

    private fun hasTracerPid(): Boolean {
        return runCatching {
            val statusFile = File("/proc/self/status")
            if (!statusFile.canRead()) return false
            BufferedReader(FileReader(statusFile)).useLines { lines ->
                val tracerLine = lines.firstOrNull { it.startsWith("TracerPid:") } ?: return false
                val pid = tracerLine.substringAfter(":").trim().toIntOrNull() ?: 0
                pid > 0
            }
        }.getOrDefault(false)
    }

    private fun hasSuspiciousMapsEntry(): Boolean {
        return runCatching {
            val mapsFile = File("/proc/self/maps")
            if (!mapsFile.canRead()) return false
            BufferedReader(FileReader(mapsFile)).useLines { lines ->
                lines.any { line ->
                    val lower = line.lowercase()
                    hookingMapTokens.any { token -> lower.contains(token) }
                }
            }
        }.getOrDefault(false)
    }

    private fun hasKnownInspectionPackage(context: Context): Boolean {
        val pm = context.packageManager
        return hookingPackages.any { pkg ->
            runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getPackageInfo(pkg, PackageManager.PackageInfoFlags.of(0))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getPackageInfo(pkg, 0)
                }
                true
            }.getOrDefault(false)
        }
    }

    private fun isFridaServerPortOpen(): Boolean {
        if (BuildConfig.DEBUG) return false
        return fridaPorts.any { port ->
            runCatching {
                Socket().use { socket ->
                    socket.connect(InetSocketAddress("127.0.0.1", port), 120)
                    true
                }
            }.getOrDefault(false)
        }
    }
}
