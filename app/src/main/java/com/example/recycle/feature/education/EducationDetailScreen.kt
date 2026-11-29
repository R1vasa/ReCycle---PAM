package com.example.recycle.feature.education

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.Recycling
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.recycle.core.data.model.EducationTip
import com.example.recycle.ui.theme.OutlineColor
import com.example.recycle.ui.theme.Primary200
import com.example.recycle.ui.theme.Primary500
import com.example.recycle.ui.theme.Primary700
import com.example.recycle.ui.theme.Primary800
import com.example.recycle.ui.theme.SurfaceGreen
import com.example.recycle.ui.theme.TextPrimary

/**
 * Layar 3: Detail Artikel Edukasi (Konten penuh, Bookmark, Share, Edit/Hapus, CTA Jemput, & Artikel Lainnya).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EducationDetailScreen(
    articleId: String,
    viewModel: EducationViewModel,
    isPengelola: Boolean = false,
    onNavigateBack: () -> Unit,
    onEditClick: (String) -> Unit,
    onArticleClick: (String) -> Unit = {},
    onNavigateToPickup: () -> Unit = {}
) {
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(articleId) {
        viewModel.selectArticle(articleId)
    }

    val article = viewModel.selectedArticle
    val isBookmarked = articleId in viewModel.bookmarkedIds
    val relatedArticles = remember(viewModel.allTips, articleId) {
        viewModel.allTips.filter { it.id != articleId }.take(5)
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = TextPrimary
                        )
                    }
                },
                actions = {
                    if (article != null) {
                        IconButton(onClick = { viewModel.toggleBookmark(article.id) }) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "Simpan Artikel",
                                tint = if (isBookmarked) Primary800 else TextPrimary
                            )
                        }
                        IconButton(
                            onClick = {
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "${article.title}\n\n${article.content}\n\n— Dibagikan dari aplikasi ReCycle"
                                    )
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Bagikan Artikel"))
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = "Bagikan",
                                tint = TextPrimary
                            )
                        }
                        if (isPengelola) {
                            IconButton(onClick = { onEditClick(article.id) }) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "Edit Artikel",
                                    tint = TextPrimary
                                )
                            }
                            IconButton(onClick = { showDeleteDialog = true }) {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = "Hapus Artikel",
                                    tint = Color(0xFFB3261E)
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { innerPadding ->
        if (viewModel.isLoading && article == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Primary800)
            }
        } else if (article == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = viewModel.errorMessage ?: "Artikel tidak ditemukan.",
                    color = Color(0xFF5F6368)
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Badge Kategori
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = SurfaceGreen
                    ) {
                        Text(
                            text = article.category,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = Primary800
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }

                    // Judul Artikel
                    Text(
                        text = article.title,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            lineHeight = 32.sp
                        )
                    )

                    // Info Penulis dengan Avatar Inisial (TE, dll.) & Tanggal
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(SurfaceGreen, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = article.getAuthorInitials(),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Primary800
                                )
                            )
                        }
                        Column {
                            Text(
                                text = article.authorName,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                            )
                            Text(
                                text = "${article.getFormattedDate()} · ${article.getReadTimeMinutes()} menit baca",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFF757575)
                                )
                            )
                        }
                    }

                    // Gambar Sampul 16:9
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(SurfaceGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!article.imageUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = article.imageUrl,
                                contentDescription = article.title,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Eco,
                                contentDescription = null,
                                tint = Primary500.copy(alpha = 0.65f),
                                modifier = Modifier.size(64.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = OutlineColor)

                    // Isi Artikel Utama
                    Text(
                        text = article.content,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = Color(0xFF2B2D2A),
                            lineHeight = 26.sp
                        )
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Banner Ajakan Jemput Sampah (CTA sesuai Prototipe)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFFFF8E1),
                        border = BorderStroke(1.dp, Color(0xFFFFE082).copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocalShipping,
                                contentDescription = null,
                                tint = Primary800,
                                modifier = Modifier.size(28.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Sampah sudah terpilah?",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                )
                                Text(
                                    text = "Ajukan penjemputan dari rumah.",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = Color(0xFF5F6368)
                                    )
                                )
                            }
                            Button(
                                onClick = onNavigateToPickup,
                                colors = ButtonDefaults.buttonColors(containerColor = Primary800),
                                shape = CircleShape,
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "Ajukan",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                        }
                    }
                }

                // Bagian "Artikel lainnya" (Carousel Horizontal sesuai Figma)
                if (relatedArticles.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Artikel lainnya",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        ),
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(relatedArticles, key = { it.id }) { related ->
                            RelatedArticleCard(
                                tip = related,
                                onClick = { onArticleClick(related.id) }
                            )
                        }
                    }
                }
            }
        }

        // Dialog Konfirmasi Hapus
        if (showDeleteDialog && article != null) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Hapus Artikel?") },
                text = { Text("Artikel \"${article.title}\" akan dihapus secara permanen dari daftar edukasi.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showDeleteDialog = false
                            viewModel.deleteArticle(article.id) {
                                onNavigateBack()
                            }
                        }
                    ) {
                        Text("Hapus", color = Color(0xFFB3261E), fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) {
                        Text("Batal", color = TextPrimary)
                    }
                }
            )
        }
    }
}

@Composable
private fun RelatedArticleCard(
    tip: EducationTip,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(230.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, OutlineColor)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(SurfaceGreen),
                contentAlignment = Alignment.Center
            ) {
                if (!tip.imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = tip.imageUrl,
                        contentDescription = tip.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.Eco,
                        contentDescription = null,
                        tint = Primary500.copy(alpha = 0.7f),
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = tip.category,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = Primary700
                    )
                )
                Text(
                    text = tip.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${tip.getReadTimeMinutes()} menit baca",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color(0xFF757575)
                    )
                )
            }
        }
    }
}