package io.appfactory.ironrack.platform

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import io.appfactory.ironrack.BuildConfig
import io.appfactory.ironrack.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream

private const val READ_BUFFER_SIZE = 8192

/**
 * Helper for writing/sharing local backup & PDF exports via FileProvider, clearing export cache,
 * and launching external Play Store / feedback intents safely.
 */
object BackupShareHelper {
    const val MAX_IMPORT_BYTES: Int = 3 * 1024 * 1024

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

    fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String): Result<Unit> = runCatching {
        val uri = FileProvider.getUriForFile(context, "${BuildConfig.APPLICATION_ID}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    suspend fun readTextFromUri(context: Context, uri: Uri, maxBytes: Int = MAX_IMPORT_BYTES): Result<String> =
        withContext(Dispatchers.IO) {
            runCatching {
                val stream = context.contentResolver.openInputStream(uri)
                    ?: error("Unable to read selected file.")
                stream.use { input -> readBoundedText(input, maxBytes) }
            }
        }

    fun clearExportCache(context: Context): Long {
        val exportDir = File(context.cacheDir, "exports")
        val bytes = exportDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        exportDir.deleteRecursively()
        return bytes
    }

    fun shareApp(context: Context): Result<Unit> = runCatching {
        val loc = AppLocaleManager.wrapContext(context)
        val url = "https://play.google.com/store/apps/details?id=${BuildConfig.APPLICATION_ID}"
        val shareBody = loc.getString(R.string.share_app_body, url)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, loc.getString(R.string.share_app_subject))
            putExtra(Intent.EXTRA_TEXT, shareBody)
        }
        context.startActivity(
            Intent.createChooser(intent, loc.getString(R.string.share_app_chooser)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            },
        )
    }

    fun openExternalUrl(context: Context, url: String): Result<Unit> = runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun sendFeedbackEmail(context: Context): Result<Unit> = runCatching {
        val subject = "IronRack ${BuildConfig.VERSION_NAME} (${DistributionInfo.CHANNEL}) Feedback"
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:")
            putExtra(Intent.EXTRA_EMAIL, arrayOf("maanindersinghsidhu@gmail.com"))
            putExtra(Intent.EXTRA_SUBJECT, subject)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}

private fun readBoundedText(input: InputStream, maxBytes: Int): String {
    val buffer = ByteArray(READ_BUFFER_SIZE)
    val out = ByteArrayOutputStream()
    var total = 0
    var read = input.read(buffer)
    while (read > 0) {
        total += read
        require(total <= maxBytes) {
            "Backup file exceeds ${maxBytes / (1024 * 1024)} MB limit."
        }
        out.write(buffer, 0, read)
        read = input.read(buffer)
    }
    return out.toString(Charsets.UTF_8.name())
}
