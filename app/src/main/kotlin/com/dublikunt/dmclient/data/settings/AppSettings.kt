package com.dublikunt.dmclient.data.settings

import com.dublikunt.dmclient.network.ContentLanguage
import kotlinx.serialization.Serializable
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

@Serializable
enum class ThemeMode { System, Light, Dark }

@Serializable
enum class GridDensity(val minCell: Int) { Compact(92), Comfortable(112), Large(160) }

@Serializable
enum class ReaderMode { PagedLtr, PagedRtl, Vertical }
enum class SecureDns { Off, Cloudflare, Google }

enum class LockTimeout(val duration: Duration?) {
    Immediate(Duration.ZERO), OneMinute(1.minutes), FiveMinutes(5.minutes), OnRestart(null)
}

data class AppSettings(
    val language: ContentLanguage = ContentLanguage.All,
    val themeMode: ThemeMode = ThemeMode.System,
    val dynamicColor: Boolean = true,
    val pureBlack: Boolean = false,
    val gridDensity: GridDensity = GridDensity.Comfortable,
    val readerMode: ReaderMode = ReaderMode.PagedLtr,
    val keepScreenOn: Boolean = true,
    val recordHistory: Boolean = true,
    val secureScreen: Boolean = false,
    val lockTimeout: LockTimeout = LockTimeout.OneMinute,
    val checkUpdates: Boolean = false,
    val secureDns: SecureDns = SecureDns.Cloudflare,
    val imageCacheSize: Long = 1024L * 1024 * 1024,
    val searchDataUpdatedAt: Long? = null,
)
