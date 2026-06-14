package com.example.myapplication.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material.icons.filled.Person
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import com.example.myapplication.ui.theme.*
import com.example.myapplication.ui.viewmodels.AuthViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController, plantCount: Int, authViewModel: AuthViewModel = viewModel()) {
    val context = LocalContext.current
    val user by authViewModel.currentUser.collectAsState()
    val profileImageUri by authViewModel.profileImageUri.collectAsState()
    var showImageSourceDialog by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            authViewModel.setProfileImage(uri)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            val path = android.provider.MediaStore.Images.Media.insertImage(context.contentResolver, bitmap, "ProfilePic_${System.currentTimeMillis()}", null)
            if (path != null) {
                authViewModel.setProfileImage(android.net.Uri.parse(path))
            }
        }
    }

    if (showImageSourceDialog) {
        AlertDialog(
            onDismissRequest = { showImageSourceDialog = false },
            containerColor = LightGreen,
            title = { Text("Update Profile Picture", color = DarkGreen) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Choose a source for your new profile picture", color = DarkGreen)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { 
                            galleryLauncher.launch("image/*")
                            showImageSourceDialog = false 
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = SageGreen)
                    ) {
                        Text("Open Gallery", color = White)
                    }
                    Button(
                        onClick = { 
                            cameraLauncher.launch(null)
                            showImageSourceDialog = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = SageGreen)
                    ) {
                        Text("Use Camera", color = White)
                    }
                    if (profileImageUri != null) {
                        OutlinedButton(
                            onClick = { 
                                authViewModel.removeProfileImage()
                                showImageSourceDialog = false
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red),
                            border = ButtonDefaults.outlinedButtonBorder.copy(brush = androidx.compose.ui.graphics.SolidColor(Color.Red))
                        ) {
                            Text("Remove Picture")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showImageSourceDialog = false }) { Text("Cancel", color = DarkGreen) }
            }
        )
    }

    val joinedDate = remember(user) {
        val timestamp = user?.metadata?.creationTimestamp
        if (timestamp != null && timestamp > 0) {
            val date = Date(timestamp)
            SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(date)
        } else {
            "Recently"
        }
    }

    val displayName = user?.displayName?.ifBlank { user?.email?.substringBefore("@") } ?: "User"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile", color = DarkGreen) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = DarkGreen)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        authViewModel.signOut()
                        navController.navigate("welcome") {
                            popUpTo(0)
                        }
                    }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Logout", tint = DarkGreen)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MossGreen)
            )
        },
        containerColor = MossGreen
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(White)
                        .clickable { showImageSourceDialog = true },
                    contentAlignment = Alignment.Center
                ) {
                    if (profileImageUri != null) {
                        AsyncImage(
                            model = profileImageUri,
                            contentDescription = "Profile",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profile",
                            tint = DarkGreen,
                            modifier = Modifier.size(80.dp)
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(SageGreen)
                        .clickable { showImageSourceDialog = true },
                    color = SageGreen
                ) {
                    Icon(
                        Icons.Default.Edit, 
                        contentDescription = "Change Picture", 
                        tint = White,
                        modifier = Modifier.padding(6.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(displayName, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = DarkGreen)
            Text(user?.email ?: "no email", fontSize = 16.sp, color = DarkGreen.copy(alpha = 0.7f))
            
            Spacer(modifier = Modifier.height(32.dp))
            
            ProfileInfoRow("Email", user?.email ?: "-")
            ProfileInfoRow("Joined", joinedDate)
            ProfileInfoRow("Plants", plantCount.toString())
        }
    }
}

@Composable
fun ProfileInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontWeight = FontWeight.Medium, color = DarkGreen)
        Text(value, color = DarkGreen.copy(alpha = 0.7f))
    }
}
