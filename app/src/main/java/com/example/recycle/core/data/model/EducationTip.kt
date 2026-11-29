package com.example.recycle.core.data.model

import androidx.compose.ui.graphics.Color
import com.google.gson.annotations.SerializedName
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import kotlin.math.ceil

// Pemilik: Anggota 4
// Data class tabel education_tips.
data class EducationTip(
    val id: String = "",
    val title: String = "",
    val category: String = "",
    val content: String = "",
    @SerializedName("author_name")
    val authorName: String = "",
    @SerializedName("created_at")
    val createdAt: String = "",
    @SerializedName("image_url")
    val imageUrl: String? = null,
    @SerializedName("is_featured")
    val isFeatured: Boolean = false
) {
    fun getReadTimeMinutes(): Int {
        val wordCount = content.trim().split("\\s+".toRegex()).count { it.isNotEmpty() }
        return maxOf(1, ceil(wordCount / 200.0).toInt())
    }

    /**
     * Format tanggal kompatibel dengan minSdk 24 (Android 7.0).
     */
    fun getFormattedDate(): String {
        val localeId = Locale.Builder().setLanguage("id").setRegion("ID").build()
        val outputFormat = SimpleDateFormat("d MMM yyyy", localeId)
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSSSSXXX",
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss"
        )
        for (pattern in patterns) {
            try {
                val parser = SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val date = parser.parse(createdAt)
                if (date != null) return outputFormat.format(date)
            } catch (_: Exception) {
                // Coba pola format ISO berikutnya
            }
        }
        return createdAt.take(10)
    }

    fun getAuthorInitials(): String {
        return authorName.trim()
            .split("\\s+".toRegex())
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "RC" }
    }
}

data class EducationTipRequest(
    val title: String,
    val category: String,
    val content: String,
    @SerializedName("author_name")
    val authorName: String,
    @SerializedName("author_id")
    val author_id: String? = null,
    @SerializedName("image_url")
    val imageUrl: String? = null,
    @SerializedName("is_featured")
    val isFeatured: Boolean = false
)
enum class EducationCategory(val displayName: String) {
    ALL("Semua"),
    PEMILAHAN("Pemilahan"),
    DAUR_ULANG("Daur Ulang"),
    KOMPOS("Kompos"),
    KOMUNITAS("Komunitas"),
    B3_ELEKTRONIK("B3 & Elektronik"),
    PLASTIK("Plastik"),
    KERTAS("Kertas"),
    LOGAM("Logam"),
    ORGANIK("Organik");

    companion object {
        val formCategories = listOf(
            PEMILAHAN.displayName,
            DAUR_ULANG.displayName,
            KOMPOS.displayName,
            KOMUNITAS.displayName,
            B3_ELEKTRONIK.displayName,
            PLASTIK.displayName,
            KERTAS.displayName,
            LOGAM.displayName,
            ORGANIK.displayName
        )
    }
}

enum class QuickSortType {
    ORGANIK, ANORGANIK, B3, RESIDU
}

data class QuickSortItem(
    val type: QuickSortType,
    val title: String,
    val modalTitle: String,
    val shortDescription: String,
    val modalSubtitle: String,
    val examples: List<String>,
    val accentColor: Color,
    val containerColor: Color
)

object QuickSortDataSource {
    val items = listOf(
        QuickSortItem(
            type = QuickSortType.ORGANIK,
            title = "Organik",
            modalTitle = "Sampah Organik",
            shortDescription = "Mudah terurai, bisa jadi kompos.",
            modalSubtitle = "Mudah terurai, bisa jadi kompos. Contohnya:",
            examples = listOf("Sisa sayur dan buah", "Ampas kopi dan teh", "Daun kering", "Cangkang telur"),
            accentColor = Color(0xFF2E7D32),
            containerColor = Color(0xFFE8F5E9)
        ),
        QuickSortItem(
            type = QuickSortType.ANORGANIK,
            title = "Anorganik",
            modalTitle = "Sampah Anorganik",
            shortDescription = "Bisa didaur ulang dan dijual.",
            modalSubtitle = "Bisa didaur ulang dan memiliki nilai jual. Contohnya:",
            examples = listOf("Botol & gelas plastik bersih", "Kardus dan kertas HVS", "Kaleng minuman aluminium", "Botol kaca bening"),
            accentColor = Color(0xFF1565C0),
            containerColor = Color(0xFFE3F2FD)
        ),
        QuickSortItem(
            type = QuickSortType.B3,
            title = "B3",
            modalTitle = "Sampah B3 (Berbahaya)",
            shortDescription = "Berbahaya, perlu penanganan khusus.",
            modalSubtitle = "Mengandung bahan beracun/berbahaya, jangan dicampur. Contohnya:",
            examples = listOf("Baterai bekas dan aki", "Lampu neon / bohlam pecah", "Ponsel, kabel, dan charger rusak", "Kemasan obat & kaleng aerosol"),
            accentColor = Color(0xFFC62828),
            containerColor = Color(0xFFFFEBEE)
        ),
        QuickSortItem(
            type = QuickSortType.RESIDU,
            title = "Residu",
            modalTitle = "Sampah Residu",
            shortDescription = "Sulit didaur ulang, buang ke TPS.",
            modalSubtitle = "Sulit didaur ulang dan tidak bernilai ekonomis. Contohnya:",
            examples = listOf("Popok sekali pakai & pembalut", "Tisu bekas & puntung rokok", "Kemasan saset berlapis foil", "Styrofoam kotor bekas makanan"),
            accentColor = Color(0xFF424242),
            containerColor = Color(0xFFF5F5F5)
        )
    )
}