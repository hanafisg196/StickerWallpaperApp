package com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.sticker


import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Crop
import androidx.compose.material.icons.outlined.CropFree
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.animestickerappforwhatsapp.anime_sticker.ui.theme.AppColors
import com.canhub.cropper.CropImageContract
import com.canhub.cropper.CropImageContractOptions
import com.canhub.cropper.CropImageOptions
import com.canhub.cropper.CropImageView
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.segmentation.subject.SubjectSegmentation
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenterOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import androidx.core.graphics.scale
import androidx.core.graphics.toColorInt
import com.animestickerappforwhatsapp.anime_sticker.data.model.Category
import com.animestickerappforwhatsapp.anime_sticker.provider.addStickerPackToWhatsApp
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.CategoryViewModel
import com.animestickerappforwhatsapp.anime_sticker.screens.dashboard.viewmodel.StickerDetailViewModel
import com.animestickerappforwhatsapp.anime_sticker.utils.showErrorToast
import com.animestickerappforwhatsapp.anime_sticker.utils.showSuccessToast
import com.pixplicity.easyprefs.library.Prefs
import org.koin.androidx.compose.koinViewModel
import kotlin.time.Duration.Companion.milliseconds

/**
 * State untuk 1 sticker di dalam pack (tray icon + list sticker item)
 */
data class StickerItem(
    val id: String,
    val uri: Uri,
    val isTrayIcon: Boolean = false
)

enum class ImageAction {
    CROP_CIRCLE,
    CROP_SQUARE,
    REMOVE_BACKGROUND
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadScreen(
    navController: NavController,
    stickerViewModel : StickerDetailViewModel = koinViewModel(),
    categoryViewModel : CategoryViewModel = koinViewModel()
) {
    LaunchedEffect(Unit) {
        categoryViewModel.getCategories()
    }
    val uploadSuccess by stickerViewModel.uploadSuccess.observeAsState(initial = false)
    val uploadError by stickerViewModel.uploadError.observeAsState()
    val categories by categoryViewModel.categories.observeAsState(initial = emptyList())
    val isUploadingSticker by stickerViewModel.isUploadingSticker.observeAsState(initial = false)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val activity = context as? Activity
    var packName by remember { mutableStateOf("") }
    var publisher by remember { mutableStateOf("") }
    var publisherEmail by remember { mutableStateOf("") }
    var website by remember { mutableStateOf("") }
    var privacyPolicyUrl by remember { mutableStateOf("") }
    var licenseAgreementUrl by remember { mutableStateOf("") }
    val selectedCategories = remember { mutableStateListOf<String>() }

    var trayIconUri by remember { mutableStateOf<Uri?>(null) }
    val stickerList = remember { mutableStateListOf<StickerItem>() }


    var pendingPickedUri by remember { mutableStateOf<Uri?>(null) }
    var isPickingTrayIcon by remember { mutableStateOf(false) }
    var showActionSheet by remember { mutableStateOf(false) }
    var isProcessingBg by remember { mutableStateOf(false) }
    var bgErrorMessage by remember { mutableStateOf<String?>(null) }

    val addToWhatsAppState by stickerViewModel.addToWhatsAppState.observeAsState(
        StickerDetailViewModel.AddToWhatsAppState.Idle
    )

    val isLoading = addToWhatsAppState is StickerDetailViewModel.AddToWhatsAppState.Preparing

    LaunchedEffect(uploadSuccess) {
        if (uploadSuccess) {
            showSuccessToast(context, "Upload Success")
            packName = ""
            publisher = ""
            publisherEmail = ""
            website = ""
            privacyPolicyUrl = ""
            licenseAgreementUrl = ""
            selectedCategories.clear()
            trayIconUri = null
            stickerList.clear()
            stickerViewModel.resetUploadState()
        }
    }

    LaunchedEffect(uploadError) {
        uploadError?.let { message ->
            showErrorToast(context, message)
            stickerViewModel.resetUploadState()
        }
    }
    LaunchedEffect(addToWhatsAppState) {
        when (val state = addToWhatsAppState) {
            is StickerDetailViewModel.AddToWhatsAppState.Ready -> {
                if (activity != null) {
                    addStickerPackToWhatsApp(activity, state.pack)
                } else {
                    showErrorToast(context, "Failed to open WhatsApp")
                }
            }
            is StickerDetailViewModel.AddToWhatsAppState.Failed -> {
                showErrorToast(context, state.message)
            }
            else -> Unit
        }
    }
    fun applyResult(uri: Uri) {
        if (isPickingTrayIcon) {
            trayIconUri = uri
        } else {
            stickerList.add(StickerItem(id = System.currentTimeMillis().toString(), uri = uri))
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            pendingPickedUri = uri
            showActionSheet = true
        }
    }

    fun launchPicker(forTrayIcon: Boolean) {
        isPickingTrayIcon = forTrayIcon
        imagePicker.launch(
            androidx.activity.result.PickVisualMediaRequest(
                ActivityResultContracts.PickVisualMedia.ImageOnly
            )
        )
    }

    val cropLauncher = rememberLauncherForActivityResult(CropImageContract()) { result ->
        if (result.isSuccessful) {
            result.uriContent?.let { applyResult(it) }
        }
        pendingPickedUri = null
    }

    @SuppressLint("UseKtx")
    fun launchCrop(uri: Uri, oval: Boolean) {
        cropLauncher.launch(
            CropImageContractOptions(
                uri = uri,
                cropImageOptions = CropImageOptions(
                    cropShape = if (oval) CropImageView.CropShape.OVAL else CropImageView.CropShape.RECTANGLE,
                    aspectRatioX = 1,
                    aspectRatioY = 1,
                    fixAspectRatio = true,
                    outputCompressFormat = Bitmap.CompressFormat.PNG,
                    guidelines = CropImageView.Guidelines.ON,
                    activityTitle = if (oval) "Crop Bulat" else "Crop Kotak",
                    toolbarColor = "#1B1425".toColorInt(),
                    activityBackgroundColor = "#1B1425".toColorInt(),
                    toolbarBackButtonColor = android.graphics.Color.WHITE,
                    toolbarTintColor = android.graphics.Color.WHITE,
                    toolbarTitleColor = android.graphics.Color.WHITE,
                    activityMenuIconColor = android.graphics.Color.WHITE
                )
            )
        )
    }

    fun handleAction(action: ImageAction) {
        val uri = pendingPickedUri ?: return
        when (action) {
            ImageAction.CROP_CIRCLE -> {
                showActionSheet = false
                launchCrop(uri, oval = true)
            }
            ImageAction.CROP_SQUARE -> {
                showActionSheet = false
                launchCrop(uri, oval = false)
            }
            ImageAction.REMOVE_BACKGROUND -> {
                isProcessingBg = true
                scope.launch {
                    val resultUri = removeBackground(context, uri)
                    isProcessingBg = false
                    showActionSheet = false
                    pendingPickedUri = null
                    if (resultUri != null) {
                        applyResult(resultUri)
                    } else {
                        bgErrorMessage = "Failed to remove the background; try a different image."
                    }
                }
            }
        }
    }

    Scaffold(
        containerColor = AppColors.BgDark,
        topBar = {
            StickerTopBar(
                navController = navController,
                pageName = "Create new pack"
            )
        },
        bottomBar = {
            val isFormValid = packName.isNotBlank() && trayIconUri != null && stickerList.size >= 3

            UploadBottomBar(
                isFormValid = isFormValid,
                isLoading = isLoading,
                onAddToWhatsApp = {
                    when {
                        packName.isBlank() -> showErrorToast(context, "The pack name cannot be empty.")
                        trayIconUri == null -> showErrorToast(context, "The publisher cannot be empty.")
                        stickerList.size < 3 -> showErrorToast(
                            context,
                            "A minimum of 3 stickers is required (now ${stickerList.size})"
                        )
                        else -> {
                            trayIconUri?.let { tray ->
                                stickerViewModel.addLocalPackToWhatsApp(
                                    context = context,
                                    packName = packName,
                                    publisher = publisher,
                                    trayIconUri = tray,
                                    stickers = stickerList
                                )
                            }
                        }
                    }
                },
                onExport = {
                    when {
                        packName.isBlank() -> showErrorToast(context, "The pack name cannot be empty.")
                        trayIconUri == null -> showErrorToast(context, "The try icon cannot be empty.")
                        stickerList.size < 3 -> showErrorToast(
                            context,
                            "A minimum of 3 stickers is required (now ${stickerList.size})"
                        )
                        else -> {
                            trayIconUri?.let { tray ->
                                val trayFile = uriToFile(context, tray, "tray.webp")
                                val stickerFiles = stickerList.map { sticker ->
                                    uriToFile(context, sticker.uri, "${sticker.id}.webp")
                                }
                                stickerViewModel.uploadStickers(
                                    trayFile = trayFile,
                                    stickerFiles = stickerFiles,
                                    size = stickerList.size,
                                    id = Prefs.getInt("ID_USER").toString(),
                                    key = Prefs.getString("TOKEN_USER"),
                                    name = packName,
                                    publisher = publisher,
                                    email = publisherEmail,
                                    website = website,
                                    privacy = privacyPolicyUrl,
                                    license = licenseAgreementUrl,
                                    categories = selectedCategories.joinToString(",")
                                )
                            }

                        }
                    }
                }
            )
        }

    ) { padding ->
        if (isUploadingSticker){
            Dialog(
                onDismissRequest = {  },
                properties = DialogProperties(
                    dismissOnBackPress = false,
                    dismissOnClickOutside = false
                )
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        modifier = Modifier.padding(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("Uploading Packs...")
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                PackInfoCard(
                    trayIconUri = trayIconUri,
                    packName = packName,
                    onPackNameChange = { packName = it },
                    publisher = publisher,
                    onPublisherChange = { publisher = it },
                    publisherEmail = publisherEmail,
                    onPublisherEmailChange = { publisherEmail = it },
                    website = website,
                    onWebsiteChange = { website = it },
                    privacyPolicyUrl = privacyPolicyUrl,
                    onPrivacyPolicyUrlChange = { privacyPolicyUrl = it },
                    licenseAgreementUrl = licenseAgreementUrl,
                    onLicenseAgreementUrlChange = { licenseAgreementUrl = it },
                    availableCategories = categories,
                    selectedCategories = selectedCategories,
                    onCategoryToggle = { category ->
                        if (category in selectedCategories) selectedCategories.remove(category)
                        else selectedCategories.add(category)
                    },
                    onPickTrayIcon = { launchPicker(forTrayIcon = true) },
                    onRemoveTrayIcon = { trayIconUri = null }
                )
            }

            item {
                SectionHeader(
                    title = "Your Pack",
                    subtitle = "${stickerList.size} Add new sticker"
                )
            }

            item {
                StickerGrid(
                    stickers = stickerList,
                    onAddClick = { launchPicker(forTrayIcon = false) },
                    onRemoveClick = { item -> stickerList.remove(item) }
                )
            }
        }
    }

    if (showActionSheet && pendingPickedUri != null) {
        ImageActionBottomSheet(
            previewUri = pendingPickedUri!!,
            isProcessing = isProcessingBg,
            onDismiss = {
                if (!isProcessingBg) {
                    showActionSheet = false
                    pendingPickedUri = null
                }
            },
            onActionSelected = { action -> handleAction(action) }
        )
    }

    bgErrorMessage?.let { message ->
        LaunchedEffect(message) {
            // TODO: ganti dengan SnackbarHost kalau Scaffold-nya sudah pakai SnackbarHostState
            kotlinx.coroutines.delay(2500.milliseconds)
            bgErrorMessage = null
        }
    }
}

@Composable
private fun SectionHeader(title: String, subtitle: String) {
    Column {
        Text(
            text = title,
            color = Color.White,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = subtitle,
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 12.sp
        )
    }
}

@Composable
private fun PackInfoCard(
    trayIconUri: Uri?,
    packName: String,
    onPackNameChange: (String) -> Unit,
    publisher: String,
    onPublisherChange: (String) -> Unit,
    publisherEmail: String,
    onPublisherEmailChange: (String) -> Unit,
    website: String,
    onWebsiteChange: (String) -> Unit,
    privacyPolicyUrl: String,
    onPrivacyPolicyUrlChange: (String) -> Unit,
    licenseAgreementUrl: String,
    onLicenseAgreementUrlChange: (String) -> Unit,
    availableCategories: List<Category>,
    selectedCategories: List<String>,
    onCategoryToggle: (String) -> Unit,
    onPickTrayIcon: () -> Unit,
    onRemoveTrayIcon: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(20.dp), clip = false),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.CardDark)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                TrayIconPicker(
                    uri = trayIconUri,
                    onClick = onPickTrayIcon,
                    onRemove = onRemoveTrayIcon
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RoundedTextField(
                        value = packName,
                        onValueChange = onPackNameChange,
                        placeholder = "Nama Pack"
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            RoundedTextField(
                                value = publisher,
                                onValueChange = onPublisherChange,
                                placeholder = "Publisher"
                            )
                        }
                        IconButton(onClick = { isExpanded = !isExpanded }) {
                            Icon(
                                imageVector = if (isExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                                contentDescription = "Detail publisher",
                                tint = Color.White.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    RoundedTextField(
                        value = publisherEmail,
                        onValueChange = onPublisherEmailChange,
                        placeholder = "Publisher E-mail"
                    )
                    RoundedTextField(
                        value = website,
                        onValueChange = onWebsiteChange,
                        placeholder = "Website"
                    )
                    RoundedTextField(
                        value = privacyPolicyUrl,
                        onValueChange = onPrivacyPolicyUrlChange,
                        placeholder = "Privacy Policy"
                    )
                    RoundedTextField(
                        value = licenseAgreementUrl,
                        onValueChange = onLicenseAgreementUrlChange,
                        placeholder = "License Agreement"
                    )

                    Text(
                        text = "Pilih Kategori",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 12.sp
                    )
                    CategoryChipRow(
                        categories = availableCategories,
                        selected = selectedCategories,
                        onToggle = onCategoryToggle
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryChipRow(
    categories: List<Category>,
    selected: List<String>,
    onToggle: (String) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories, key = { category -> category.id }) { category ->
            val isSelected = category.id.toString() in selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isSelected) AppColors.PinkAccent
                        else AppColors.CardDarkLight
                    )
                    .border(
                        1.dp,
                        if (isSelected) AppColors.PinkAccent else Color.White.copy(alpha = 0.15f),
                        RoundedCornerShape(10.dp)
                    )
                    .clickable { onToggle(category.id.toString()) }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = category.title,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun TrayIconPicker(
    uri: Uri?,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    Box(contentAlignment = Alignment.BottomEnd) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(CircleShape)
                .background(
                    brush = Brush.linearGradient(
                        listOf(AppColors.PinkAccent.copy(alpha = 0.35f), AppColors.CardDarkLight)
                    )
                )
                .border(1.5.dp, Color.White.copy(alpha = 0.15f), CircleShape)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            if (uri != null) {
                AsyncImage(
                    model = uri,
                    contentDescription = "Tray icon",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = Icons.Outlined.AddAPhoto,
                    contentDescription = "Pilih icon",
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        if (uri != null) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(AppColors.AccentPink)
                    .clickable(onClick = onRemove),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "Hapus icon",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun RoundedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = Color.White.copy(alpha = 0.4f), fontSize = 13.sp) },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
        textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = AppColors.PinkAccent,
            unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
            cursorColor = AppColors.PinkAccent
        )
    )
}

@Composable
private fun StickerGrid(
    stickers: List<StickerItem>,
    onAddClick: () -> Unit,
    onRemoveClick: (StickerItem) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 600.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        userScrollEnabled = false
    ) {
        item {
            AddStickerTile(onClick = onAddClick)
        }
        items(stickers, key = { it.id }) { sticker ->
            StickerTile(sticker = sticker, onRemove = { onRemoveClick(sticker) })
        }
    }
}

@Composable
private fun AddStickerTile(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp))
            .background(AppColors.CardDark)
            .border(
                BorderStroke(1.5.dp, AppColors.PinkAccent.copy(alpha = 0.5f)),
                RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = "Add sticker",
            tint = AppColors.PinkAccent,
            modifier = Modifier.size(26.dp)
        )
    }
}

@Composable
private fun StickerTile(sticker: StickerItem, onRemove: () -> Unit) {
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp))
            .background(AppColors.CardDark)
    ) {
        AsyncImage(
            model = sticker.uri,
            contentDescription = "Sticker",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
                .size(20.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.6f))
                .clickable(onClick = onRemove),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Delete,
                contentDescription = "Hapus",
                tint = Color.White,
                modifier = Modifier.size(12.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ImageActionBottomSheet(
    previewUri: Uri,
    isProcessing: Boolean,
    onDismiss: () -> Unit,
    onActionSelected: (ImageAction) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AppColors.BgDarkSecondary,
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(AppColors.CardDarkLight)
            ) {
                AsyncImage(
                    model = previewUri,
                    contentDescription = "Preview",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                if (isProcessing) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.55f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(28.dp),
                            color = AppColors.PinkAccent,
                            strokeWidth = 3.dp
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = if (isProcessing) "Removing background..." else "Let's edit this image first.",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (isProcessing) "This takes a few seconds" else "Select one of the options below",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.5f)
            )

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ActionOptionCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.Crop,
                    label = "Crop Circle",
                    enabled = !isProcessing,
                    onClick = { onActionSelected(ImageAction.CROP_CIRCLE) }
                )
                ActionOptionCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.CropFree,
                    label = "Crop Box",
                    enabled = !isProcessing,
                    onClick = { onActionSelected(ImageAction.CROP_SQUARE) }
                )
                ActionOptionCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.AutoFixHigh,
                    label = "Remove Background",
                    enabled = !isProcessing,
                    onClick = { onActionSelected(ImageAction.REMOVE_BACKGROUND) }
                )
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun ActionOptionCard(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    enabled: Boolean = true,
    badge: String? = null,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(AppColors.CardDarkLight.copy(alpha = if (enabled) 1f else 0.5f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 16.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (enabled) AppColors.PinkAccent else AppColors.PinkAccent.copy(alpha = 0.5f),
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = label,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
        badge?.let {
            AnimatedVisibility(visible = true, enter = fadeIn(tween(300)), exit = fadeOut()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(AppColors.AccentPink.copy(alpha = 0.2f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(text = it, color = AppColors.AccentPink, fontSize = 9.sp)
                }
            }
        }
    }
}

@Composable
private fun UploadBottomBar(
    isFormValid: Boolean,
    isLoading: Boolean,
    onAddToWhatsApp: () -> Unit,
    onExport: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.BgDark)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Button(
            onClick = onAddToWhatsApp,
            enabled = !isLoading, // <-- HANYA disable saat loading, bukan saat form invalid
            modifier = Modifier
                .weight(1f)
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isFormValid) AppColors.PinkAccent
                else AppColors.PinkAccent.copy(alpha = 0.5f),
                disabledContainerColor = AppColors.PinkAccent.copy(alpha = 0.6f)
            )
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.5.dp
                )
                Spacer(Modifier.width(10.dp))
                Text("Memproses...", fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = Color.White)
            } else {
                Icon(Icons.Filled.Whatsapp, contentDescription = "Add sticker", modifier = Modifier.size(24.dp), tint = Color.White)
                Spacer(Modifier.width(8.dp))
                Text("Add to WhatsApp", fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = Color.White)
            }
        }

        OutlinedButton(
            onClick = onExport,
            enabled = !isLoading,
            modifier = Modifier.width(56.dp).height(52.dp),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, AppColors.PinkAccent.copy(alpha = 0.5f)),
            contentPadding = PaddingValues(0.dp)
        ) {
            Icon(Icons.Filled.Upload, contentDescription = "Export", tint = AppColors.PinkAccent)
        }
    }
}


/**
 * Versi optimized: pakai confidence mask (bukan binary bitmap) + feathering,
 * biar tepi hasil crop lebih presisi & nggak jaggy.
 */
@SuppressLint("UseKtx")
private suspend fun removeBackground(context: Context, uri: Uri): Uri? = withContext(Dispatchers.IO) {
    try {
        val original = context.contentResolver.openInputStream(uri)?.use { input ->
            BitmapFactory.decodeStream(input)
        } ?: return@withContext null

        // ML Kit paling akurat kalau gambar minimal 512x512 (rekomendasi resmi)
        val minSide = minOf(original.width, original.height)
        val working = if (minSide < 512) {
            val scale = 512f / minSide
            original.scale((original.width * scale).toInt(), (original.height * scale).toInt())
        } else {
            original
        }

        val inputImage = InputImage.fromBitmap(working, 0)
        val options = SubjectSegmenterOptions.Builder()
            .enableForegroundConfidenceMask() // mask float, bukan bitmap biner
            .build()
        val segmenter = SubjectSegmentation.getClient(options)

        val result = segmenter.process(inputImage).await()
        val maskBuffer = result.foregroundConfidenceMask ?: return@withContext null
        val mask = FloatArray(working.width * working.height)
        maskBuffer.rewind()
        maskBuffer.get(mask)

        val refined = buildFeatheredAlphaBitmap(working, mask, working.width, working.height)

        val outputFile = File(context.cacheDir, "sticker_nobg_${System.currentTimeMillis()}.png")
        FileOutputStream(outputFile).use { out ->
            refined.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        Uri.fromFile(outputFile)
    } catch (e: Exception) {
        null
    }
}

/**
 * Gabungkan warna asli + mask confidence jadi bitmap ARGB dengan tepi halus.
 */
private fun buildFeatheredAlphaBitmap(
    source: Bitmap,
    mask: FloatArray,
    width: Int,
    height: Int
): Bitmap {
    // 1. Tarik nilai confidence ke arah 0 atau 1 di area yang jelas,
    //    tapi biarkan transisi halus di batasnya (smoothstep).
    val curved = FloatArray(mask.size)
    for (i in mask.indices) {
        curved[i] = smoothConfidence(mask[i])
    }

    // 2. Feathering: box blur ringan biar transisi antar pixel nggak patah-patah/noise.
    val feathered = boxBlur(curved, width, height, radius = 1)

    // 3. Terapkan alpha hasil feathering ke warna asli (RGB tetap dari foto asli,
    //    jadi tidak ada halo warna aneh di tepi).
    val pixels = IntArray(width * height)
    source.getPixels(pixels, 0, width, 0, 0, width, height)

    val output = IntArray(width * height)
    for (i in pixels.indices) {
        val alpha = (feathered[i].coerceIn(0f, 1f) * 255).toInt()
        val rgb = pixels[i] and 0x00FFFFFF
        output[i] = (alpha shl 24) or rgb
    }

    return Bitmap.createBitmap(output, width, height, Bitmap.Config.ARGB_8888)
}

private fun smoothConfidence(value: Float): Float {
    val low = 0.15f
    val high = 0.85f
    return when {
        value <= low -> 0f
        value >= high -> 1f
        else -> {
            val t = (value - low) / (high - low)
            t * t * (3f - 2f * t) // smoothstep
        }
    }
}

private fun boxBlur(input: FloatArray, width: Int, height: Int, radius: Int): FloatArray {
    val temp = FloatArray(input.size)
    val output = FloatArray(input.size)

    // horizontal pass
    for (y in 0 until height) {
        for (x in 0 until width) {
            var sum = 0f
            var count = 0
            for (dx in -radius..radius) {
                val nx = x + dx
                if (nx in 0 until width) {
                    sum += input[y * width + nx]
                    count++
                }
            }
            temp[y * width + x] = sum / count
        }
    }

    // vertical pass
    for (x in 0 until width) {
        for (y in 0 until height) {
            var sum = 0f
            var count = 0
            for (dy in -radius..radius) {
                val ny = y + dy
                if (ny in 0 until height) {
                    sum += temp[ny * width + x]
                    count++
                }
            }
            output[y * width + x] = sum / count
        }
    }

    return output
}
fun uriToFile(context: Context, uri: Uri, fileName: String): File {
    val file = File(context.cacheDir, fileName)
    context.contentResolver.openInputStream(uri)?.use { input ->
        file.outputStream().use { output ->
            input.copyTo(output)
        }
    }
    return file
}