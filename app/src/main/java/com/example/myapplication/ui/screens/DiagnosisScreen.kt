package com.example.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.myapplication.data.Plant
import com.example.myapplication.data.globalPlantDatabase
import com.example.myapplication.ui.components.BotanocanBottomBar
import com.example.myapplication.ui.theme.*

@Composable
fun DiagnosisScreen(
    navController: NavController, 
    mode: String, 
    resultName: String, 
    passedImageUrl: String? = null,
    treatmentAdvice: String? = null,
    plantDescription: String? = null,
    diagnosisResult: String? = null,
    passedWater: String? = null,
    passedLight: String? = null,
    passedFertilize: String? = null,
    passedPrune: String? = null,
    onAddPlant: (nickname: String, scientificName: String, imageUrl: String?) -> Unit
) {
    // Clean name for display/scientific name
    val scientificName = if (mode == "identify") resultName.split("___").first().replace("_", " ") else (diagnosisResult ?: resultName)
    
    // User-editable nickname
    var nickname by remember { mutableStateOf(if (mode == "identify") scientificName else resultName) }
    var isEditingName by remember { mutableStateOf(false) }

    // Find the plant data globally for the identification mode
    val identifiedPlant = globalPlantDatabase.find { it.name.equals(scientificName, ignoreCase = true) }
    
    val title = if (mode == "identify") nickname else "Diagnosis: $scientificName"
    
    val water = if (!passedWater.isNullOrEmpty()) passedWater.replace("+", " ") else (identifiedPlant?.water ?: "Water when soil is dry")
    val light = if (!passedLight.isNullOrEmpty()) passedLight.replace("+", " ") else (identifiedPlant?.light ?: "Bright indirect light")
    val fertilize = if (!passedFertilize.isNullOrEmpty()) passedFertilize.replace("+", " ") else (identifiedPlant?.fertilize ?: "Fertilize monthly")
    val prune = if (!passedPrune.isNullOrEmpty()) passedPrune.replace("+", " ") else (identifiedPlant?.pruning ?: "Remove dead leaves")
    
    val description = if (!plantDescription.isNullOrEmpty()) {
        plantDescription.replace("+", " ").replace("\\n", "\n")
    } else if (mode == "identify") {
        identifiedPlant?.description?.replace("+", " ") ?: "Successfully identified $scientificName! This plant is a great addition to your collection."
    } else {
        "Diagnosis result for your plant shows symptoms of $scientificName."
    }
    
    val imageUrl = if (!passedImageUrl.isNullOrEmpty()) passedImageUrl else (identifiedPlant?.imageUrl ?: "")

    Scaffold(
        bottomBar = { BotanocanBottomBar(navController) },
        containerColor = MossGreen
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            Box(modifier = Modifier.fillMaxWidth().height(300.dp)) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = scientificName,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.align(Alignment.TopEnd).padding(16.dp).size(48.dp).background(Color.Black.copy(alpha = 0.3f), CircleShape)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = White, modifier = Modifier.size(32.dp))
                }
                
                if (mode == "diagnose") {
                    val isHealthy = scientificName.equals("Healthy", ignoreCase = true)
                    Surface(
                        modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
                        color = if (isHealthy) SageGreen.copy(alpha = 0.9f) else Color.Red.copy(alpha = 0.8f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isHealthy) Icons.Default.Check else Icons.Default.HealthAndSafety,
                                contentDescription = null, 
                                tint = White, 
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isHealthy) "Plant is Healthy" else "Health Issue Detected", 
                                color = White, 
                                fontSize = 12.sp, 
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MossGreen,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp).verticalScroll(rememberScrollState())) {
                    if (mode == "identify") {
                        if (isEditingName) {
                            OutlinedTextField(
                                value = nickname,
                                onValueChange = { nickname = it },
                                label = { Text("Name your plant", color = DarkGreen) },
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = LocalTextStyle.current.copy(color = DarkGreen),
                                trailingIcon = {
                                    IconButton(onClick = { isEditingName = false }) {
                                        Icon(Icons.Default.Add, contentDescription = "Done", tint = DarkGreen)
                                    }
                                },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = DarkGreen,
                                    unfocusedBorderColor = DarkGreen.copy(alpha = 0.5f),
                                    focusedLabelColor = DarkGreen,
                                    cursorColor = DarkGreen,
                                    focusedTextColor = DarkGreen,
                                    unfocusedTextColor = DarkGreen
                                )
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = nickname, 
                                    color = DarkGreen, 
                                    fontSize = if (nickname.length > 15) 20.sp else 24.sp, 
                                    fontWeight = FontWeight.Bold, 
                                    modifier = Modifier.weight(1f),
                                    maxLines = 2
                                )
                                IconButton(onClick = { isEditingName = true }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit name", tint = DarkGreen)
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Button(
                                    onClick = { 
                                        onAddPlant(nickname, scientificName, passedImageUrl)
                                        navController.navigate("home") {
                                            popUpTo("home") { inclusive = true }
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = SageGreen),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = White)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Add", color = White)
                                }
                            }
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = title, 
                                color = DarkGreen, 
                                fontSize = if (title.length > 20) 18.sp else 22.sp, 
                                fontWeight = FontWeight.Bold, 
                                modifier = Modifier.weight(1f),
                                maxLines = 2
                            )
                            Button(
                                onClick = { 
                                    onAddPlant(nickname, scientificName, passedImageUrl)
                                    navController.navigate("home") {
                                        popUpTo("home") { inclusive = true }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SageGreen),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, tint = White)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Save", color = White)
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    if (mode == "identify") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DetailChip(Modifier.weight(1f), "Water", water)
                            DetailChip(Modifier.weight(1f), "Light", light)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            DetailChip(Modifier.weight(1f), "Fertilize", fertilize)
                            DetailChip(Modifier.weight(1f), "Pruning", prune)
                        }
                    } else {
                        // Treatment Advice for Diagnosis mode
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = LightGreen.copy(alpha = 0.3f)),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text("Treatment Advice", fontWeight = FontWeight.Bold, color = DarkGreen, fontSize = 18.sp)
                                Spacer(modifier = Modifier.height(12.dp))
                                if (!treatmentAdvice.isNullOrEmpty()) {
                                    Text(treatmentAdvice.replace("+", " "), fontSize = 15.sp, color = DarkGreen, lineHeight = 22.sp)
                                } else {
                                    Text("• Prune affected leaves immediately.\n• Improve air circulation around the plant.\n• Avoid getting water on the foliage.\n• Consider using an organic fungicide.", fontSize = 15.sp, color = DarkGreen, lineHeight = 22.sp)
                                }
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Text(
                        "Description",
                        fontWeight = FontWeight.Bold,
                        color = DarkGreen,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        description,
                        color = Color.Black.copy(alpha = 0.7f),
                        fontSize = 15.sp,
                        lineHeight = 22.sp
                    )
                    
                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }
    }
}

@Composable
fun DetailChip(modifier: Modifier = Modifier, label: String, value: String) {
    Surface(
        color = LightGreen.copy(alpha = 0.5f),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.height(65.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.Center) {
            Text(label, fontSize = 11.sp, color = DarkGreen.copy(alpha = 0.6f))
            Text(
                value, 
                fontWeight = FontWeight.Bold, 
                color = DarkGreen, 
                fontSize = 13.sp,
                maxLines = 2,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
    }
}
