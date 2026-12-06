package com.windex.gamer.library

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class AppCategory(val label: String) {
    GAMES("Jogos"),
    SOCIAL("Social"),
    PRODUCTIVITY("Produtividade"),
    MEDIA("Mídia"),
    TOOLS("Ferramentas")
}

data class AppInfo(
    val packageName: String,
    val label: String,
    val category: AppCategory
)

/**
 * Lista apps com ícone de lançamento visíveis ao launcher (MAIN/LAUNCHER) e os abre.
 * Respeita a visibilidade de pacotes do Android: só enxerga o que o sistema permite.
 */
class GameRepository(private val context: Context) {

    private val pm: PackageManager = context.packageManager

    suspend fun loadApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        try {
            val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            @Suppress("DEPRECATION")
            val resolved = pm.queryIntentActivities(launcherIntent, 0)
            resolved.asSequence()
                .map { it.activityInfo.packageName }
                .filter { it != context.packageName }
                .distinct()
                .mapNotNull { toAppInfo(it) }
                .sortedBy { it.label.lowercase() }
                .toList()
        } catch (e: Exception) {
            Log.w(TAG, "Falha ao listar apps", e)
            emptyList()
        }
    }

    fun isInstalled(packageName: String): Boolean = try {
        @Suppress("DEPRECATION")
        pm.getPackageInfo(packageName, 0)
        true
    } catch (e: PackageManager.NameNotFoundException) {
        false
    }

    fun launch(packageName: String): Boolean {
        val intent = pm.getLaunchIntentForPackage(packageName) ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return try {
            context.startActivity(intent)
            true
        } catch (e: ActivityNotFoundException) {
            false
        } catch (e: SecurityException) {
            false
        }
    }

    private fun toAppInfo(packageName: String): AppInfo? = try {
        val info = pm.getApplicationInfo(packageName, 0)
        AppInfo(
            packageName = packageName,
            label = pm.getApplicationLabel(info).toString(),
            category = categoryOf(info)
        )
    } catch (e: PackageManager.NameNotFoundException) {
        null
    }

    private fun categoryOf(info: ApplicationInfo): AppCategory = when (info.category) {
        ApplicationInfo.CATEGORY_GAME -> AppCategory.GAMES
        ApplicationInfo.CATEGORY_SOCIAL -> AppCategory.SOCIAL
        ApplicationInfo.CATEGORY_PRODUCTIVITY -> AppCategory.PRODUCTIVITY
        ApplicationInfo.CATEGORY_VIDEO,
        ApplicationInfo.CATEGORY_AUDIO,
        ApplicationInfo.CATEGORY_IMAGE -> AppCategory.MEDIA
        else -> AppCategory.TOOLS
    }

    private companion object {
        const val TAG = "GameRepository"
    }
}
