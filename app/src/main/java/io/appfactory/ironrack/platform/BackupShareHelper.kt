package io.appfactory.ironrack.platform

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import io.appfactory.ironrack.BuildConfig
import java.io.File

/**
 * Helper for writing/sharing local backup & PDF exports via FileProvider, clearing export cache,
 * and launching external Play Store / feedback intents safely.
 */
object BackupShareHelper {
    fun shareTextExport(
        context: Context,
        fileName: String,
        mimeType: String,
        content: String,
        chooserTitle: String,
    ): Result<Unit> = runCatching {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, fileName)
        file.writeText(content)
        shareFile(context, file, mimeType, chooserTitle).getOrThrow()
    }

    fun shareFile(
        context: Context,
        file: File,
        mimeType: String,
        chooserTitle: String,
    ): Result<Unit> = runCatching {
        val uri = FileProvider.getUriForFile(context, "${BuildConfig.APPLICATION_ID}.fileprovider", file)
        val intent =
            Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        val chooser = Intent.createChooser(intent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun readTextFromUri(context: Context, uri: Uri): Result<String> = runCatching {
        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            ?: error("Unable to read selected file.")
    }

    fun clearExportCache(context: Context): Long {
        val exportDir = File(context.cacheDir, "exports")
        val bytes = exportDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        exportDir.deleteRecursively()
        return bytes
    }

    fun shareApp(context: Context): Result<Unit> = runCatching {
        val shareBody =
            "Track workouts, PRs, and barbell plates 100% offline with IronRack — zero subscriptions.\n" +
                "https://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}"
        val intent =
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "IronRack — Offline Gym Log")
                putExtra(Intent.EXTRA_TEXT, shareBody)
            }
        context.startActivity(
            Intent.createChooser(intent, "Share IronRack").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            },
        )
    }

    fun openExternalUrl(context: Context, url: String): Result<Unit> = runCatching {
        val intent =
            Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        context.startActivity(intent)
    }

    fun sendFeedbackEmail(context: Context): Result<Unit> = runCatching {
        val subject = "IronRack ${BuildConfig.VERSION_NAME} (${DistributionInfo.CHANNEL}) Feedback"
        val intent =
            Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:")
                putExtra(Intent.EXTRA_EMAIL, arrayOf("support@appfactory.io"))
                putExtra(Intent.EXTRA_SUBJECT, subject)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        context.startActivity(intent)
    }
}
