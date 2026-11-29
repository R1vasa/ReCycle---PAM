package com.example.recycle.feature.education

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.recycle.core.data.model.EducationCategory
import com.example.recycle.ui.theme.OutlineColor
import com.example.recycle.ui.theme.Primary200
import com.example.recycle.ui.theme.Primary500
import com.example.recycle.ui.theme.Primary700
import com.example.recycle.ui.theme.Primary800
import com.example.recycle.ui.theme.ScreenBackground
import com.example.recycle.ui.theme.SurfaceGreen
import com.example.recycle.ui.theme.TextPrimary

private val RedAsterisk = Color(0xFFD32F2F)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EducationFormScreen(
    articleId: String? = null,
    viewModel: EducationViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val isEditMode = articleId != null

    val categories = EducationCategory.formCategories

    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var categoryExpanded by remember { mutableStateOf(false) }
    var authorName by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var isFeatured by remember { mutableStateOf(false) }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var existingImageUrl by remember { mutableStateOf<String?>(null) }
    var isInitialized by remember { mutableStateOf(false) }

    var titleError by remember { mutableStateOf<String?>(null) }
    var categoryError by remember { mutableStateOf<String?>(null) }
    var authorError by remember { mutableStateOf<String?>(null) }
    var contentError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(articleId, viewModel.allTips) {
        if (isEditMode && !isInitialized) {
            val target = viewModel.allTips.find { it.id == articleId } ?: viewModel.selectedArticle
            if (target != null) {
                title = target.title.take(100)
                category = target.category
                authorName = target.authorName
                content = target.content
                isFeatured = target.isFeatured
                existingImageUrl = target.imageUrl
                isInitialized = true
            } else {
                viewModel.selectArticle(articleId)
            }
        }
    }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
        }
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditMode) "Edit Artikel" else "Tulis Artikel",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Tutup",
                            tint = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Konten form yang bisa di-scroll
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 8.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
            // 1. Gambar sampul *
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RequiredFieldLabel(text = "Gambar sampul")

                val dashedBorderColor = Primary200
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(172.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .drawBehind {
                            val stroke = Stroke(
                                width = 1.5.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                            )
                            drawRoundRect(
                                color = dashedBorderColor,
                                style = stroke,
                                cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx())
                            )
                        }
                        .clickable { imagePickerLauncher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    val previewModel: Any? = selectedImageUri ?: existingImageUrl
                    if (previewModel != null) {
                        AsyncImage(
                            model = previewModel,
                            contentDescription = "Pratinjau gambar sampul",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(SurfaceGreen, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AddPhotoAlternate,
                                    contentDescription = null,
                                    tint = Primary500,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Text(
                                text = "Pilih gambar",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    color = Primary700
                                )
                            )
                            Text(
                                text = "Rasio 16:9 disarankan, maks. 10 MB",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color(0xFF5F6368)
                                )
                            )
                        }
                    }
                }
            }

            // 2. Judul artikel * + Counter 0/100
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        if (it.length <= 100) {
                            title = it
                            titleError = null
                        }
                    },
                    label = { RequiredFieldLabel(text = "Judul artikel", isFieldLabel = true) },
                    isError = titleError != null,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        errorContainerColor = Color.White,
                        focusedBorderColor = Primary800,
                        unfocusedBorderColor = OutlineColor
                    )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = titleError ?: "",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.error
                        )
                    )
                    Text(
                        text = "${title.length}/100",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFF5F6368),
                            textAlign = TextAlign.End
                        )
                    )
                }
            }

            // 3. Kategori * (Dropdown kompatibel semua versi Material 3)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = { RequiredFieldLabel(text = "Kategori", isFieldLabel = true) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Sell,
                                contentDescription = null,
                                tint = Color(0xFF5F6368)
                            )
                        },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Filled.ArrowDropDown,
                                contentDescription = "Pilih kategori",
                                tint = Color(0xFF5F6368)
                            )
                        },
                        isError = categoryError != null,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            errorContainerColor = Color.White,
                            focusedBorderColor = Primary800,
                            unfocusedBorderColor = OutlineColor
                        )
                    )
                    // Overlay transparan agar seluruh kotak bisa diklik untuk membuka dropdown
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { categoryExpanded = true }
                    )
                    DropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = { categoryExpanded = false },
                        modifier = Modifier.background(Color.White)
                    ) {
                        categories.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option, color = TextPrimary) },
                                onClick = {
                                    category = option
                                    categoryError = null
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }
                if (categoryError != null) {
                    Text(
                        text = categoryError!!,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }

            // 4. Penulis *
            OutlinedTextField(
                value = authorName,
                onValueChange = {
                    authorName = it
                    authorError = null
                },
                label = { RequiredFieldLabel(text = "Penulis", isFieldLabel = true) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = null,
                        tint = Color(0xFF5F6368)
                    )
                },
                isError = authorError != null,
                supportingText = authorError?.let { err -> { Text(err) } },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    errorContainerColor = Color.White,
                    focusedBorderColor = Primary800,
                    unfocusedBorderColor = OutlineColor
                )
            )

            // 5. Isi artikel *
            OutlinedTextField(
                value = content,
                onValueChange = {
                    content = it
                    contentError = null
                },
                label = { RequiredFieldLabel(text = "Isi artikel", isFieldLabel = true) },
                isError = contentError != null,
                supportingText = {
                    Text(
                        text = contentError ?: "Gunakan bahasa yang sederhana dan mudah dipraktikkan."
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    errorContainerColor = Color.White,
                    focusedBorderColor = Primary800,
                    unfocusedBorderColor = OutlineColor
                )
            )

            // 6. Kartu Tampilkan di Sorotan
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                border = BorderStroke(1.dp, OutlineColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.StarBorder,
                        contentDescription = null,
                        tint = Primary700,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tampilkan di Sorotan",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        )
                        Text(
                            text = "Muncul di carousel Beranda dan halaman Edukasi.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color(0xFF5F6368)
                            )
                        )
                    }
                    Switch(
                        checked = isFeatured,
                        onCheckedChange = { isFeatured = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = Primary800
                        )
                    )
                }
            }

            if (viewModel.errorMessage != null) {
                Text(
                    text = viewModel.errorMessage!!,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Medium
                    )
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            } // end inner scrollable Column

            // --- Sticky Footer: Tombol Batal & Terbitkan ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onNavigateBack,
                        enabled = !viewModel.isSubmitting,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, OutlineColor),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White,
                            contentColor = Primary800
                        )
                    ) {
                        Text(
                            text = "Batal",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = Primary800
                            )
                        )
                    }

                    Button(
                        onClick = {
                            var hasError = false
                            if (title.isBlank()) {
                                titleError = "Masukkan judul artikel"
                                hasError = true
                            }
                            if (category.isBlank()) {
                                categoryError = "Pilih kategori artikel"
                                hasError = true
                            }
                            if (authorName.isBlank()) {
                                authorError = "Masukkan nama penulis"
                                hasError = true
                            }
                            if (content.trim().length < 20) {
                                contentError = "Isi artikel minimal 20 karakter"
                                hasError = true
                            }
                            if (!hasError) {
                                viewModel.saveArticle(
                                    context = context,
                                    articleId = articleId,
                                    title = title.trim(),
                                    category = category,
                                    content = content.trim(),
                                    authorName = authorName.trim(),
                                    selectedImageUri = selectedImageUri,
                                    existingImageUrl = existingImageUrl,
                                    isFeatured = isFeatured,
                                    onSuccessNavigateBack = onNavigateBack
                                )
                            }
                        },
                        enabled = !viewModel.isSubmitting,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = Primary800)
                    ) {
                        if (viewModel.isSubmitting) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Upload,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isEditMode) "Simpan" else "Terbitkan",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    }
                }
            }
        } // end outer Column
    } // end Scaffold
}

@Composable
private fun RequiredFieldLabel(
    text: String,
    isFieldLabel: Boolean = false
) {
    val baseStyle = if (isFieldLabel) {
        MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF5F6368))
    } else {
        MaterialTheme.typography.labelLarge.copy(
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )
    }

    Text(
        text = buildAnnotatedString {
            append(text)
            append(" ")
            withStyle(SpanStyle(color = RedAsterisk, fontWeight = FontWeight.Bold)) {
                append("*")
            }
        },
        style = baseStyle
    )
}