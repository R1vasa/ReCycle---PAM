package com.example.recycle.feature.education

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.recycle.core.data.model.EducationTip
import com.example.recycle.core.data.model.QuickSortItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

// Pemilik: Anggota 4
class EducationViewModel(
    private val repository: EducationRepository = EducationRepository()
) : ViewModel() {

    var allTips by mutableStateOf<List<EducationTip>>(emptyList())
        private set

    var searchQuery by mutableStateOf("")
        private set

    var selectedCategory by mutableStateOf("Semua")
        private set

    var selectedQuickSort by mutableStateOf<QuickSortItem?>(null)
        private set

    var selectedArticle by mutableStateOf<EducationTip?>(null)
        private set

    var bookmarkedIds by mutableStateOf<Set<String>>(emptySet())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isSubmitting by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var successMessage by mutableStateOf<String?>(null)
        private set

    val featuredTips: List<EducationTip>
        get() = allTips.filter { it.isFeatured }.ifEmpty { allTips.take(3) }

    val latestTips: List<EducationTip>
        get() = allTips.take(3)

    val filteredTips: List<EducationTip>
        get() = allTips.filter { tip ->
            val matchesCategory = selectedCategory == "Semua" ||
                    tip.category.equals(selectedCategory, ignoreCase = true)
            val matchesQuery = searchQuery.isBlank() ||
                    tip.title.contains(searchQuery, ignoreCase = true) ||
                    tip.authorName.contains(searchQuery, ignoreCase = true)
            matchesCategory && matchesQuery
        }

    init {
        loadTips()
    }

    fun loadTips() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            repository.getAllTips()
                .onSuccess { tips ->
                    android.util.Log.d("EducationVM", "Berhasil memuat ${tips.size} tips edukasi")
                    allTips = tips
                }
                .onFailure { exception ->
                    android.util.Log.e("EducationVM", "Gagal memuat tips: ${exception.message}", exception)
                    errorMessage = exception.message ?: "Data belum dapat dimuat. Periksa koneksi lalu coba lagi."
                }
            isLoading = false
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQuery = query
    }

    fun onCategorySelect(category: String) {
        selectedCategory = category
    }

    fun openQuickSortSheet(item: QuickSortItem) {
        selectedQuickSort = item
    }

    fun dismissQuickSortSheet() {
        selectedQuickSort = null
    }

    fun selectArticle(articleId: String) {
        val cached = allTips.find { it.id == articleId }
        if (cached != null) {
            selectedArticle = cached
        } else {
            viewModelScope.launch {
                isLoading = true
                repository.getTipById(articleId)
                    .onSuccess { tip ->
                        selectedArticle = tip
                    }
                    .onFailure { exception ->
                        android.util.Log.e("EducationVM", "Gagal memuat detail artikel $articleId: ${exception.message}", exception)
                        errorMessage = exception.message ?: "Gagal memuat detail artikel."
                    }
                isLoading = false
            }
        }
    }

    fun toggleBookmark(articleId: String) {
        bookmarkedIds = if (articleId in bookmarkedIds) {
            bookmarkedIds - articleId
        } else {
            bookmarkedIds + articleId
        }
    }

    fun saveArticle(
        context: Context,
        articleId: String? = null,
        title: String,
        category: String,
        content: String,
        authorName: String,
        selectedImageUri: Uri?,
        existingImageUrl: String? = null,
        isFeatured: Boolean,
        onSuccessNavigateBack: () -> Unit
    ) {
        viewModelScope.launch {
            isSubmitting = true
            errorMessage = null

            var finalImageUrl = existingImageUrl

            if (selectedImageUri != null) {
                val compressedBytes = compressImageUri(context, selectedImageUri)
                if (compressedBytes == null) {
                    isSubmitting = false
                    errorMessage = "Gagal memproses gambar."
                    return@launch
                }

                val uploadResult = repository.uploadCoverImage(compressedBytes)
                if (uploadResult.isFailure) {
                    val reason = uploadResult.exceptionOrNull()?.message ?: "Gagal mengunggah gambar sampul."
                    isSubmitting = false
                    errorMessage = reason
                    return@launch
                }
                finalImageUrl = uploadResult.getOrNull()
            }

            val result = if (articleId == null) {
                repository.createTip(title, category, content, authorName, finalImageUrl, isFeatured)
            } else {
                repository.updateTip(articleId, title, category, content, authorName, finalImageUrl, isFeatured)
            }

            result.onSuccess {
                isSubmitting = false
                successMessage = if (articleId == null) "Artikel berhasil diterbitkan." else "Artikel berhasil diperbarui."
                loadTips()
                onSuccessNavigateBack()
            }.onFailure { err ->
                isSubmitting = false
                errorMessage = "Gagal menyimpan artikel: ${err.message}"
            }
        }
    }

    fun deleteArticle(articleId: String, onSuccessNavigateBack: () -> Unit) {
        viewModelScope.launch {
            isSubmitting = true
            errorMessage = null
            repository.deleteTip(articleId)
                .onSuccess {
                    successMessage = "Artikel berhasil dihapus."
                    loadTips()
                    onSuccessNavigateBack()
                }
                .onFailure {
                    errorMessage = "Gagal menghapus artikel."
                }
            isSubmitting = false
        }
    }

    fun clearMessages() {
        errorMessage = null
        successMessage = null
    }

    private suspend fun compressImageUri(context: Context, uri: Uri): ByteArray? =
        withContext(Dispatchers.IO) {
            try {
                val inputStream = context.contentResolver.openInputStream(uri) ?: return@withContext null
                val bitmap = BitmapFactory.decodeStream(inputStream)
                inputStream.close()
                if (bitmap == null) return@withContext null

                val outputStream = ByteArrayOutputStream()
                var quality = 85
                bitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)

                while (outputStream.toByteArray().size > 1_500_000 && quality > 30) {
                    outputStream.reset()
                    quality -= 15
                    bitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
                }
                outputStream.toByteArray()
            } catch (_: Exception) {
                null
            }
        }
}
