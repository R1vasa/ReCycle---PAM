package com.example.recycle.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Recycling
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.recycle.core.data.model.EducationTip
import com.example.recycle.core.data.model.DropPoint
import com.example.recycle.core.util.rememberHasInternetConnection
import com.example.recycle.feature.auth.SessionState
import com.example.recycle.feature.droppoint.DropPointListScreen
import com.example.recycle.feature.droppoint.DropPointViewModel
import com.example.recycle.feature.education.EducationNavGraph
import com.example.recycle.feature.education.EducationViewModel
import com.example.recycle.feature.home.CatalogItemSummary
import com.example.recycle.feature.home.HomeScreen
import com.example.recycle.ui.theme.Dimens
import com.example.recycle.ui.theme.Primary800
import com.example.recycle.ui.theme.ReCycleTheme
import com.example.recycle.ui.theme.TextPrimary
import com.example.recycle.ui.theme.TextSecondary

@Composable
fun MainScreen(
    session: SessionState.LoggedIn,
    onLogout: () -> Unit,
    onDropPointClick: (DropPoint) -> Unit = {},
    onAddDropPoint: () -> Unit = {},
    dropPointViewModel: DropPointViewModel,
    educationViewModel: EducationViewModel = viewModel()
) {
    val hasInternetConnection = rememberHasInternetConnection()

    // Sinkronisasi data tips saat MainScreen dimuat (setelah user login)
    LaunchedEffect(hasInternetConnection) {
        if (hasInternetConnection) {
            educationViewModel.loadTips()
        }
    }

    MainScreenContent(
        session = session,
        educationTips = educationViewModel.featuredTips.ifEmpty { educationViewModel.allTips.take(5) },
        onLogout = onLogout,
        onDropPointClick = onDropPointClick,
        onAddDropPoint = onAddDropPoint,
        dropPointViewModel = dropPointViewModel,
        isOffline = !hasInternetConnection,
        onRetry = educationViewModel::loadTips,
        educationViewModel = educationViewModel
    )
}

@Composable
private fun MainScreenContent(
    session: SessionState.LoggedIn,
    educationTips: List<EducationTip>,
    onLogout: () -> Unit,
    onDropPointClick: (DropPoint) -> Unit = {},
    onAddDropPoint: () -> Unit = {},
    dropPointViewModel: DropPointViewModel? = null,
    isOffline: Boolean = false,
    onRetry: () -> Unit = {},
    educationViewModel: EducationViewModel = viewModel()
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var isViewingEducation by rememberSaveable { mutableStateOf(false) }
    var educationInitialArticleId by rememberSaveable { mutableStateOf<String?>(null) }
    var showBottomBar by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(isViewingEducation) {
        if (isViewingEducation) {
            educationViewModel.loadTips()
        }
    }

    val sampleCatalog = listOf(
        CatalogItemSummary("1", "Botol PET Bening", "Plastik", "Rp 4.500", "Botol air mineral dan minuman ringan berbahan"),
        CatalogItemSummary("2", "Gelas Plastik PP", "Plastik", "Rp 3.000", "Gelas air mineral dan wadah minuman berbahan"),
        CatalogItemSummary("3", "Kardus", "Kertas", "Rp 2.000", "Kardus bekas kemasan dalam kondisi kering. Lipat"),
        CatalogItemSummary("4", "Koran & HVS", "Kertas", "Rp 2.500", "Koran bekas, kertas HVS, dan buku tulis. Hindari")
    )

    // Hitung sapaan berdasarkan nama email bila nama lengkap belum ada
    val displayName = session.email?.substringBefore("@")?.replaceFirstChar { it.uppercase() } ?: "Rina"
    val userInitials = if (displayName.length >= 2) displayName.take(2).uppercase() else "RW"

    Scaffold(
        bottomBar = {
            if (showBottomBar && !isViewingEducation) {
                NavigationBar(containerColor = Color.White) {
                    val navColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Primary800,
                        selectedTextColor = Primary800,
                        indicatorColor = Color(0xFFDCF3D5),
                        unselectedIconColor = Color(0xFF5F6368),
                        unselectedTextColor = Color(0xFF5F6368)
                    )

                    // 1. Tab Beranda
                    NavigationBarItem(
                        selected = selectedTab == 0 && !isViewingEducation,
                        onClick = {
                            selectedTab = 0
                            isViewingEducation = false
                            showBottomBar = true
                        },
                        icon = { Icon(Icons.Outlined.Home, contentDescription = "Beranda") },
                        label = { Text("Beranda") },
                        colors = navColors
                    )

                    // 2. Tab Setor Sampah
                    NavigationBarItem(
                        selected = selectedTab == 1 && !isViewingEducation,
                        onClick = {
                            selectedTab = 1
                            isViewingEducation = false
                            showBottomBar = true
                        },
                        icon = { Icon(Icons.Outlined.Recycling, contentDescription = "Setor Sampah") },
                        label = { Text("Setor Sampah") },
                        colors = navColors
                    )

                    // 3. Tab Lokasi (Direktori Bank Sampah)
                    NavigationBarItem(
                        selected = selectedTab == 2 && !isViewingEducation,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Outlined.LocationOn, contentDescription = "Lokasi") },
                        label = { Text("Lokasi") },
                        colors = navColors
                    )

                    // 4. Tab Profil
                    NavigationBarItem(
                        selected = selectedTab == 3 && !isViewingEducation,
                        onClick = {
                            selectedTab = 3
                            isViewingEducation = false
                            showBottomBar = true
                        },
                        icon = { Icon(Icons.Outlined.Person, contentDescription = "Profil") },
                        label = { Text("Profil") },
                        colors = navColors
                    )
                }
            }
        }
    ) { innerPadding ->
        if (isViewingEducation) {
            Box(modifier = Modifier.padding(innerPadding)) {
                EducationNavGraph(
                    viewModel = educationViewModel,
                    isPengelola = session.isPengelola,
                    initialArticleId = educationInitialArticleId,
                    onExitEducation = {
                        isViewingEducation = false
                        educationInitialArticleId = null
                        selectedTab = 0
                        showBottomBar = true
                    },
                    onBottomBarVisibilityChanged = { visible ->
                        showBottomBar = visible
                    }
                )
            }
        } else {
            when (selectedTab) {
                0 -> {
                    HomeScreen(
                        userName = displayName,
                        userGreeting = "Selamat siang,",
                        userInitials = userInitials,
                        educationTips = educationTips,
                        catalogItems = sampleCatalog,
                        isOffline = isOffline,
                        onRetry = onRetry,
                        onNotificationClick = { /* Notifikasi */ },
                        onAjukanJemputClick = {
                            selectedTab = 1
                        },
                        onPricesClick = { /* Scroll ke katalog atau buka katalog */ },
                        onLocationClick = { selectedTab = 2 },
                        onEducationClick = {
                            educationInitialArticleId = null
                            isViewingEducation = true
                        },
                        onHistoryClick = {
                            selectedTab = 1
                        },
                        onSeeAllEducationClick = {
                            educationInitialArticleId = null
                            isViewingEducation = true
                        },
                        onEducationItemClick = { tip: EducationTip ->
                            educationViewModel.selectArticle(tip.id)
                            educationInitialArticleId = tip.id
                            isViewingEducation = true
                        },
                        onSeeAllCatalogClick = { /* Hubungkan ke katalog tim A3 */ },
                        onCatalogItemClick = { /* Hubungkan ke detail katalog tim A3 */ },
                        modifier = Modifier.padding(innerPadding)
                    )
                }

                1 -> {
                    // Placeholder Setor Sampah / Riwayat Pengajuan (Fitur Anggota 1)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(Dimens.Space5),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Recycling,
                            contentDescription = null,
                            tint = Primary800,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        Text(
                            text = "Setor Sampah & Riwayat",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = "Halaman pengajuan jemput sampah dan riwayat milik Anda.",
                            color = TextSecondary,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }

                2 -> dropPointViewModel?.let { sharedDropPointViewModel ->
                    DropPointListScreen(
                        isPengelola = session.isPengelola,
                        viewModel = sharedDropPointViewModel,
                        onDropPointClick = onDropPointClick,
                        onNavigateToAdd = onAddDropPoint,
                        modifier = Modifier.padding(innerPadding)
                    )
                }

                3 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(Dimens.Space5),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Profil Akun",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Row(modifier = Modifier.padding(top = 8.dp)) {
                            Text(session.email ?: "-", color = TextSecondary)
                        }
                        Text("Peran: ${session.role}", color = TextSecondary)
                        OutlinedButton(
                            onClick = onLogout,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = Dimens.Space6)
                        ) {
                            Text("Logout")
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun PreviewMain() {
    val previewTips = listOf(
        EducationTip(
            id = "1",
            title = "Panduan Memilah Sampah Rumah Tangga dalam 5 Langkah",
            category = "Pemilahan",
            content = "Memilah sampah dari rumah membantu proses daur ulang lebih cepat dan bernilai.",
            authorName = "Tim ReCycle",
            isFeatured = true
        ),
        EducationTip(
            id = "2",
            title = "Kenapa Botol Plastik Harus Dibilas Sebelum Disetor?",
            category = "Daur Ulang",
            content = "Sisa minuman dapat mencemari tumpukan plastik lainnya di bank sampah.",
            authorName = "Tim ReCycle",
            isFeatured = true
        )
    )

    ReCycleTheme {
        MainScreenContent(
            session = SessionState.LoggedIn("warga@contoh.com", "warga"),
            educationTips = previewTips,
            onLogout = {}
        )
    }
}
