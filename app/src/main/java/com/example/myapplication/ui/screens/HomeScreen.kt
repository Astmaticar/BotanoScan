package com.example.myapplication.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.viewmodels.AuthViewModel
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.myapplication.data.NotificationHelper
import com.example.myapplication.data.Plant
import com.example.myapplication.ui.components.BotanocanBottomBar
import com.example.myapplication.ui.theme.*

enum class SortOrder {
    NEWEST, OLDEST, AZ, ZA
}

@Composable
fun HomeScreen(navController: NavController, plantList: List<Plant>, onDelete: (Plant) -> Unit = {}) {
    var sortOrder by remember { mutableStateOf(SortOrder.NEWEST) }
    var showAddDialog by remember { mutableStateOf(false) }
    var plantToDelete by remember { mutableStateOf<Plant?>(null) }
    val context = LocalContext.current
    
    if (showAddDialog) {
        AddPlantDialog(
            onDismiss = { showAddDialog = false },
            onScan = { 
                showAddDialog = false
                navController.navigate("camera/identify/ ") 
            },
            onGallery = {
                showAddDialog = false
                navController.navigate("camera/identify/gallery")
            }
        )
    }

    if (plantToDelete != null) {
        AlertDialog(
            onDismissRequest = { plantToDelete = null },
            containerColor = LightGreen,
            title = { Text("Remove Plant", color = DarkGreen, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to remove '${plantToDelete?.nickname?.ifEmpty { plantToDelete?.name }}' from your collection?", color = DarkGreen) },
            confirmButton = {
                Button(
                    onClick = {
                        plantToDelete?.let { onDelete(it) }
                        plantToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Remove", color = White)
                }
            },
            dismissButton = {
                TextButton(onClick = { plantToDelete = null }) {
                    Text("Cancel", color = DarkGreen)
                }
            }
        )
    }

    // Single Notification Reminder when entering HomeScreen
    LaunchedEffect(Unit) {
        if (GlobalSettings.notificationsEnabled && plantList.isNotEmpty()) {
            NotificationHelper.sendGenericCareReminder(context)
        }
    }

    val sortedPlants = remember(plantList, sortOrder) {
        val list = plantList.toList()
        when (sortOrder) {
            SortOrder.AZ -> list.sortedBy { it.nickname.ifEmpty { it.name }.lowercase() }
            SortOrder.ZA -> list.sortedByDescending { it.nickname.ifEmpty { it.name }.lowercase() }
            SortOrder.NEWEST -> list.sortedByDescending { it.dateAdded }
            SortOrder.OLDEST -> list.sortedBy { it.dateAdded }
        }
    }

    Scaffold(
        bottomBar = { BotanocanBottomBar(navController) },
        containerColor = MossGreen
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
        ) {
            item { 
                HeaderSection(navController)
                Spacer(modifier = Modifier.height(24.dp))
            }
            
            item { 
                DailyTasksSection(plantList)
                Spacer(modifier = Modifier.height(24.dp))
            }
            
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("My plants", color = DarkGreen, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    
                    Spacer(modifier = Modifier.weight(1f))

                    Box {
                        var expanded by remember { mutableStateOf(false) }
                        IconButton(onClick = { expanded = true }) {
                            Icon(Icons.Default.FilterList, contentDescription = "Filter", tint = DarkGreen)
                        }
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("A to Z") },
                                onClick = { sortOrder = SortOrder.AZ; expanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Z to A") },
                                onClick = { sortOrder = SortOrder.ZA; expanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Newest first") },
                                onClick = { sortOrder = SortOrder.NEWEST; expanded = false }
                            )
                            DropdownMenuItem(
                                text = { Text("Oldest first") },
                                onClick = { sortOrder = SortOrder.OLDEST; expanded = false }
                            )
                        }
                    }

                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add plant", tint = DarkGreen)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            items(sortedPlants) { plant ->
                MyPlantItem(
                    plant = plant, 
                    navController = navController,
                    onDelete = { plantToDelete = plant }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun AddPlantDialog(
    onDismiss: () -> Unit, 
    onScan: () -> Unit, 
    onGallery: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = LightGreen,
        shape = RoundedCornerShape(16.dp),
        title = { Text("Add new plant", color = DarkGreen, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onScan,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = SageGreen)
                ) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Identify with Camera", color = White)
                }

                Button(
                    onClick = onGallery,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = SageGreen)
                ) {
                    Icon(Icons.Default.Image, contentDescription = null, tint = White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Identify from Gallery", color = White)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Gray)
            }
        }
    )
}

@Composable
fun HeaderSection(navController: NavController, authViewModel: AuthViewModel = viewModel()) {
    val user by authViewModel.currentUser.collectAsState()
    val profileImageUri by authViewModel.profileImageUri.collectAsState()

    val displayName = user?.displayName?.ifBlank { user?.email?.substringBefore("@") } ?: "User"

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { navController.navigate("settings") }) {
            Icon(Icons.Default.Menu, contentDescription = "Menu", tint = DarkGreen)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Hello!", color = DarkGreen, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text("@$displayName", color = DarkGreen.copy(alpha = 0.7f), fontSize = 14.sp)
        }
        
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(White)
                .clickable { navController.navigate("profile") },
            contentAlignment = Alignment.Center
        ) {
            if (profileImageUri != null) {
                AsyncImage(
                    model = profileImageUri,
                    contentDescription = "Profile Picture",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile",
                    tint = DarkGreen,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

@Composable
fun DailyTasksSection(plantList: List<Plant>) {
    val tasks = remember(plantList) {
        val list = mutableListOf<Pair<Plant, Pair<String, ImageVector>>>()
        
        plantList.forEach { plant ->
            // General care: Watering
            val waterLower = plant.water.lowercase()
            if (waterLower.contains("dry") || waterLower.contains("week") || waterLower.contains("often") || waterLower.contains("regularly")) {
                list.add(plant to ("Watering" to Icons.Default.WaterDrop))
            }
            
            // General care: Pruning
            val pruningLower = plant.pruning.lowercase()
            if (pruningLower.contains("remove") || pruningLower.contains("dead") || pruningLower.contains("cut")) {
                list.add(plant to ("Prune dead leaves" to Icons.Default.ContentCut))
            }
            
            // Health specific tasks from history
            if (plant.healthHistory.isNotEmpty()) {
                val lastDiagnosis = plant.healthHistory.lines().lastOrNull { it.isNotBlank() } ?: ""
                when {
                    lastDiagnosis.contains("nutrient", ignoreCase = true) -> {
                        list.add(plant to ("Change soil" to Icons.Default.Eco))
                        list.add(plant to ("Add fertilizer" to Icons.Default.Grass))
                    }
                    lastDiagnosis.contains("fungal", ignoreCase = true) || 
                    lastDiagnosis.contains("mildew", ignoreCase = true) ||
                    lastDiagnosis.contains("pest", ignoreCase = true) -> {
                        list.add(plant to ("Prune affected parts" to Icons.Default.ContentCut))
                    }
                    lastDiagnosis.contains("water excess", ignoreCase = true) || 
                    lastDiagnosis.contains("root rot", ignoreCase = true) -> {
                        list.add(plant to ("Change soil / check roots" to Icons.Default.Waves))
                    }
                }
            }
        }
        
        if (list.size < 2 && plantList.isNotEmpty()) {
            list.add(plantList.first() to ("Check sunlight" to Icons.Default.WbSunny))
        }
        
        list.shuffled().distinctBy { it.first.id.toString() + it.second.first }
    }

    var showAllTasks by remember { mutableStateOf(false) }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text("Daily tasks", color = DarkGreen, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            if (tasks.size > 3) {
                Text(
                    if (showAllTasks) "Show less" else "See all (${tasks.size})", 
                    color = DarkGreen.copy(alpha = 0.6f), 
                    fontSize = 14.sp,
                    modifier = Modifier.clickable { showAllTasks = !showAllTasks }
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        
        if (tasks.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = LightGreen.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    "All caught up! No tasks for today.", 
                    modifier = Modifier.padding(16.dp),
                    color = DarkGreen.copy(alpha = 0.7f)
                )
            }
        } else {
            if (showAllTasks) {
                // Show as list if "See all" is clicked
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    tasks.forEach { (plant, taskInfo) ->
                        TaskItemLong(
                            plant = plant.nickname.ifEmpty { plant.name }, 
                            task = taskInfo.first, 
                            imageUrl = plant.imageUrl, 
                            taskIcon = taskInfo.second
                        )
                    }
                }
            } else {
                // Horizontal list concept to keep home screen compact
                androidx.compose.foundation.lazy.LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(end = 16.dp)
                ) {
                    items(tasks.take(5)) { (plant, taskInfo) ->
                        TaskCard(
                            plant = plant.nickname.ifEmpty { plant.name }, 
                            task = taskInfo.first, 
                            imageUrl = plant.imageUrl, 
                            taskIcon = taskInfo.second
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TaskItemLong(plant: String, task: String, imageUrl: String, taskIcon: ImageVector) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = LightGreen),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Gray),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(plant, fontWeight = FontWeight.Bold, color = DarkGreen)
                Text(task, fontSize = 12.sp, color = DarkGreen.copy(alpha = 0.7f))
            }
            Spacer(modifier = Modifier.weight(1f))
            Icon(taskIcon, contentDescription = null, tint = DarkGreen)
        }
    }
}

@Composable
fun TaskCard(plant: String, task: String, imageUrl: String, taskIcon: ImageVector) {
    Card(
        modifier = Modifier.width(210.dp).height(70.dp),
        colors = CardDefaults.cardColors(containerColor = LightGreen),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(White),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    task, 
                    fontSize = 12.sp, 
                    color = DarkGreen, 
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                Text(
                    plant, 
                    fontSize = 11.sp, 
                    color = DarkGreen.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
            }
            Icon(taskIcon, contentDescription = null, tint = DarkGreen, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
fun MyPlantItem(plant: Plant, navController: NavController, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = { 
            val encodedName = android.net.Uri.encode(plant.nickname.ifEmpty { plant.name })
            navController.navigate("plantDetail/$encodedName") 
        },
        colors = CardDefaults.cardColors(containerColor = LightGreen),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = plant.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Gray),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(plant.nickname.ifEmpty { plant.name }, fontWeight = FontWeight.Bold, color = DarkGreen)
            Spacer(modifier = Modifier.weight(1f))
            IconButton(onClick = { onDelete() }) {
                Icon(Icons.Default.RemoveCircleOutline, contentDescription = "Remove", tint = Color.DarkGray.copy(alpha = 0.7f))
            }
        }
    }
}
