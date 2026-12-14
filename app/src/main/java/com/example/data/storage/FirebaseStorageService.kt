package com.example.data.storage

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import com.example.util.CrashlyticsManager
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.storage
import com.google.firebase.storage.storageMetadata
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

data class StorageUploadResult(
    val url: String,
    val isCloudStored: Boolean,
    val errorMessage: String? = null
)

/**
 * Service for uploading, retrieving, and deleting media assets using Cloud Storage for Firebase:
 * - Student profile photos (`users/{uid}/profile/avatar.jpg`)
 * - AI doubt snapshots (`users/{uid}/doubts/{id}.jpg`)
 * - Admin study materials: PDF notes & audio podcasts (`study_materials/{category}/{classId}/{fileName}`)
 */
class FirebaseStorageService(private val context: Context) {

    private val appContext = context.applicationContext

    private val storageInstance: FirebaseStorage? by lazy {
        try {
            val isUnitTest = try {
                Class.forName("org.robolectric.Robolectric") != null
            } catch (_: Throwable) {
                false
            }
            if (isUnitTest || FirebaseApp.getApps(appContext).isEmpty()) {
                null
            } else {
                Firebase.storage
            }
        } catch (e: Throwable) {
            Log.w(TAG, "Cloud Storage unavailable: ${e.message}")
            null
        }
    }

    val isAvailable: Boolean
        get() = storageInstance != null

    /**
     * Compresses a picked image to a lightweight JPEG (max 512px) and saves a durable local copy
     * inside app internal storage so guest/offline avatars never lose URI permissions.
     */
    suspend fun saveLocalCompressedAvatar(imageUri: Uri): Result<String> = withContext(Dispatchers.IO) {
        try {
            val bytes = compressUriToJpeg(imageUri, maxDimensionPx = 512, quality = 82)
                ?: return@withContext Result.failure(IllegalArgumentException("Unable to read image"))
            val dir = File(appContext.filesDir, "avatars").apply { if (!exists()) mkdirs() }
            val outFile = File(dir, "profile_avatar_${System.currentTimeMillis()}.jpg")
            // Clean up older local avatar copies
            dir.listFiles()?.forEach { existing ->
                if (existing.name.startsWith("profile_avatar_")) {
                    runCatching { existing.delete() }
                }
            }
            FileOutputStream(outFile).use { it.write(bytes) }
            Result.success(Uri.fromFile(outFile).toString())
        } catch (e: Throwable) {
            Log.w(TAG, "Local avatar compression failed: ${e.message}")
            Result.failure(e)
        }
    }

    /**
     * Compresses and uploads a student's profile photo to Cloud Storage at
     * `users/{userId}/profile/avatar.jpg` and returns its permanent HTTPS download URL.
     * Falls back gracefully to a durable local file copy if offline or Storage is unavailable.
     */
    suspend fun uploadProfilePhoto(
        userId: String,
        imageUri: Uri,
        onProgress: ((Float) -> Unit)? = null
    ): StorageUploadResult = withContext(Dispatchers.IO) {
        val bytes = compressUriToJpeg(imageUri, maxDimensionPx = 512, quality = 82)
            ?: return@withContext StorageUploadResult(
                url = "",
                isCloudStored = false,
                errorMessage = "Could not read selected image."
            )

        val storage = storageInstance
        if (userId.isBlank() || storage == null) {
            val localFallback = saveBytesToLocalAvatar(bytes)
            return@withContext StorageUploadResult(
                url = localFallback,
                isCloudStored = false
            )
        }

        val uploadTrace = com.example.util.PerformanceMonitor.startTrace(
            name = com.example.util.PerformanceMonitor.TRACE_AVATAR_UPLOAD
        )
        return@withContext try {
            val ref = storage.reference.child("users/$userId/profile/avatar.jpg")
            val metadata = storageMetadata {
                contentType = "image/jpeg"
                setCustomMetadata("uploadedBy", userId)
            }
            val uploadTask = ref.putBytes(bytes, metadata)
            if (onProgress != null) {
                uploadTask.addOnProgressListener { snap ->
                    val total = snap.totalByteCount
                    if (total > 0L) {
                        onProgress((snap.bytesTransferred.toFloat() / total.toFloat()).coerceIn(0f, 1f))
                    }
                }
            }
            uploadTask.await()
            val downloadUrl = ref.downloadUrl.await().toString()
            com.example.util.PerformanceMonitor.stopTrace(
                trace = uploadTrace,
                attributes = mapOf("status" to "cloud_success"),
                metrics = mapOf("payload_bytes" to bytes.size.toLong())
            )
            Log.i(TAG, "Profile photo uploaded to Cloud Storage for user $userId.")
            StorageUploadResult(url = downloadUrl, isCloudStored = true)
        } catch (e: Throwable) {
            com.example.util.PerformanceMonitor.stopTrace(
                trace = uploadTrace,
                attributes = mapOf("status" to "local_fallback"),
                metrics = mapOf("payload_bytes" to bytes.size.toLong())
            )
            Log.w(TAG, "Cloud Storage profile upload failed, falling back to local copy: ${e.message}")
            CrashlyticsManager.recordNonFatal(TAG, e, "Profile photo Cloud Storage upload failed")
            val localFallback = saveBytesToLocalAvatar(bytes)
            StorageUploadResult(
                url = localFallback,
                isCloudStored = false,
                errorMessage = e.localizedMessage
            )
        }
    }

    /**
     * Uploads a compressed doubt image to `users/{userId}/doubts/doubt_<timestamp>.jpg`.
     */
    suspend fun uploadDoubtImage(
        userId: String,
        bitmap: Bitmap
    ): Result<String> = withContext(Dispatchers.IO) {
        val storage = storageInstance
            ?: return@withContext Result.failure(IllegalStateException("Cloud Storage unavailable"))
        if (userId.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("User must be signed in"))
        }
        try {
            val scaled = scaleBitmapIfNeeded(bitmap, maxDimensionPx = 1280)
            val baos = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 80, baos)
            val bytes = baos.toByteArray()
            val ref = storage.reference.child("users/$userId/doubts/doubt_${System.currentTimeMillis()}.jpg")
            val metadata = storageMetadata { contentType = "image/jpeg" }
            ref.putBytes(bytes, metadata).await()
            val downloadUrl = ref.downloadUrl.await().toString()
            Result.success(downloadUrl)
        } catch (e: Throwable) {
            Log.w(TAG, "Doubt image upload failed: ${e.message}")
            CrashlyticsManager.recordNonFatal(TAG, e, "Doubt image Cloud Storage upload failed")
            Result.failure(e)
        }
    }

    /**
     * Admin helper to upload PDF notes, PYQ papers, or audio podcasts to Cloud Storage under
     * `study_materials/{category}/{classId}/{safeFileName}`.
     */
    suspend fun uploadStudyMaterial(
        category: String,
        classId: String,
        fileName: String,
        fileUri: Uri,
        contentType: String,
        onProgress: ((Float) -> Unit)? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        val storage = storageInstance
            ?: return@withContext Result.failure(IllegalStateException("Cloud Storage unavailable"))
        try {
            val safeCategory = category.trim().lowercase().replace(Regex("[^a-z0-9_\\-]"), "_")
            val safeClass = classId.trim().lowercase().replace(Regex("[^a-z0-9_\\-]"), "_")
            val safeName = fileName.trim().replace(Regex("[^a-zA-Z0-9._\\-]"), "_")
            val ref = storage.reference.child("study_materials/$safeCategory/$safeClass/$safeName")
            val metadata = storageMetadata { this.contentType = contentType }
            val task = ref.putFile(fileUri, metadata)
            if (onProgress != null) {
                task.addOnProgressListener { snap ->
                    val total = snap.totalByteCount
                    if (total > 0L) {
                        onProgress((snap.bytesTransferred.toFloat() / total.toFloat()).coerceIn(0f, 1f))
                    }
                }
            }
            task.await()
            val downloadUrl = ref.downloadUrl.await().toString()
            Result.success(downloadUrl)
        } catch (e: Throwable) {
            Log.w(TAG, "Study material upload failed: ${e.message}")
            CrashlyticsManager.recordNonFatal(TAG, e, "Study material Cloud Storage upload failed")
            Result.failure(e)
        }
    }

    /**
     * Deletes the user's Cloud Storage profile avatar during account deletion.
     */
    suspend fun deleteUserProfilePhoto(userId: String): Result<Unit> = withContext(Dispatchers.IO) {
        val storage = storageInstance ?: return@withContext Result.success(Unit)
        if (userId.isBlank()) return@withContext Result.success(Unit)
        try {
            storage.reference.child("users/$userId/profile/avatar.jpg").delete().await()
            Result.success(Unit)
        } catch (_: Throwable) {
            // File may not exist; treat as clean deletion
            Result.success(Unit)
        }
    }

    private fun saveBytesToLocalAvatar(bytes: ByteArray): String {
        val dir = File(appContext.filesDir, "avatars").apply { if (!exists()) mkdirs() }
        dir.listFiles()?.forEach { existing ->
            if (existing.name.startsWith("profile_avatar_")) {
                runCatching { existing.delete() }
            }
        }
        val outFile = File(dir, "profile_avatar_${System.currentTimeMillis()}.jpg")
        FileOutputStream(outFile).use { it.write(bytes) }
        return Uri.fromFile(outFile).toString()
    }

    private fun compressUriToJpeg(uri: Uri, maxDimensionPx: Int, quality: Int): ByteArray? {
        return try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            appContext.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            var inSampleSize = 1
            val maxRaw = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
            if (maxRaw > maxDimensionPx) {
                while (maxRaw / (inSampleSize * 2) >= maxDimensionPx) {
                    inSampleSize *= 2
                }
            }
            val decodeOpts = BitmapFactory.Options().apply { this.inSampleSize = inSampleSize }
            val decoded = appContext.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return null

            val scaled = scaleBitmapIfNeeded(decoded, maxDimensionPx)
            val baos = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
            if (scaled !== decoded) decoded.recycle()
            scaled.recycle()
            baos.toByteArray()
        } catch (e: Throwable) {
            Log.w(TAG, "Image compression error: ${e.message}")
            null
        }
    }

    private fun scaleBitmapIfNeeded(bitmap: Bitmap, maxDimensionPx: Int): Bitmap {
        val maxSide = maxOf(bitmap.width, bitmap.height)
        if (maxSide <= maxDimensionPx) return bitmap
        val ratio = maxDimensionPx.toFloat() / maxSide.toFloat()
        val newW = (bitmap.width * ratio).toInt().coerceAtLeast(1)
        val newH = (bitmap.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, newW, newH, true)
    }

    companion object {
        private const val TAG = "FirebaseStorageService"
    }
}
