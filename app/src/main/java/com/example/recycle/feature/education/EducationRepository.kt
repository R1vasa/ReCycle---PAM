package com.example.recycle.feature.education

import com.example.recycle.core.data.model.EducationTip
import com.example.recycle.core.data.model.EducationTipRequest
import com.example.recycle.core.data.remote.EducationApiService
import com.example.recycle.core.data.remote.SupabaseProvider
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.UUID

// Pemilik: Anggota 4
class EducationRepository(
    private val apiService: EducationApiService = SupabaseProvider.educationService
) {
    private val supabaseUrl = "https://mdexyjeyuviifjwqarpz.supabase.co"
    // Sesuaikan nama bucket ini dengan nama bucket Storage di Supabase tim Anda
    private val storageBucket = "education-images"

    suspend fun getAllTips(): Result<List<EducationTip>> = try {
        val response = apiService.getAllTips()
        if (response.isSuccessful) {
            val list = response.body() ?: emptyList()
            Result.success(list)
        } else {
            val err = response.errorBody()?.string() ?: "HTTP ${response.code()}"
            Result.failure(Exception("Error ${response.code()}: $err"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun getTipById(id: String): Result<EducationTip> = try {
        val response = apiService.getTipById(idFilter = "eq.$id")
        if (response.isSuccessful) {
            val tip = response.body()?.firstOrNull()
            if (tip != null) {
                Result.success(tip)
            } else {
                Result.failure(NoSuchElementException("Artikel tidak ditemukan"))
            }
        } else {
            val err = response.errorBody()?.string() ?: "HTTP ${response.code()}"
            Result.failure(Exception("Error ${response.code()}: $err"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun uploadCoverImage(imageBytes: ByteArray): Result<String> = runCatching {
        val fileName = "cover_${UUID.randomUUID()}.jpg"
        val uploadUrl = "$supabaseUrl/storage/v1/object/$storageBucket/$fileName"
        val requestBody = imageBytes.toRequestBody("image/jpeg".toMediaType())

        val response = apiService.uploadImage(
            fullUrl = uploadUrl,
            imageBody = requestBody
        )
        if (!response.isSuccessful) {
            val detail = response.errorBody()?.string() ?: "Tidak ada detail"
            throw Exception("Upload HTTP ${response.code()}: $detail")
        }
        "$supabaseUrl/storage/v1/object/public/$storageBucket/$fileName"
    }

    suspend fun createTip(
        title: String,
        category: String,
        content: String,
        authorName: String,
        imageUrl: String?,
        isFeatured: Boolean
    ): Result<Unit> = try {
        val request = EducationTipRequest(
            title = title.trim(),
            category = category,
            content = content.trim(),
            authorName = authorName.trim(),
            author_id = com.example.recycle.core.data.local.SessionManager.userId,
            imageUrl = imageUrl,
            isFeatured = isFeatured
        )
        val response = apiService.createTip(request)
        if (response.isSuccessful) {
            Result.success(Unit)
        } else {
            val detail = response.errorBody()?.string() ?: "Tidak ada detail"
            Result.failure(Exception("HTTP ${response.code()} - $detail"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun updateTip(
        id: String,
        title: String,
        category: String,
        content: String,
        authorName: String,
        imageUrl: String?,
        isFeatured: Boolean
    ): Result<Unit> = try {
        val request = EducationTipRequest(
            title = title.trim(),
            category = category,
            content = content.trim(),
            authorName = authorName.trim(),
            imageUrl = imageUrl,
            isFeatured = isFeatured
        )
        val response = apiService.updateTip(idFilter = "eq.$id", body = request)
        if (response.isSuccessful) {
            Result.success(Unit)
        } else {
            val detail = response.errorBody()?.string() ?: "Tidak ada detail"
            Result.failure(Exception("HTTP ${response.code()} - $detail"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun deleteTip(id: String): Result<Unit> = try {
        val response = apiService.deleteTip(idFilter = "eq.$id")
        if (response.isSuccessful) {
            Result.success(Unit)
        } else {
            Result.failure(Exception("Gagal menghapus artikel: HTTP ${response.code()}"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }
}