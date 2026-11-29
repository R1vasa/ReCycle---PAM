package com.example.recycle.core.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Pemilik: Bersama
 *
 * Utilitas kompresi gambar kamera dan galeri sebelum diunggah ke Supabase / Cloud Storage.
 * Sesuai spesifikasi PRD ReCycle Bagian 7 (Kebutuhan Non-Fungsional):
 * "Gambar yang diunggah dari galeri/kamera dikompresi terlebih dahulu di sisi klien
 * (maksimal 1–2 MB) sebelum dikirim ke Cloud Storage agar hemat kuota dan cepat dimuat."
 */
object ImageCompressor {

    private const val TAG = "ImageCompressor"

    /** Batas resolusi dimensi terpanjang default (1920px untuk Full HD, tajam dan hemat RAM) */
    const val DEFAULT_MAX_DIMENSION = 1920

    /** Target ukuran file maksimal default: 1.5 MB (1.500.000 bytes) */
    const val DEFAULT_MAX_BYTES = 1_500_000L

    /** Kualitas awal kompresi JPEG */
    private const val INITIAL_QUALITY = 85

    /** Kualitas batas bawah agar gambar tidak terlalu pecah / buram */
    private const val MIN_QUALITY = 35

    /** Penurunan kualitas bertahap pada setiap iterasi */
    private const val QUALITY_STEP = 10

    /**
     * Mengompres gambar dari [Uri] menjadi [ByteArray] (JPEG) dengan ukuran di bawah [maxSizeBytes].
     *
     * Alur optimasi:
     * 1. Membaca raw bytes TEPAT SATU KALI dari ContentResolver ke memori buffer.
     *    Ini mencegah Permission Denial / stream closed yang sering terjadi pada Android 10+ (Scoped Storage).
     * 2. Membaca dimensi gambar tanpa decoding penuh (mencegah OutOfMemoryError).
     * 3. Membaca orientasi EXIF kamera dan merotasi gambar jika terbalik/miring.
     * 4. Downsampling dengan inSampleSize saat decoding.
     * 5. Melakukan loop kompresi kualitas JPEG adaptif hingga ukuran <= [maxSizeBytes].
     *
     * @param context Context aplikasi atau Activity.
     * @param uri URI gambar dari pemilih galeri atau kamera.
     * @param maxDimension Batas sisi terpanjang (lebar/tinggi) dalam pixel. Default 1920.
     * @param maxSizeBytes Batas ukuran maksimum file dalam bytes. Default 1.5 MB.
     * @return [ByteArray] gambar hasil kompresi JPEG, atau null jika gagal.
     */
    suspend fun compressFromUri(
        context: Context,
        uri: Uri,
        maxDimension: Int = DEFAULT_MAX_DIMENSION,
        maxSizeBytes: Long = DEFAULT_MAX_BYTES
    ): ByteArray? = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "Mulai memproses gambar dari URI: $uri")

            // 1. Baca byte stream TEPAT SATU KALI dari ContentResolver
            val rawBytes = try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    stream.readBytes()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Gagal membuka/membaca InputStream dari URI $uri: ${e.message}", e)
                null
            }

            if (rawBytes == null || rawBytes.isEmpty()) {
                Log.e(TAG, "Bytes gambar kosong atau tidak dapat diakses dari URI: $uri")
                return@withContext null
            }

            Log.d(TAG, "Ukuran file mentah: ${formatFileSize(rawBytes.size.toLong())}")

            // 2. Baca dimensi gambar asli dari rawBytes tanpa memuat bitmap penuh
            val boundsOptions = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, boundsOptions)

            val origWidth = boundsOptions.outWidth
            val origHeight = boundsOptions.outHeight
            if (origWidth <= 0 || origHeight <= 0) {
                Log.e(TAG, "Dimensi gambar tidak valid: ${origWidth}x${origHeight}")
                return@withContext null
            }

            Log.d(TAG, "Dimensi asli gambar: ${origWidth}x${origHeight}")

            // 3. Baca rotasi EXIF langsung dari ByteArrayInputStream in-memory
            val rotationDegrees = getExifRotationFromBytes(rawBytes)
            if (rotationDegrees != 0f) {
                Log.d(TAG, "Mendeteksi rotasi EXIF kamera: $rotationDegrees derajat")
            }

            // 4. Hitung inSampleSize untuk downsampling efisien
            val sampleSize = calculateInSampleSize(origWidth, origHeight, maxDimension)
            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }

            // 5. Decode bitmap dengan resolusi yang sudah disampling
            var decodedBitmap = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOptions)
            if (decodedBitmap == null) {
                Log.w(TAG, "Decode dengan sampleSize $sampleSize gagal, mencoba decode langsung")
                decodedBitmap = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size)
            }

            if (decodedBitmap == null) {
                Log.e(TAG, "Gagal mendecode bitmap dari rawBytes")
                return@withContext null
            }

            // 6. Koreksi rotasi berdasarkan orientasi EXIF
            if (rotationDegrees != 0f) {
                val rotated = rotateBitmap(decodedBitmap, rotationDegrees)
                if (rotated != decodedBitmap) {
                    decodedBitmap.recycle()
                    decodedBitmap = rotated
                }
            }

            // 7. Downscale lebih presisi jika dimensi masih melebihi maxDimension
            val finalScaledBitmap = scaleBitmapIfNeeded(decodedBitmap, maxDimension)
            if (finalScaledBitmap != decodedBitmap) {
                decodedBitmap.recycle()
                decodedBitmap = finalScaledBitmap
            }

            // 8. Kompres kualitas JPEG hingga ukuran <= maxSizeBytes
            val compressedBytes = compressBitmapToByteArray(decodedBitmap, maxSizeBytes)
            decodedBitmap.recycle()

            Log.d(
                TAG,
                "Kompresi sukses: ${formatFileSize(rawBytes.size.toLong())} -> ${formatFileSize(compressedBytes.size.toLong())}"
            )
            compressedBytes
        } catch (e: Throwable) {
            Log.e(TAG, "Error saat kompresi gambar: ${e.message}", e)
            null
        }
    }

    /**
     * Mengompres gambar dari [Uri] dan menyimpannya langsung ke sebuah [File] sementara di cache.
     *
     * @param context Context aplikasi.
     * @param uri URI gambar input.
     * @param destinationFile File tujuan (opsional, jika null akan dibuatkan di cacheDir).
     * @param maxDimension Batas sisi terpanjang dalam pixel.
     * @param maxSizeBytes Batas ukuran maksimum file dalam bytes.
     * @return [File] hasil kompresi atau null jika gagal.
     */
    suspend fun compressToFile(
        context: Context,
        uri: Uri,
        destinationFile: File? = null,
        maxDimension: Int = DEFAULT_MAX_DIMENSION,
        maxSizeBytes: Long = DEFAULT_MAX_BYTES
    ): File? = withContext(Dispatchers.IO) {
        val bytes = compressFromUri(context, uri, maxDimension, maxSizeBytes) ?: return@withContext null
        try {
            val targetFile = destinationFile ?: File(
                context.cacheDir,
                "compressed_${System.currentTimeMillis()}.jpg"
            )
            FileOutputStream(targetFile).use { outputStream ->
                outputStream.write(bytes)
                outputStream.flush()
            }
            targetFile
        } catch (e: Exception) {
            Log.e(TAG, "Gagal menulis hasil kompresi ke file: ${e.message}", e)
            null
        }
    }

    /**
     * Mengompres objek [Bitmap] yang sudah ada ke dalam [ByteArray] JPEG.
     */
    suspend fun compressBitmap(
        bitmap: Bitmap,
        maxDimension: Int = DEFAULT_MAX_DIMENSION,
        maxSizeBytes: Long = DEFAULT_MAX_BYTES
    ): ByteArray = withContext(Dispatchers.IO) {
        val scaled = scaleBitmapIfNeeded(bitmap, maxDimension)
        val result = compressBitmapToByteArray(scaled, maxSizeBytes)
        if (scaled != bitmap) {
            scaled.recycle()
        }
        result
    }

    /**
     * Membaca dimensi gambar tanpa memuat bitmap ke memori.
     */
    fun getImageDimensions(context: Context, uri: Uri): Pair<Int, Int>? {
        return try {
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, options)
            }
            if (options.outWidth > 0 && options.outHeight > 0) {
                Pair(options.outWidth, options.outHeight)
            } else {
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Gagal membaca dimensi gambar: ${e.message}")
            null
        }
    }

    /**
     * Menghitung nilai inSampleSize pangkat 2 untuk BitmapFactory.
     */
    private fun calculateInSampleSize(width: Int, height: Int, maxDimension: Int): Int {
        var sampleSize = 1
        var halfWidth = width / 2
        var halfHeight = height / 2

        while (halfWidth / sampleSize >= maxDimension || halfHeight / sampleSize >= maxDimension) {
            sampleSize *= 2
        }
        return max(1, sampleSize)
    }

    /**
     * Membaca metadata EXIF dari raw bytes in-memory untuk mendeteksi rotasi foto kamera.
     */
    private fun getExifRotationFromBytes(bytes: ByteArray): Float {
        return try {
            ByteArrayInputStream(bytes).use { stream ->
                val exif = ExifInterface(stream)
                when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Tidak dapat membaca EXIF orientation dari bytes: ${e.message}")
            0f
        }
    }

    /**
     * Merotasi bitmap sesuai sudut derajat yang diberikan.
     */
    private fun rotateBitmap(bitmap: Bitmap, degrees: Float): Bitmap {
        if (degrees == 0f) return bitmap
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    /**
     * Menyesuaikan skala bitmap agar sisi terpanjang tidak melebihi [maxDimension].
     */
    private fun scaleBitmapIfNeeded(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height

        if (width <= maxDimension && height <= maxDimension) {
            return bitmap
        }

        val ratio = width.toFloat() / height.toFloat()
        val targetWidth: Int
        val targetHeight: Int

        if (width > height) {
            targetWidth = maxDimension
            targetHeight = (maxDimension / ratio).roundToInt()
        } else {
            targetHeight = maxDimension
            targetWidth = (maxDimension * ratio).roundToInt()
        }

        return Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, true)
    }

    /**
     * Melakukan kompresi kualitas JPEG adaptif hingga ukuran array byte <= [maxSizeBytes].
     */
    private fun compressBitmapToByteArray(bitmap: Bitmap, maxSizeBytes: Long): ByteArray {
        val outputStream = ByteArrayOutputStream()
        var currentQuality = INITIAL_QUALITY

        bitmap.compress(Bitmap.CompressFormat.JPEG, currentQuality, outputStream)

        // Loop penurunan kualitas jika ukuran masih melebihi batas
        while (outputStream.size() > maxSizeBytes && currentQuality > MIN_QUALITY) {
            outputStream.reset()
            currentQuality -= QUALITY_STEP
            bitmap.compress(Bitmap.CompressFormat.JPEG, currentQuality, outputStream)
        }

        // Jika setelah kualitas minimal masih sedikit melebihi batas, downscale resolusi 80%
        if (outputStream.size() > maxSizeBytes) {
            val downscaled = Bitmap.createScaledBitmap(
                bitmap,
                (bitmap.width * 0.8).roundToInt(),
                (bitmap.height * 0.8).roundToInt(),
                true
            )
            outputStream.reset()
            downscaled.compress(Bitmap.CompressFormat.JPEG, MIN_QUALITY, outputStream)
            downscaled.recycle()
        }

        return outputStream.toByteArray()
    }

    /**
     * Mengonversi ukuran byte ke teks yang mudah dibaca (misal "1.2 MB" atau "450 KB").
     */
    fun formatFileSize(bytes: Long): String {
        return when {
            bytes >= 1_000_000 -> String.format(Locale.US, "%.1f MB", bytes / 1_000_000.0)
            bytes >= 1_000 -> String.format(Locale.US, "%.0f KB", bytes / 1_000.0)
            else -> "$bytes B"
        }
    }
}
