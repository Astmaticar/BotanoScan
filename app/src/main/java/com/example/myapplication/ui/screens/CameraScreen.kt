package com.example.myapplication.ui.screens

import android.Manifest
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import com.example.myapplication.data.api.PlantIdApi
import com.example.myapplication.data.api.PlantIdHealthRequest
import com.example.myapplication.ui.components.BotanocanBottomBar
import com.example.myapplication.ui.theme.*
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import android.util.Base64

@Composable
fun CameraScreen(navController: NavController, mode: String, plantName: String) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    
    var hasCameraPermission by remember { mutableStateOf(false) }
    var isIdentifying by remember { mutableStateOf(false) }
    var lastScanFailed by remember { mutableStateOf(false) }
    var resultLabel by remember { mutableStateOf("") }
    var resultImageUrl by remember { mutableStateOf("") }
    var confidenceScore by remember { mutableIntStateOf(0) }
    var treatmentAdvice by remember { mutableStateOf("") }
    var plantDescription by remember { mutableStateOf("") }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    
    var waterInfo by remember { mutableStateOf("") }
    var lightInfo by remember { mutableStateOf("") }
    var fertilizeInfo by remember { mutableStateOf("") }
    var pruneInfo by remember { mutableStateOf("") }
    
    val imageCapture = remember { ImageCapture.Builder().build() }
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted -> hasCameraPermission = granted }
    )

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            isIdentifying = true
            lastScanFailed = false
            val bitmap = if (android.os.Build.VERSION.SDK_INT < 28) {
                @Suppress("DEPRECATION")
                android.provider.MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
            } else {
                val source = android.graphics.ImageDecoder.createSource(context.contentResolver, uri)
                android.graphics.ImageDecoder.decodeBitmap(source)
            }
            
            processImageWithApi(context, bitmap, mode) { name, score, imageUrl, treatment, desc, water, light, fert, prune ->
                if (name.isEmpty()) {
                    lastScanFailed = true
                } else {
                    resultLabel = name
                    confidenceScore = score
                    resultImageUrl = imageUrl
                    treatmentAdvice = treatment
                    plantDescription = desc
                    waterInfo = water
                    lightInfo = light
                    fertilizeInfo = fert
                    pruneInfo = prune
                    capturedBitmap = bitmap
                }
                isIdentifying = false
            }
        } else if (plantName == "gallery") {
            navController.popBackStack()
        }
    }

    fun triggerAutoScan() {
        if (resultLabel.isEmpty() && !isIdentifying && !lastScanFailed) {
            isIdentifying = true
            identifyFromCamera(context, imageCapture, mode) { name, score, imgUrl, treatment, desc, water, light, fert, prune, bitmap ->
                if (name == "LOADING_FREEZE") {
                    // Just visual freeze, wait for actual result
                } else if (name.isEmpty()) {
                    lastScanFailed = true
                    isIdentifying = false
                } else {
                    resultLabel = name
                    confidenceScore = score
                    resultImageUrl = imgUrl
                    treatmentAdvice = treatment
                    plantDescription = desc
                    waterInfo = water
                    lightInfo = light
                    fertilizeInfo = fert
                    pruneInfo = prune
                    isIdentifying = false
                }
            }
        }
    }

    LaunchedEffect(hasCameraPermission, resultLabel, lastScanFailed) {
        if (hasCameraPermission) {
            if (plantName == "gallery" && resultLabel.isEmpty()) {
                galleryLauncher.launch("image/*")
            } else if (GlobalSettings.autoScanEnabled && resultLabel.isEmpty() && !lastScanFailed) {
                kotlinx.coroutines.delay(2000)
                triggerAutoScan()
            }
        } else {
            launcher.launch(Manifest.permission.CAMERA)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (capturedBitmap != null && !GlobalSettings.autoScanEnabled) {
            Image(
                bitmap = capturedBitmap!!.asImageBitmap(),
                contentDescription = "Captured Image",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else if (hasCameraPermission) {
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }
                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
                        
                        try {
                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(
                                lifecycleOwner, 
                                CameraSelector.DEFAULT_BACK_CAMERA, 
                                preview,
                                imageCapture
                            )
                        } catch (e: Exception) { }
                    }, androidx.core.content.ContextCompat.getMainExecutor(ctx))
                    previewView
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text("Camera permission required", color = White, modifier = Modifier.align(Alignment.Center))
        }

        Box(
            modifier = Modifier
                .size(250.dp)
                .border(2.dp, White, CircleShape)
                .align(Alignment.Center)
        )
        
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 120.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isIdentifying) {
                CircularProgressIndicator(color = White)
                Spacer(modifier = Modifier.height(8.dp))
                Text(if (mode == "identify") "Identifying..." else "Diagnosing...", color = White)
            } else {
                Button(
                    onClick = {
                        if (resultLabel.isEmpty()) {
                            isIdentifying = true
                            identifyFromCamera(context, imageCapture, mode) { name, score, imgUrl, treatment, desc, water, light, fert, prune, bitmap ->
                                if (name == "LOADING_FREEZE") {
                                    if (!GlobalSettings.autoScanEnabled) {
                                        capturedBitmap = bitmap
                                    }
                                } else {
                                    resultLabel = name
                                    confidenceScore = score
                                    resultImageUrl = imgUrl
                                    treatmentAdvice = treatment
                                    plantDescription = desc
                                    waterInfo = water
                                    lightInfo = light
                                    fertilizeInfo = fert
                                    pruneInfo = prune
                                    if (!GlobalSettings.autoScanEnabled) {
                                        capturedBitmap = bitmap
                                    }
                                    isIdentifying = false
                                }
                            }
                        } else {
                            val encodedUrl = android.net.Uri.encode(resultImageUrl)
                            val encodedTreatment = android.net.Uri.encode(treatmentAdvice)
                            val encodedDesc = android.net.Uri.encode(plantDescription)
                            val encodedWater = android.net.Uri.encode(waterInfo)
                            val encodedLight = android.net.Uri.encode(lightInfo)
                            val encodedFert = android.net.Uri.encode(fertilizeInfo)
                            val encodedPrune = android.net.Uri.encode(pruneInfo)
                            
                            val targetName = if (mode == "diagnose" && plantName.isNotEmpty() && plantName != " ") {
                                android.net.Uri.encode(plantName)
                            } else {
                                android.net.Uri.encode(resultLabel)
                            }
                            val diagnosisParam = if (mode == "diagnose") "&diagnosis=" + android.net.Uri.encode(resultLabel) else ""
                            
                            navController.navigate("diagnosis/$mode/$targetName?imageUrl=$encodedUrl&treatment=$encodedTreatment&description=$encodedDesc&water=$encodedWater&light=$encodedLight&fertilize=$encodedFert&prune=$encodedPrune$diagnosisParam")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (resultLabel.isEmpty()) {
                            Icon(
                                imageVector = if (mode == "identify") Icons.Default.Search else Icons.Default.MedicalServices, 
                                contentDescription = null, 
                                tint = DarkGreen
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (mode == "identify") "Identify Plant" else "Diagnose Health", color = DarkGreen)
                        } else {
                            Text(resultLabel, color = DarkGreen)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("$confidenceScore%", color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                }
                
                if (resultLabel.isNotEmpty() || lastScanFailed) {
                    TextButton(onClick = { 
                        resultLabel = "" 
                        lastScanFailed = false
                        capturedBitmap = null
                        // trigerring autoScan again via LaunchedEffect by resetting resultLabel
                    }) {
                        Text(if (lastScanFailed) "Try again" else "Clear and scan again", color = White.copy(alpha = 0.7f))
                    }
                }
            }
        }
        
        BotanocanBottomBar(navController, modifier = Modifier.align(Alignment.BottomCenter))

        IconButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .size(48.dp)
                .zIndex(2f)
        ) {
            Icon(Icons.Default.Close, contentDescription = "Close", tint = White, modifier = Modifier.size(32.dp))
        }
    }
}

private fun identifyFromCamera(
    context: Context,
    imageCapture: ImageCapture,
    mode: String,
    onResult: (String, Int, String, String, String, String, String, String, String, Bitmap) -> Unit
) {
    imageCapture.takePicture(
        androidx.core.content.ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(image: ImageProxy) {
                val rotationDegrees = image.imageInfo.rotationDegrees
                val bitmap = image.toBitmap()
                
                val rotatedBitmap = if (rotationDegrees != 0) {
                    val matrix = Matrix().apply { postRotate(rotationDegrees.toFloat()) }
                    Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
                } else {
                    bitmap
                }
                
                image.close()
                onResult("LOADING_FREEZE", 0, "", "", "", "", "", "", "", rotatedBitmap)
                
                processImageWithApi(context, rotatedBitmap, mode) { name, score, imageUrl, treatment, desc, water, light, fert, prune ->
                    onResult(name, score, imageUrl, treatment, desc, water, light, fert, prune, rotatedBitmap)
                }
            }

            override fun onError(exception: ImageCaptureException) {
                onResult("", 0, "", "", "", "", "", "", "", Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888))
            }
        }
    )
}

private fun processImageWithApi(
    context: Context,
    bitmap: Bitmap,
    mode: String,
    onResult: (String, Int, String, String, String, String, String, String, String) -> Unit
) {
    val mainHandler = android.os.Handler(android.os.Looper.getMainLooper())
    
    @Suppress("OPT_IN_USAGE")
    kotlinx.coroutines.GlobalScope.launch(kotlinx.coroutines.Dispatchers.IO) {
        try {
            val scaledBitmap = if (bitmap.width > 1200 || bitmap.height > 1200) {
                val ratio = bitmap.width.toFloat() / bitmap.height.toFloat()
                val targetWidth = if (ratio > 1) 1200 else (1200 * ratio).toInt()
                val targetHeight = if (ratio > 1) (1200 / ratio).toInt() else 1200
                Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, true)
            } else {
                bitmap
            }

            val stream = ByteArrayOutputStream()
            scaledBitmap.compress(Bitmap.CompressFormat.JPEG, 60, stream)
            val byteArray = stream.toByteArray()
            val base64Image = "data:image/jpeg;base64," + Base64.encodeToString(byteArray, Base64.NO_WRAP)
            val request = PlantIdHealthRequest(images = listOf(base64Image))
            
            if (mode == "identify") {
                val response = PlantIdApi.service.identification(
                    apiKey = PlantIdApi.getApiKey(),
                    request = request
                )
                
                if (response.result.is_plant?.binary == false && (response.result.is_plant?.probability ?: 0.0) > 0.5) {
                    mainHandler.post { 
                        Toast.makeText(context, "Not a plant!", Toast.LENGTH_SHORT).show() 
                        onResult("", 0, "", "", "", "", "", "", "")
                    }
                    return@launch
                }

                val bestResult = response.result.classification?.suggestions?.firstOrNull()
                if (bestResult != null) {
                    val name = bestResult.details?.common_names?.firstOrNull() ?: bestResult.name
                    val imageUrl = bestResult.similar_images?.firstOrNull()?.url ?: ""
                    
                    val descriptionElement = bestResult.details?.description
                    val description = when {
                        descriptionElement == null -> ""
                        descriptionElement.isJsonPrimitive -> descriptionElement.asString
                        descriptionElement.isJsonObject -> descriptionElement.asJsonObject.get("value")?.asString ?: ""
                        else -> ""
                    }.replace("+", " ").replace("\\n", "\n").trim()
                    
                    val waterInfo = (bestResult.details?.watering?.description ?: "Water when soil is dry").replace("+", " ")
                    val lightInfo = (bestResult.details?.sunlight?.description ?: "Bright indirect light").replace("+", " ")
                    val fertInfo = (bestResult.details?.fertilizing?.description ?: "Fertilize monthly in spring/summer").replace("+", " ")
                    val pruneInfo = (bestResult.details?.pruning?.description ?: "Remove dead leaves as needed").replace("+", " ")
                    
                    mainHandler.post { onResult(name, ((bestResult.probability ?: 0.0) * 100).toInt(), imageUrl, "", description, waterInfo, lightInfo, fertInfo, pruneInfo) }
                } else {
                    mainHandler.post { 
                        Toast.makeText(context, "No result found", Toast.LENGTH_SHORT).show() 
                        onResult("", 0, "", "", "", "", "", "", "")
                    }
                }
            } else {
                val response = PlantIdApi.service.healthAssessment(
                    apiKey = PlantIdApi.getApiKey(),
                    request = request
                )
                
                val bestResult = response.result.disease?.suggestions?.firstOrNull()
                if (bestResult != null && (bestResult.probability ?: 0.0) >= 0.1) {
                    val treatment = bestResult.details?.treatment
                    val adviceText = StringBuilder().apply {
                        treatment?.prevention?.let { if (it.isNotEmpty()) append("Prevention: ${it.joinToString(" ")}\n\n") }
                        treatment?.biological?.let { if (it.isNotEmpty()) append("Biological: ${it.joinToString(" ")}\n\n") }
                        treatment?.chemical?.let { if (it.isNotEmpty()) append("Chemical: ${it.joinToString(" ")}") }
                    }.toString().trim()
                    
                    val diseaseName = bestResult.name
                    val imageUrl = bestResult.similar_images?.firstOrNull()?.url ?: ""
                    
                    val descriptionElement = bestResult.details?.description
                    val description = when {
                        descriptionElement == null -> ""
                        descriptionElement.isJsonPrimitive -> descriptionElement.asString
                        descriptionElement.isJsonObject -> descriptionElement.asJsonObject.get("value")?.asString ?: ""
                        else -> ""
                    }.replace("+", " ").replace("\\n", "\n").trim()
                    
                    mainHandler.post { onResult(diseaseName, ((bestResult.probability ?: 0.0) * 100).toInt(), imageUrl, adviceText, description, "", "", "", "") }
                } else {
                    val prob = response.result.is_healthy?.probability ?: 1.0
                    mainHandler.post { 
                        onResult("Healthy", (prob * 100).toInt(), "", "Your plant looks healthy!", "No issues detected.", "", "", "", "")
                    }
                }
            }
        } catch (e: Exception) {
            val errorMessage = when (e) {
                is retrofit2.HttpException -> {
                    when (e.code()) {
                        401 -> "Invalid API Key"
                        429 -> "Server Busy: Too many requests. Please wait a minute before trying again."
                        403 -> "API Key quota exceeded"
                        413 -> "Image too large"
                        else -> "Server error: ${e.code()}"
                    }
                }
                is java.io.IOException -> "Connection error: Check your internet"
                else -> "Error: ${e.localizedMessage}"
            }
            mainHandler.post { 
                Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                onResult("", 0, "", "", "", "", "", "", "")
            }
        }
    }
}
