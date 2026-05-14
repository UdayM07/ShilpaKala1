package com.shilpakala.app

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.DashPathEffect
import android.graphics.Rect
import android.graphics.RectF
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.text.format.DateFormat
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.Date
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

private val Cream = Color(0xFFFDF6EC)
private val Saffron = Color(0xFFE8640A)
private val DeepBrown = Color(0xFF3B1F0A)
private val Gold = Color(0xFFC9A86C)
private val BorderGold = Color(0xFFDDB97A)
private const val PREFS = "shilpakala_prefs"
private const val ARTISAN_NAME = "artisan_name"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ShilpaKalaApp() }
    }
}

@Composable
private fun ShilpaKalaApp() {
    MaterialTheme(
        colorScheme = androidx.compose.material3.lightColorScheme(
            primary = Saffron,
            secondary = Gold,
            background = Color.White,
            surface = Color.White,
            onPrimary = Color.White,
            onSurface = DeepBrown
        )
    ) {
        val navController = rememberNavController()
        NavHost(navController = navController, startDestination = "onboarding") {
            composable("onboarding") {
                OnboardingScreen(
                    allowAutoSkip = true,
                    onDone = {
                        navController.navigate("home") {
                            popUpTo("onboarding") { inclusive = true }
                        }
                    }
                )
            }
            composable("onboarding-edit") {
                OnboardingScreen(
                    allowAutoSkip = false,
                    onDone = {
                        navController.navigate("home") {
                            popUpTo("home") { inclusive = true }
                        }
                    }
                )
            }
            composable("home") {
                HomeScreen(
                    onCamera = { navController.navigate("camera") },
                    onGallery = { navController.navigate("gallery") },
                    onSettings = { navController.navigate("onboarding-edit") }
                )
            }
            composable("camera") {
                CameraScreen(
                    onBack = { navController.popBackStack() },
                    onCaptured = { uri -> navController.navigate("editor/${encode(uri)}") }
                )
            }
            composable(
                route = "editor/{imageUri}",
                arguments = listOf(navArgument("imageUri") { type = NavType.StringType })
            ) { entry ->
                BrandEditorScreen(
                    capturedImageUri = decodeUri(entry.arguments?.getString("imageUri").orEmpty()),
                    onRetake = { navController.navigate("camera") },
                    onDetails = { uri -> navController.navigate("details/${encode(uri)}") }
                )
            }
            composable(
                route = "details/{imageUri}",
                arguments = listOf(navArgument("imageUri") { type = NavType.StringType })
            ) { entry ->
                ProductDetailsScreen(
                    brandedImageUri = decodeUri(entry.arguments?.getString("imageUri").orEmpty()),
                    onBack = { navController.popBackStack() },
                    onPreview = { uri, name, wood, price ->
                        navController.navigate(
                            "preview/${encode(uri)}/${encodeText(name)}/${encodeText(wood)}/${encodeText(price)}"
                        )
                    }
                )
            }
            composable(
                route = "preview/{imageUri}/{productName}/{woodType}/{price}",
                arguments = listOf(
                    navArgument("imageUri") { type = NavType.StringType },
                    navArgument("productName") { type = NavType.StringType },
                    navArgument("woodType") { type = NavType.StringType },
                    navArgument("price") { type = NavType.StringType }
                )
            ) { entry ->
                PreviewScreen(
                    brandedImageUri = decodeUri(entry.arguments?.getString("imageUri").orEmpty()),
                    productName = decodeText(entry.arguments?.getString("productName").orEmpty()),
                    woodType = decodeText(entry.arguments?.getString("woodType").orEmpty()),
                    price = decodeText(entry.arguments?.getString("price").orEmpty()),
                    onEdit = { navController.popBackStack() },
                    onRetake = { navController.navigate("camera") },
                    onSaved = { navController.navigate("gallery") }
                )
            }
            composable("gallery") {
                GalleryScreen(
                    onBack = { navController.navigate("home") { popUpTo("home") { inclusive = true } } },
                    onNewPhoto = { navController.navigate("camera") }
                )
            }
        }
    }
}

@Composable
private fun OnboardingScreen(allowAutoSkip: Boolean, onDone: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    var name by remember { mutableStateOf(prefs.getString(ARTISAN_NAME, "").orEmpty()) }
    val savedName = remember { prefs.getString(ARTISAN_NAME, "").orEmpty() }

    LaunchedEffect(savedName) {
        if (allowAutoSkip && savedName.isNotBlank()) {
            delay(1500)
            onDone()
        }
    }

    Surface(Modifier.fillMaxSize(), color = Cream) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = androidx.compose.ui.res.painterResource(id = R.drawable.ic_shilpakala),
                contentDescription = null,
                modifier = Modifier.size(120.dp)
            )
            Text("Shilpa-Kala", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = DeepBrown)
            Text("Your Craft. Your Brand.", fontSize = 14.sp, color = Gold)
            Spacer(Modifier.height(16.dp))
            Text(
                "Professional Product Photos for Every Artisan",
                fontSize = 16.sp,
                color = DeepBrown,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(32.dp))
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(50) },
                label = { Text("Artisan Name") },
                placeholder = { Text("Your name (e.g. Raju Karigar)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(20.dp))
            ElevatedButton(
                onClick = {
                    prefs.edit().putString(ARTISAN_NAME, name.trim()).apply()
                    onDone()
                },
                enabled = name.trim().length >= 2,
                colors = ButtonDefaults.elevatedButtonColors(containerColor = Saffron, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text("Get Started")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreen(onCamera: () -> Unit, onGallery: () -> Unit, onSettings: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    val artisanName = prefs.getString(ARTISAN_NAME, "").orEmpty().ifBlank { "Artisan" }
    var recentPhotos by remember { mutableStateOf(emptyList<Uri>()) }

    LaunchedEffect(Unit) {
        recentPhotos = queryShilpaKalaPhotos(context, limit = 3)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Shilpa-Kala", color = Saffron, fontWeight = FontWeight.Bold) },
                actions = { IconButton(onClick = onSettings) { Icon(Icons.Default.Settings, contentDescription = "Settings") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Cream),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderGold, RoundedCornerShape(8.dp))
            ) {
                Text(
                    "Namaste, $artisanName! Ready to showcase your craft?",
                    modifier = Modifier.padding(16.dp),
                    fontWeight = FontWeight.Bold,
                    color = DeepBrown
                )
            }
            Spacer(Modifier.height(20.dp))
            ElevatedButton(
                onClick = onCamera,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.elevatedButtonColors(containerColor = Saffron, contentColor = Color.White)
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("New Product Photo")
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = onGallery,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = Saffron)
                Spacer(Modifier.width(8.dp))
                Text("My Gallery", color = Saffron)
            }
            Spacer(Modifier.height(20.dp))
            if (recentPhotos.isNotEmpty()) {
                Text("Recent Photos", fontWeight = FontWeight.Bold, color = DeepBrown)
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(recentPhotos) { uri ->
                        UriImage(
                            uri = uri,
                            modifier = Modifier
                                .size(90.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onGallery)
                        )
                    }
                }
            } else {
                Text("Your branded photos will appear here", color = DeepBrown.copy(alpha = 0.7f))
            }
            Spacer(Modifier.weight(1f))
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E6)), shape = RoundedCornerShape(8.dp)) {
                Text(
                    "Tip: Place your product on a plain surface for best results",
                    modifier = Modifier.padding(14.dp),
                    color = DeepBrown
                )
            }
        }
    }
}

@Composable
private fun CameraScreen(onBack: () -> Unit, onCaptured: (Uri) -> Unit) {
    val context = LocalContext.current
    val cameraExecutor = remember { Executors.newSingleThreadExecutor() }
    var hasPermission by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var flashEnabled by remember { mutableStateOf(false) }
    var showDiscard by remember { mutableStateOf(false) }
    var whiteFlash by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    DisposableEffect(Unit) {
        onDispose { cameraExecutor.shutdown() }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        if (hasPermission) {
            AndroidCameraPreview(
                flashEnabled = flashEnabled,
                executor = cameraExecutor,
                onImageCaptureReady = { imageCapture = it },
                modifier = Modifier.fillMaxSize()
            )
            AlignmentOverlay()
        } else {
            Text(
                "Camera permission is needed to capture your craft.",
                color = Color.White,
                modifier = Modifier.align(Alignment.Center).padding(24.dp),
                textAlign = TextAlign.Center
            )
        }

        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = { showDiscard = true }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            IconButton(onClick = { flashEnabled = !flashEnabled }) {
                Icon(if (flashEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff, contentDescription = "Flash", tint = Color.White)
            }
        }
        IconButton(
            onClick = {
                takePhoto(context, imageCapture, cameraExecutor) { uri ->
                    whiteFlash = true
                    onCaptured(uri)
                }
            },
            enabled = imageCapture != null && hasPermission,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
                .size(72.dp)
                .background(Saffron, CircleShape)
        ) {
            Icon(Icons.Default.CameraAlt, contentDescription = "Capture", tint = Color.White, modifier = Modifier.size(34.dp))
        }
        if (whiteFlash) Box(Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.55f)))
    }

    if (showDiscard) {
        AlertDialog(
            onDismissRequest = { showDiscard = false },
            title = { Text("Discard photo?") },
            text = { Text("Your progress will be lost.") },
            confirmButton = { TextButton(onClick = onBack) { Text("Discard") } },
            dismissButton = { TextButton(onClick = { showDiscard = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun AndroidCameraPreview(
    flashEnabled: Boolean,
    executor: ExecutorService,
    onImageCaptureReady: (ImageCapture) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            val previewView = PreviewView(ctx).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener({
                val provider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                val capture = ImageCapture.Builder()
                    .setFlashMode(if (flashEnabled) ImageCapture.FLASH_MODE_ON else ImageCapture.FLASH_MODE_OFF)
                    .build()
                provider.unbindAll()
                provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, capture)
                onImageCaptureReady(capture)
            }, ContextCompat.getMainExecutor(ctx))
            previewView
        },
        update = {
            ProcessCameraProvider.getInstance(context).addListener({
                val provider = ProcessCameraProvider.getInstance(context).get()
                val preview = Preview.Builder().build().also { preview -> preview.setSurfaceProvider(it.surfaceProvider) }
                val capture = ImageCapture.Builder()
                    .setFlashMode(if (flashEnabled) ImageCapture.FLASH_MODE_ON else ImageCapture.FLASH_MODE_OFF)
                    .build()
                provider.unbindAll()
                provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, capture)
                onImageCaptureReady(capture)
            }, ContextCompat.getMainExecutor(context))
        }
    )
}

@Composable
private fun AlignmentOverlay() {
    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            val guide = size.width * 0.7f
            val left = (size.width - guide) / 2f
            val top = (size.height - guide) / 2f - 40.dp.toPx()
            drawRect(Color.Black.copy(alpha = 0.35f), size = size)
            drawRect(
                color = Color.Transparent,
                topLeft = Offset(left, top),
                size = Size(guide, guide),
                blendMode = androidx.compose.ui.graphics.BlendMode.Clear
            )
            drawRect(
                color = Saffron,
                topLeft = Offset(left, top),
                size = Size(guide, guide),
                style = Stroke(width = 2.5.dp.toPx(), pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(12.dp.toPx(), 6.dp.toPx())), cap = StrokeCap.Round)
            )
        }
        Text(
            "Align your product inside the box",
            color = Color.White,
            fontSize = 12.sp,
            modifier = Modifier.align(Alignment.Center).padding(top = 260.dp)
        )
    }
}

@Composable
private fun BrandEditorScreen(capturedImageUri: Uri, onRetake: () -> Unit, onDetails: (Uri) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }
    val artisanName = prefs.getString(ARTISAN_NAME, "Artisan").orEmpty()
    var selectedBg by remember { mutableStateOf(BackgroundStyle.Cream) }
    var stampPosition by remember { mutableStateOf(StampPosition.BottomRight) }
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var working by remember { mutableStateOf(false) }

    LaunchedEffect(capturedImageUri, selectedBg, stampPosition) {
        working = true
        bitmap = withContext(Dispatchers.IO) {
            val original = loadBitmap(context, capturedImageUri)
            original?.let { composeBrandedBitmap(it, selectedBg, stampPosition, artisanName) }
        }
        working = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(8.dp))
                .background(Cream),
            contentAlignment = Alignment.Center
        ) {
            bitmap?.let { Image(it.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
            if (working) CircularProgressIndicator(color = Saffron)
        }
        Spacer(Modifier.height(18.dp))
        Text("Background Style", fontWeight = FontWeight.Bold, color = DeepBrown)
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(BackgroundStyle.entries) { style ->
                SelectChip(style.label, selectedBg == style) { selectedBg = style }
            }
        }
        Spacer(Modifier.height(18.dp))
        Text("Brand Stamp Position", fontWeight = FontWeight.Bold, color = DeepBrown)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            StampPosition.entries.forEach { position ->
                SelectChip(position.label, stampPosition == position, Modifier.weight(1f)) { stampPosition = position }
            }
        }
        Spacer(Modifier.height(24.dp))
        OutlinedButton(onClick = onRetake, modifier = Modifier.fillMaxWidth()) { Text("Retake Photo") }
        Spacer(Modifier.height(10.dp))
        ElevatedButton(
            onClick = {
                val current = bitmap ?: return@ElevatedButton
                scope.launch {
                    val uri = withContext(Dispatchers.IO) { saveBitmapToCache(context, current, "branded") }
                    onDetails(uri)
                }
            },
            enabled = bitmap != null && !working,
            colors = ButtonDefaults.elevatedButtonColors(containerColor = Saffron, contentColor = Color.White),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add Product Details")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductDetailsScreen(brandedImageUri: Uri, onBack: () -> Unit, onPreview: (Uri, String, String, String) -> Unit) {
    var productName by remember { mutableStateOf("") }
    var woodType by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    val woodOptions = listOf(
        "Soft Wood",
        "Teak",
        "Rosewood",
        "Sandalwood",
        "Mango Wood",
        "Neem Wood",
        "Jackfruit Wood",
        "Sheesham",
        "Bamboo",
        "Cedar",
        "Pine",
        "Other"
    )
    val numericPrice = price.toDoubleOrNull() ?: 0.0
    val isValid = productName.isNotBlank() && woodType.isNotBlank() && numericPrice > 0.0

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Product Details") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            UriImage(
                uri = brandedImageUri,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Cream)
            )
            Spacer(Modifier.height(20.dp))
            OutlinedTextField(
                value = productName,
                onValueChange = { productName = it.take(50) },
                label = { Text("Product Name") },
                placeholder = { Text("e.g., Dancing Gombe Doll") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                OutlinedTextField(
                    value = woodType,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Wood Type") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    woodOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                woodType = option
                                expanded = false
                            }
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = price,
                onValueChange = { price = it.filter { c -> c.isDigit() || c == '.' }.take(10) },
                label = { Text("Price (INR Rs.)") },
                placeholder = { Text("0.00") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                isError = price.isNotBlank() && numericPrice <= 0.0,
                supportingText = {
                    if (price.isNotBlank() && numericPrice <= 0.0) Text("Enter a positive price")
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(24.dp))
            ElevatedButton(
                onClick = { onPreview(brandedImageUri, productName.trim(), woodType, price) },
                enabled = isValid,
                colors = ButtonDefaults.elevatedButtonColors(containerColor = Saffron, contentColor = Color.White),
                modifier = Modifier.fillMaxWidth().height(54.dp)
            ) {
                Text("Preview Photo")
            }
        }
    }
}

@Composable
private fun PreviewScreen(
    brandedImageUri: Uri,
    productName: String,
    woodType: String,
    price: String,
    onEdit: () -> Unit,
    onRetake: () -> Unit,
    onSaved: (Uri) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var finalBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var saving by remember { mutableStateOf(false) }
    var showRetake by remember { mutableStateOf(false) }
    var scale by remember { mutableFloatStateOf(1f) }

    LaunchedEffect(brandedImageUri, productName, woodType, price) {
        finalBitmap = withContext(Dispatchers.IO) {
            loadBitmap(context, brandedImageUri)?.let { composeFinalBitmap(it, productName, woodType, price) }
        }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Box(Modifier.padding(padding).fillMaxSize().background(Color(0xFF1D1A17))) {
            finalBitmap?.let { bitmap ->
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Final product photo",
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .graphicsLayer(scaleX = scale, scaleY = scale)
                        .pointerInput(Unit) {
                            detectTransformGestures { _, _, zoom, _ ->
                                scale = (scale * zoom).coerceIn(1f, 4f)
                            }
                        }
                        .then(Modifier),
                    contentScale = if (scale > 1f) ContentScale.Crop else ContentScale.Fit
                )
            } ?: CircularProgressIndicator(color = Saffron, modifier = Modifier.align(Alignment.Center))

            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = { showRetake = true }, modifier = Modifier.weight(1f)) { Text("Retake") }
                OutlinedButton(onClick = onEdit, modifier = Modifier.weight(1.2f)) { Text("Edit Details") }
                ElevatedButton(
                    onClick = {
                        val bitmap = finalBitmap ?: return@ElevatedButton
                        scope.launch {
                            saving = true
                            val uri = withContext(Dispatchers.IO) { saveBitmapToGallery(context, bitmap) }
                            saving = false
                            if (uri != null) {
                                snackbarHostState.showSnackbar("Photo saved to Shilpa-Kala gallery!")
                                delay(900)
                                onSaved(uri)
                            } else {
                                snackbarHostState.showSnackbar("Could not save photo. Please try again.")
                            }
                        }
                    },
                    enabled = finalBitmap != null && !saving,
                    colors = ButtonDefaults.elevatedButtonColors(containerColor = Saffron, contentColor = Color.White),
                    modifier = Modifier.weight(1.1f)
                ) {
                    if (saving) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp) else Icon(Icons.Default.Save, null)
                    Spacer(Modifier.width(4.dp))
                    Text("Save")
                }
            }
        }
    }

    if (showRetake) {
        AlertDialog(
            onDismissRequest = { showRetake = false },
            title = { Text("Retake photo?") },
            text = { Text("This will discard all your work. Are you sure?") },
            confirmButton = { TextButton(onClick = onRetake) { Text("Retake") } },
            dismissButton = { TextButton(onClick = { showRetake = false }) { Text("Cancel") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GalleryScreen(onBack: () -> Unit, onNewPhoto: () -> Unit) {
    val context = LocalContext.current
    var photos by remember { mutableStateOf(emptyList<Uri>()) }
    var selected by remember { mutableStateOf<Uri?>(null) }
    var deleteTarget by remember { mutableStateOf<Uri?>(null) }
    val needsReadPermission = Build.VERSION.SDK_INT >= 33
    var hasReadPermission by remember {
        mutableStateOf(
            !needsReadPermission || ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasReadPermission = granted
    }

    LaunchedEffect(hasReadPermission) {
        if (!hasReadPermission && needsReadPermission) {
            permissionLauncher.launch(Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            photos = queryShilpaKalaPhotos(context)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Gallery") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        }
    ) { padding ->
        if (photos.isEmpty()) {
            Column(
                modifier = Modifier.padding(padding).fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(72.dp), tint = Gold)
                Text("No photos yet", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = DeepBrown)
                Spacer(Modifier.height(12.dp))
                ElevatedButton(onClick = onNewPhoto, colors = ButtonDefaults.elevatedButtonColors(containerColor = Saffron, contentColor = Color.White)) {
                    Text("New Product Photo")
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentPadding = PaddingValues(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(photos) { uri ->
                    Box {
                        Card(
                            shape = RoundedCornerShape(8.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clickable { selected = uri }
                        ) {
                            UriImage(uri, Modifier.fillMaxSize())
                        }
                        IconButton(
                            onClick = { sharePhoto(context, uri) },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(6.dp)
                                .background(Color.White.copy(alpha = 0.9f), CircleShape)
                                .size(38.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share", tint = Saffron)
                        }
                    }
                }
            }
        }
    }

    selected?.let { uri ->
        AlertDialog(
            onDismissRequest = { selected = null },
            title = { Text("Product Photo") },
            text = { UriImage(uri, Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(8.dp))) },
            confirmButton = { TextButton(onClick = { sharePhoto(context, uri) }) { Text("Share") } },
            dismissButton = {
                Row {
                    TextButton(onClick = { deleteTarget = uri; selected = null }) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                        Text("Delete")
                    }
                    TextButton(onClick = { selected = null }) { Text("Close") }
                }
            }
        )
    }

    deleteTarget?.let { uri ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete photo?") },
            text = { Text("This photo will be removed from your gallery.") },
            confirmButton = {
                TextButton(onClick = {
                    context.contentResolver.delete(uri, null, null)
                    photos = photos.filterNot { it == uri }
                    deleteTarget = null
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun SelectChip(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        color = if (selected) Color(0xFFFFF3E8) else Color.White,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
            .border(1.dp, if (selected) Saffron else BorderGold, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            color = if (selected) Saffron else DeepBrown,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun UriImage(uri: Uri, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var bitmap by remember(uri) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(uri) {
        bitmap = withContext(Dispatchers.IO) { loadBitmap(context, uri) }
    }
    Box(modifier.background(Cream), contentAlignment = Alignment.Center) {
        bitmap?.let {
            Image(it.asImageBitmap(), contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } ?: CircularProgressIndicator(color = Saffron, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
    }
}

private enum class BackgroundStyle(val label: String, val color: Int) {
    White("White", AndroidColor.WHITE),
    Cream("Cream", 0xFFFDF6EC.toInt()),
    Linen("Linen", 0xFFF3E7D3.toInt()),
    Wood("Wood Texture", 0xFFD7A86E.toInt()),
    Walnut("Walnut", 0xFF7A4B2A.toInt()),
    Sage("Sage", 0xFFDDE7D2.toInt()),
    Indigo("Indigo", 0xFF26384E.toInt()),
    Blush("Blush", 0xFFF6D8D1.toInt()),
    Charcoal("Charcoal", 0xFF303030.toInt())
}

private enum class StampPosition(val label: String) {
    TopLeft("TL"),
    TopRight("TR"),
    BottomLeft("BL"),
    BottomRight("BR")
}

private fun takePhoto(context: Context, imageCapture: ImageCapture?, executor: ExecutorService, onCaptured: (Uri) -> Unit) {
    val capture = imageCapture ?: return
    val file = File(context.cacheDir, "shilpakala_temp_${System.currentTimeMillis()}.jpg")
    val options = ImageCapture.OutputFileOptions.Builder(file).build()
    capture.takePicture(options, executor, object : ImageCapture.OnImageSavedCallback {
        override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
            ContextCompat.getMainExecutor(context).execute { onCaptured(Uri.fromFile(file)) }
        }

        override fun onError(exception: ImageCaptureException) {
            ContextCompat.getMainExecutor(context).execute {
                Toast.makeText(context, "Capture failed: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
        }
    })
}

private fun loadBitmap(context: Context, uri: Uri): Bitmap? {
    return runCatching {
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
    }.getOrNull()
}

private fun composeBrandedBitmap(original: Bitmap, bg: BackgroundStyle, stampPosition: StampPosition, artisanName: String): Bitmap {
    val size = maxOf(original.width, original.height)
    val output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(output)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    drawStudioBackground(canvas, paint, size, bg)

    val margin = (size * 0.07f).toInt()
    val imageRect = centerCropRect(original.width, original.height, Rect(margin, margin, size - margin, size - margin))
    canvas.drawBitmap(original, null, imageRect, paint)

    drawBrandStamp(canvas, size, stampPosition, artisanName)
    return output
}

private fun composeFinalBitmap(branded: Bitmap, productName: String, woodType: String, price: String): Bitmap {
    val output = branded.copy(Bitmap.Config.ARGB_8888, true)
    val canvas = AndroidCanvas(output)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    val width = output.width
    val height = output.height
    val pad = width * 0.035f
    val rect = RectF(pad, height - height * 0.23f - pad, width - pad, height - pad)
    val innerPad = width * 0.04f
    val accentWidth = width * 0.012f

    paint.color = 0xF7FFFFFF.toInt()
    canvas.drawRoundRect(rect, 24f, 24f, paint)
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 3f
    paint.color = 0xFFE8D6B8.toInt()
    canvas.drawRoundRect(rect, 24f, 24f, paint)
    paint.style = Paint.Style.FILL
    paint.color = 0xFFE8640A.toInt()
    canvas.drawRoundRect(RectF(rect.left, rect.top, rect.left + accentWidth, rect.bottom), 24f, 24f, paint)

    val textLeft = rect.left + innerPad
    val textRight = rect.right - innerPad
    val maxTextWidth = textRight - textLeft
    paint.color = 0xFF3B1F0A.toInt()
    paint.textSize = width * 0.046f
    paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
    val titleBaseline = rect.top + innerPad + paint.textSize
    canvas.drawText(fitText(productName.ifBlank { "Product" }, paint, maxTextWidth), textLeft, titleBaseline, paint)

    paint.textSize = width * 0.031f
    paint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.ITALIC)
    paint.color = 0xFF6D4C2F.toInt()
    val woodBaseline = titleBaseline + width * 0.052f
    canvas.drawText(fitText(woodType.ifBlank { "Wood craft" }, paint, maxTextWidth), textLeft, woodBaseline, paint)

    paint.color = 0xFFE8640A.toInt()
    paint.textSize = width * 0.056f
    paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
    canvas.drawText(fitText("Rs. $price", paint, maxTextWidth), textLeft, rect.bottom - innerPad, paint)
    return output
}

private fun drawStudioBackground(canvas: AndroidCanvas, paint: Paint, size: Int, bg: BackgroundStyle) {
    canvas.drawColor(bg.color)
    when (bg) {
        BackgroundStyle.Wood, BackgroundStyle.Walnut -> {
            val light = if (bg == BackgroundStyle.Walnut) 0x24FFFFFF else 0x33FFFFFF
            val dark = if (bg == BackgroundStyle.Walnut) 0x26000000 else 0x14000000
            paint.strokeWidth = size * 0.0045f
            for (y in -size until size * 2 step (size / 16).coerceAtLeast(28)) {
                paint.color = light
                canvas.drawLine(0f, y.toFloat(), size.toFloat(), (y + size * 0.07f), paint)
                paint.color = dark
                canvas.drawLine(0f, y + size * 0.025f, size.toFloat(), y + size * 0.095f, paint)
            }
        }
        BackgroundStyle.Linen -> {
            paint.strokeWidth = 1.5f
            paint.color = 0x20A7835A
            for (line in 0 until size step (size / 28).coerceAtLeast(18)) {
                canvas.drawLine(line.toFloat(), 0f, line.toFloat(), size.toFloat(), paint)
                canvas.drawLine(0f, line.toFloat(), size.toFloat(), line.toFloat(), paint)
            }
        }
        BackgroundStyle.Sage, BackgroundStyle.Blush, BackgroundStyle.Indigo, BackgroundStyle.Charcoal -> {
            paint.color = if (bg == BackgroundStyle.Indigo || bg == BackgroundStyle.Charcoal) 0x18FFFFFF else 0x18000000
            for (i in 0..8) {
                val inset = size * (0.05f + i * 0.045f)
                canvas.drawCircle(size - inset, inset * 1.15f, size * (0.18f - i * 0.008f), paint)
            }
        }
        BackgroundStyle.White, BackgroundStyle.Cream -> Unit
    }
}

private fun fitText(text: String, paint: Paint, maxWidth: Float): String {
    val clean = text.trim()
    if (paint.measureText(clean) <= maxWidth) return clean
    val ellipsis = "..."
    var end = clean.length
    while (end > 1 && paint.measureText(clean.take(end).trimEnd() + ellipsis) > maxWidth) {
        end--
    }
    return clean.take(end).trimEnd() + ellipsis
}

private fun drawBrandStamp(canvas: AndroidCanvas, size: Int, position: StampPosition, artisanName: String) {
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    val pad = size * 0.035f
    val stampWidth = size * 0.42f
    val stampHeight = size * 0.13f
    val left = when (position) {
        StampPosition.TopLeft, StampPosition.BottomLeft -> pad
        StampPosition.TopRight, StampPosition.BottomRight -> size - stampWidth - pad
    }
    val top = when (position) {
        StampPosition.TopLeft, StampPosition.TopRight -> pad
        StampPosition.BottomLeft, StampPosition.BottomRight -> size - stampHeight - pad
    }
    val rect = RectF(left, top, left + stampWidth, top + stampHeight)
    paint.color = 0xEFFFFFFF.toInt()
    canvas.drawRoundRect(rect, 22f, 22f, paint)
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 3f
    paint.pathEffect = DashPathEffect(floatArrayOf(10f, 8f), 0f)
    paint.color = 0xFFE8640A.toInt()
    canvas.drawRoundRect(rect, 22f, 22f, paint)
    paint.pathEffect = null
    paint.style = Paint.Style.FILL
    paint.color = 0xFF3B1F0A.toInt()
    paint.typeface = android.graphics.Typeface.DEFAULT_BOLD
    paint.textSize = size * 0.032f
    canvas.drawText("Handmade in Karnataka", rect.left + pad * 0.7f, rect.top + stampHeight * 0.42f, paint)
    paint.typeface = android.graphics.Typeface.DEFAULT
    paint.textSize = size * 0.026f
    canvas.drawText(artisanName.take(26), rect.left + pad * 0.7f, rect.top + stampHeight * 0.75f, paint)
}

private fun centerCropRect(srcW: Int, srcH: Int, dst: Rect): Rect {
    val srcRatio = srcW.toFloat() / srcH
    val dstRatio = dst.width().toFloat() / dst.height()
    return if (srcRatio > dstRatio) {
        val scaledHeight = dst.height()
        val scaledWidth = (scaledHeight * srcRatio).toInt()
        val left = dst.left - (scaledWidth - dst.width()) / 2
        Rect(left, dst.top, left + scaledWidth, dst.bottom)
    } else {
        val scaledWidth = dst.width()
        val scaledHeight = (scaledWidth / srcRatio).toInt()
        val top = dst.top - (scaledHeight - dst.height()) / 2
        Rect(dst.left, top, dst.right, top + scaledHeight)
    }
}

private fun saveBitmapToCache(context: Context, bitmap: Bitmap, prefix: String): Uri {
    val file = File(context.cacheDir, "${prefix}_${System.currentTimeMillis()}.jpg")
    FileOutputStream(file).use { out -> bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out) }
    return Uri.fromFile(file)
}

private fun saveBitmapToGallery(context: Context, bitmap: Bitmap): Uri? {
    val name = "shilpakala_${DateFormat.format("yyyyMMdd_HHmmss", Date())}.jpg"
    return runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, name)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Shilpa-Kala")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return null
            context.contentResolver.openOutputStream(uri)?.use { bitmap.compress(Bitmap.CompressFormat.JPEG, 92, it) }
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            context.contentResolver.update(uri, values, null, null)
            uri
        } else {
            val dir = File(android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_PICTURES), "Shilpa-Kala")
            dir.mkdirs()
            val file = File(dir, name)
            FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.JPEG, 92, it) }
            Uri.fromFile(file)
        }
    }.getOrNull()
}

private fun queryShilpaKalaPhotos(context: Context, limit: Int = Int.MAX_VALUE): List<Uri> {
    val collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
    val projection = arrayOf(MediaStore.Images.Media._ID)
    val selection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) "${MediaStore.Images.Media.RELATIVE_PATH} LIKE ?" else null
    val args = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) arrayOf("%Shilpa-Kala%") else null
    val order = "${MediaStore.Images.Media.DATE_MODIFIED} DESC"
    val photos = mutableListOf<Uri>()
    runCatching {
        context.contentResolver.query(collection, projection, selection, args, order)?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            while (cursor.moveToNext() && photos.size < limit) {
                val id = cursor.getLong(idColumn)
                photos += Uri.withAppendedPath(collection, id.toString())
            }
        }
    }
    return photos
}

private fun sharePhoto(context: Context, uri: Uri) {
    val shareUri = if (uri.scheme == "file") {
        FileProvider.getUriForFile(context, "com.shilpakala.app.fileprovider", File(uri.path.orEmpty()))
    } else {
        uri
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/jpeg"
        putExtra(Intent.EXTRA_STREAM, shareUri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Share via"))
}

private fun encode(uri: Uri): String = encodeText(uri.toString())
private fun decodeUri(value: String): Uri = Uri.parse(decodeText(value))
private fun encodeText(value: String): String = URLEncoder.encode(value, StandardCharsets.UTF_8.toString())
private fun decodeText(value: String): String = URLDecoder.decode(value, StandardCharsets.UTF_8.toString())
