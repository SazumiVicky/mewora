package com.sazumi.mewora

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import android.provider.MediaStore
import androidx.compose.runtime.Immutable

enum class SazumiSource(val sazumi_title: String, val sazumi_package: String, sazumi_folder: String) {
    Personal("WhatsApp", "com.whatsapp", "WhatsApp"),
    Business("WhatsApp Business", "com.whatsapp.w4b", "WhatsApp Business");

    val sazumi_root = "primary:Android/media/$sazumi_package/"
    val sazumi_document = "$sazumi_root$sazumi_folder/Media/.Statuses"
    val sazumi_start: Uri = DocumentsContract.buildDocumentUri(
        "com.android.externalstorage.documents",
        sazumi_document
    )
}

enum class SazumiKind(val sazumi_one: String, val sazumi_many: String, val sazumi_path: String) {
    Photo("Photo", "Photos", "Pictures/Mewora"),
    Video("Video", "Videos", "Movies/Mewora"),
    Audio("Audio", "Audio", "Music/Mewora");

    val sazumi_collection: Uri
        get() = when (this) {
            Photo -> MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            Video -> MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            Audio -> MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }
}

@Immutable
data class SazumiMedia(
    val sazumi_uri: Uri,
    val sazumi_name: String,
    val sazumi_mime: String,
    val sazumi_kind: SazumiKind,
    val sazumi_time: Long,
    val sazumi_size: Long
) {
    val sazumi_key = sazumi_name.substringBefore('.')
}

private fun sazumi_kind_of(sazumi_mime: String) = when (sazumi_mime.substringBefore('/')) {
    "image" -> SazumiKind.Photo
    "video" -> SazumiKind.Video
    "audio" -> SazumiKind.Audio
    else -> null
}

class SazumiStore(private val sazumi_context: Context) {
    private val sazumi_resolver = sazumi_context.contentResolver

    fun sazumi_installed(sazumi_source: SazumiSource) =
        sazumi_context.packageManager.getLaunchIntentForPackage(sazumi_source.sazumi_package) != null

    private fun sazumi_document(sazumi_source: SazumiSource, sazumi_tree: Uri): String? {
        val sazumi_granted = DocumentsContract.getTreeDocumentId(sazumi_tree)
        val sazumi_target = sazumi_source.sazumi_document
        return when {
            sazumi_target == sazumi_granted || sazumi_target.startsWith("$sazumi_granted/") -> sazumi_target
            sazumi_granted.startsWith(sazumi_source.sazumi_root) && sazumi_granted.endsWith("/.Statuses") -> sazumi_granted
            else -> null
        }
    }

    fun sazumi_tree(sazumi_source: SazumiSource): Uri? = sazumi_resolver.persistedUriPermissions
        .firstOrNull { it.isReadPermission && sazumi_document(sazumi_source, it.uri) != null }
        ?.uri

    fun sazumi_grant(sazumi_source: SazumiSource, sazumi_tree: Uri): Boolean {
        if (sazumi_document(sazumi_source, sazumi_tree) == null) return false
        return runCatching {
            sazumi_resolver.takePersistableUriPermission(sazumi_tree, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }.isSuccess
    }

    fun sazumi_statuses(sazumi_source: SazumiSource): List<SazumiMedia> = runCatching {
        val sazumi_tree = sazumi_tree(sazumi_source) ?: return emptyList()
        val sazumi_parent = sazumi_document(sazumi_source, sazumi_tree) ?: return emptyList()
        val sazumi_items = mutableListOf<SazumiMedia>()
        sazumi_resolver.query(
            DocumentsContract.buildChildDocumentsUriUsingTree(sazumi_tree, sazumi_parent),
            arrayOf(
                Document.COLUMN_DOCUMENT_ID,
                Document.COLUMN_DISPLAY_NAME,
                Document.COLUMN_MIME_TYPE,
                Document.COLUMN_LAST_MODIFIED,
                Document.COLUMN_SIZE
            ),
            null, null, null
        )?.use { sazumi_row ->
            while (sazumi_row.moveToNext()) {
                val sazumi_mime = sazumi_row.getString(2) ?: continue
                val sazumi_kind = sazumi_kind_of(sazumi_mime) ?: continue
                sazumi_items += SazumiMedia(
                    DocumentsContract.buildDocumentUriUsingTree(sazumi_tree, sazumi_row.getString(0)),
                    sazumi_row.getString(1),
                    sazumi_mime,
                    sazumi_kind,
                    sazumi_row.getLong(3),
                    sazumi_row.getLong(4)
                )
            }
        }
        sazumi_items.sortedByDescending { it.sazumi_time }
    }.getOrDefault(emptyList())

    fun sazumi_saved(): List<SazumiMedia> = runCatching {
        val sazumi_items = mutableListOf<SazumiMedia>()
        sazumi_resolver.query(
            MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL),
            arrayOf(
                MediaStore.MediaColumns._ID,
                MediaStore.MediaColumns.DISPLAY_NAME,
                MediaStore.MediaColumns.MIME_TYPE,
                MediaStore.MediaColumns.DATE_ADDED,
                MediaStore.MediaColumns.SIZE
            ),
            "${MediaStore.MediaColumns.RELATIVE_PATH} LIKE ?",
            arrayOf("%/Mewora/%"),
            "${MediaStore.MediaColumns.DATE_ADDED} DESC"
        )?.use { sazumi_row ->
            while (sazumi_row.moveToNext()) {
                val sazumi_mime = sazumi_row.getString(2) ?: continue
                val sazumi_kind = sazumi_kind_of(sazumi_mime) ?: continue
                sazumi_items += SazumiMedia(
                    ContentUris.withAppendedId(sazumi_kind.sazumi_collection, sazumi_row.getLong(0)),
                    sazumi_row.getString(1),
                    sazumi_mime,
                    sazumi_kind,
                    sazumi_row.getLong(3) * 1000,
                    sazumi_row.getLong(4)
                )
            }
        }
        sazumi_items
    }.getOrDefault(emptyList())

    fun sazumi_save(sazumi_media: SazumiMedia): Boolean {
        val sazumi_values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, sazumi_media.sazumi_name)
            put(MediaStore.MediaColumns.MIME_TYPE, sazumi_media.sazumi_mime)
            put(MediaStore.MediaColumns.RELATIVE_PATH, sazumi_media.sazumi_kind.sazumi_path)
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val sazumi_target = runCatching {
            sazumi_resolver.insert(sazumi_media.sazumi_kind.sazumi_collection, sazumi_values)
        }.getOrNull() ?: return false
        return runCatching {
            sazumi_resolver.openInputStream(sazumi_media.sazumi_uri)!!.use { sazumi_input ->
                sazumi_resolver.openOutputStream(sazumi_target)!!.use { sazumi_input.copyTo(it, 65536) }
            }
            sazumi_values.clear()
            sazumi_values.put(MediaStore.MediaColumns.IS_PENDING, 0)
            sazumi_resolver.update(sazumi_target, sazumi_values, null, null)
        }.onFailure {
            runCatching { sazumi_resolver.delete(sazumi_target, null, null) }
        }.isSuccess
    }

    fun sazumi_delete(sazumi_media: SazumiMedia) = runCatching {
        sazumi_resolver.delete(sazumi_media.sazumi_uri, null, null) > 0
    }.getOrDefault(false)
}
