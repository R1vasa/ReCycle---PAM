package com.example.recycle.feature.education

import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.filled.Check
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.compose.*
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.recycle.ui.navigation.Routes
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Article
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.recycle.core.data.model.EducationCategory
import com.example.recycle.core.data.model.QuickSortDataSource
import com.example.recycle.feature.education.components.EducationItemCard
import com.example.recycle.feature.education.components.QuickSortBottomSheet
import com.example.recycle.feature.education.components.QuickSortCard
import com.example.recycle.ui.theme.OutlineColor
import com.example.recycle.ui.theme.Primary800
import com.example.recycle.ui.theme.ScreenBackground
import com.example.recycle.ui.theme.SurfaceGreen
import com.example.recycle.ui.theme.TextPrimary

/**
 * Layar 1: Hub Edukasi Pemilahan (Carousel Sorotan, Grid Panduan Pilah Cepat, & 3 Artikel Terbaru).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EducationHubScreen(
    viewModel: EducationViewModel,
    isPengelola: Boolean = false,
    onNavigateBack: () -> Unit,
    onNavigateToAllArticles: (String?) -> Unit,
    onArticleClick: (String) -> Unit,
    onAddArticleClick: () -> Unit
) {
    val quickSortItems = QuickSortDataSource.items
    val exploreTopics = EducationCategory.formCategories

    Scaffold(
        containerColor = ScreenBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Edukasi Pemilahan",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ScreenBackground)
            )
        }
    ) { innerPadding ->
        if (viewModel.isLoading && viewModel.allTips.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Primary800)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // 1. Carousel Artikel Sorotan
                if (viewModel.featuredTips.isNotEmpty()) {
                    item {
                        FeaturedEducationCarousel(
                            tips = viewModel.featuredTips,
                            onArticleClick = onArticleClick
                        )
                    }
                }

                // 2. Panduan Pilah Cepat (Grid 2x2)
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Panduan pilah cepat",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )

                        quickSortItems.chunked(2).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowItems.forEach { item ->
                                    QuickSortCard(
                                        item = item,
                                        onClick = { viewModel.openQuickSortSheet(item) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (rowItems.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                // 3. Jelajahi Topik (Chip Baris Horizontal sesuai Figma)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Jelajahi topik",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            ),
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(exploreTopics) { topic ->
                                Surface(
                                    onClick = {
                                        // Set filter aktif lalu navigasi ke daftar artikel
                                        viewModel.onCategorySelect(topic)
                                        onNavigateToAllArticles(topic)
                                    },
                                    shape = CircleShape,
                                    color = Color.White,
                                    border = BorderStroke(1.dp, OutlineColor)
                                ) {
                                    Text(
                                        text = topic,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = TextPrimary,
                                            fontWeight = FontWeight.Medium
                                        ),
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Header Section Artikel Terbaru ("Semua artikel >")
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Artikel terbaru",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )
                        TextButton(
                            onClick = { onNavigateToAllArticles(null) },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                        ) {
                            Text(
                                text = "Semua artikel  >",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = Primary800
                                )
                            )
                        }
                    }
                }

                // 5. Daftar 3 Artikel Terbaru
                if (viewModel.errorMessage != null && viewModel.allTips.isEmpty()) {
                    item {
                        EmptyOrErrorSection(
                            message = viewModel.errorMessage!!,
                            actionLabel = "Muat Ulang",
                            onActionClick = { viewModel.loadTips() },
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }
                } else if (viewModel.latestTips.isEmpty()) {
                    item {
                        EmptyOrErrorSection(
                            message = if (isPengelola) {
                                "Belum ada artikel edukasi. Tekan tombol + untuk menulis artikel pertama."
                            } else {
                                "Belum ada artikel edukasi saat ini."
                            },
                            actionLabel = if (isPengelola) "Tulis Artikel" else "Muat Ulang",
                            onActionClick = if (isPengelola) onAddArticleClick else { { viewModel.loadTips() } },
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }
                } else {
                    items(viewModel.latestTips, key = { it.id }) { tip ->
                        EducationItemCard(
                            tip = tip,
                            onClick = { onArticleClick(tip.id) },
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }
                }

                // 6. Tombol Outlined Penuh "Lihat Semua Artikel" di Bawah Daftar
                item {
                    androidx.compose.material3.OutlinedButton(
                        onClick = { onNavigateToAllArticles(null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, OutlineColor),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = Primary800
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Article,
                            contentDescription = null,
                            tint = Primary800,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Lihat Semua Artikel",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = Primary800
                            )
                        )
                    }
                }
            }
        }

        // Modal Bottom Sheet Panduan Pilah Cepat
        viewModel.selectedQuickSort?.let { selectedItem ->
            QuickSortBottomSheet(
                item = selectedItem,
                onDismiss = { viewModel.dismissQuickSortSheet() }
            )
        }
    }
}

/**
 * Layar 2: Daftar Semua Artikel Edukasi dengan Search Bar & Filter Kategori.
 */
/**
 * Layar 2: Daftar Semua Artikel Edukasi dengan Search Bar Kapsul, Filter Chip Kapsul, & FAB Tulis Artikel.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleListScreen(
    viewModel: EducationViewModel,
    isPengelola: Boolean = false,
    onNavigateBack: () -> Unit,
    onArticleClick: (String) -> Unit,
    onAddArticleClick: () -> Unit
) {
    val categories = EducationCategory.entries.map { it.displayName }

    Scaffold(
        containerColor = ScreenBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Artikel Edukasi",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ScreenBackground)
            )
        },
        floatingActionButton = {
            if (isPengelola) {
                androidx.compose.material3.ExtendedFloatingActionButton(
                    onClick = onAddArticleClick,
                    containerColor = Primary800,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(16.dp),
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = null
                        )
                    },
                    text = {
                        Text(
                            text = "Tulis Artikel",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Search Bar Kapsul dengan latar hijau lembut
            OutlinedTextField(
                value = viewModel.searchQuery,
                onValueChange = { viewModel.onSearchQueryChange(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                placeholder = {
                    Text(
                        text = "Cari artikel atau penulis",
                        color = Color(0xFF5F6368)
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = Color(0xFF5F6368)
                    )
                },
                trailingIcon = {
                    if (viewModel.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Hapus Pencarian"
                            )
                        }
                    }
                },
                singleLine = true,
                shape = CircleShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFFEEF2EC),
                    unfocusedContainerColor = Color(0xFFEEF2EC),
                    focusedBorderColor = Primary800,
                    unfocusedBorderColor = Color.Transparent
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Filter Chips Kategori — desain sesuai prototipe:
            // Chip aktif: latar hijau Primary800, teks putih, ikon centang
            // Chip non-aktif: latar putih, border OutlineColor tipis, teks TextPrimary
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    val isSelected = viewModel.selectedCategory.equals(category, ignoreCase = true)
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.onCategorySelect(category) },
                        leadingIcon = if (isSelected) {
                            {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = Color.White
                                )
                            }
                        } else null,
                        label = {
                            Text(
                                text = category,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (isSelected) Color.White else TextPrimary
                                )
                            )
                        },
                        shape = CircleShape,
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            selectedBorderColor = Color.Transparent,
                            selectedBorderWidth = 0.dp,
                            borderColor = OutlineColor,
                            borderWidth = 1.dp
                        ),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Primary800,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White,
                            labelColor = TextPrimary
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Daftar Artikel Hasil Filter
            if (viewModel.isLoading && viewModel.allTips.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Primary800)
                }
            } else if (viewModel.filteredTips.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyOrErrorSection(
                        message = "Tidak ada artikel yang cocok dengan kata kunci atau kategori ini.",
                        actionLabel = "Reset Filter",
                        onActionClick = {
                            viewModel.onSearchQueryChange("")
                            viewModel.onCategorySelect("Semua")
                        }
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(viewModel.filteredTips, key = { it.id }) { tip ->
                        EducationItemCard(
                            tip = tip,
                            onClick = { onArticleClick(tip.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyOrErrorSection(
    message: String,
    actionLabel: String,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, OutlineColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(SurfaceGreen, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Article,
                    contentDescription = null,
                    tint = Primary800
                )
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color(0xFF49454F),
                    textAlign = TextAlign.Center
                )
            )
            Button(
                onClick = onActionClick,
                colors = ButtonDefaults.buttonColors(containerColor = Primary800),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(text = actionLabel)
            }
        }
    }
}

@Composable
fun EducationNavGraph(
    viewModel: EducationViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    isPengelola: Boolean = false,
    initialArticleId: String? = null,
    onExitEducation: () -> Unit = {},
    onBottomBarVisibilityChanged: (Boolean) -> Unit = {}
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    LaunchedEffect(currentRoute) {
        val showBottomBar = currentRoute == Routes.educationHub || currentRoute == Routes.articleList || currentRoute == null
        onBottomBarVisibilityChanged(showBottomBar)
    }

    LaunchedEffect(initialArticleId) {
        if (!initialArticleId.isNullOrEmpty()) {
            navController.navigate(Routes.articleDetail(initialArticleId))
        }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.educationHub
    ) {
        composable(Routes.educationHub) {
            EducationHubScreen(
                viewModel = viewModel,
                isPengelola = isPengelola,
                onNavigateBack = onExitEducation,
                onNavigateToAllArticles = { filterCategory ->
                    // Set filter sebelum navigasi agar chip sudah aktif saat masuk
                    viewModel.onCategorySelect(filterCategory ?: "Semua")
                    navController.navigate(Routes.articleList)
                },
                onArticleClick = { id -> navController.navigate(Routes.articleDetail(id)) },
                onAddArticleClick = { navController.navigate(Routes.articleForm) }
            )
        }
        composable(Routes.articleList) {
            ArticleListScreen(
                viewModel = viewModel,
                isPengelola = isPengelola,
                onNavigateBack = {
                    // Reset filter saat keluar agar tidak persist saat masuk lagi
                    viewModel.onCategorySelect("Semua")
                    viewModel.onSearchQueryChange("")
                    navController.popBackStack()
                },
                onArticleClick = { id -> navController.navigate(Routes.articleDetail(id)) },
                onAddArticleClick = { navController.navigate(Routes.articleForm) }
            )
        }
        composable(Routes.articleDetail) { backStackEntry ->
            val articleId = backStackEntry.arguments?.getString("articleId") ?: return@composable
            EducationDetailScreen(
                articleId = articleId,
                viewModel = viewModel,
                isPengelola = isPengelola,
                onNavigateBack = {
                    if (!navController.popBackStack()) {
                        onExitEducation()
                    }
                },
                onEditClick = { id -> navController.navigate(Routes.articleEdit(id)) },
                onArticleClick = { nextId -> navController.navigate(Routes.articleDetail(nextId)) }
            )
        }
        composable(Routes.articleEdit) { backStackEntry ->
            val articleId = backStackEntry.arguments?.getString("articleId")
            EducationFormScreen(
                articleId = articleId,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Routes.articleForm) {
            EducationFormScreen(
                articleId = null,
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}