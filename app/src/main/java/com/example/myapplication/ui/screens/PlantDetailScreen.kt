package com.example.myapplication.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.myapplication.data.Plant
import com.example.myapplication.ui.components.BotanocanBottomBar
import com.example.myapplication.ui.theme.*

@Composable
fun PlantDetailScreen(
    navController: NavController, 
    plant: Plant, 
    isInMyPlants: Boolean,
    onAdd: (Plant) -> Unit = {}
) {
    Scaffold(
        bottomBar = { BotanocanBottomBar(navController) },
        containerColor = MossGreen
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            Box(modifier = Modifier.fillMaxWidth().height(300.dp)) {
                AsyncImage(
                    model = plant.imageUrl,
                    contentDescription = plant.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                // Back button
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.align(Alignment.TopStart).padding(8.dp)
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Back", tint = White)
                }
            }
            
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (plant.nickname.isNotEmpty()) plant.nickname else plant.name, 
                            color = DarkGreen, 
                            fontSize = 24.sp, 
                            fontWeight = FontWeight.Bold
                        )
                        if (plant.nickname.isNotEmpty() && plant.scientificName.isNotEmpty()) {
                            Text(
                                text = plant.scientificName, 
                                color = DarkGreen.copy(alpha = 0.6f), 
                                fontSize = 14.sp, 
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
                        }
                    }
                    
                    if (isInMyPlants) {
                        IconButton(
                            onClick = { navController.navigate("camera/diagnose/${plant.nickname.ifEmpty { plant.name }}") },
                            modifier = Modifier.background(SageGreen, RoundedCornerShape(8.dp))
                        ) {
                            Icon(Icons.Default.MedicalServices, contentDescription = "Diagnose", tint = White)
                        }
                    } else {
                        IconButton(
                            onClick = {
                                onAdd(plant)
                                navController.navigate("home") {
                                    popUpTo("home") { inclusive = true }
                                }
                            },
                            modifier = Modifier.background(SageGreen, RoundedCornerShape(8.dp))
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add", tint = White)
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Care info cards
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DetailCard(Modifier.weight(1f), "Water", plant.water)
                    DetailCard(Modifier.weight(1f), "Light", plant.light)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DetailCard(Modifier.weight(1f), "Fertilize", plant.fertilize)
                    DetailCard(Modifier.weight(1f), "Pruning", plant.pruning)
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = plant.description,
                    color = DarkGreen.copy(alpha = 0.7f),
                    fontSize = 14.sp
                )
                
                if (isInMyPlants && plant.healthHistory.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Health History", color = DarkGreen, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = White.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = plant.healthHistory,
                            modifier = Modifier.padding(12.dp),
                            color = DarkGreen,
                            fontSize = 14.sp
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun DetailCard(modifier: Modifier = Modifier, label: String, value: String) {
    var expanded by remember { mutableStateOf(false) }
    
    Card(
        modifier = modifier
            .animateContentSize()
            .clickable { expanded = !expanded }
            .then(if (expanded) Modifier.wrapContentHeight() else Modifier.height(65.dp)),
        colors = CardDefaults.cardColors(containerColor = LightGreen),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .fillMaxWidth(), 
            verticalArrangement = Arrangement.Center
        ) {
            Text(label, fontSize = 11.sp, color = DarkGreen.copy(alpha = 0.7f))
            Text(
                value, 
                fontWeight = FontWeight.Bold, 
                color = DarkGreen, 
                fontSize = 13.sp,
                maxLines = if (expanded) Int.MAX_VALUE else 2,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
    }
}
