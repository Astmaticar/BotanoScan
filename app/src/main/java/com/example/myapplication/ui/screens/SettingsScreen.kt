package com.example.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapplication.ui.viewmodels.AuthViewModel
import androidx.navigation.NavController
import com.example.myapplication.ui.theme.*

@Composable
fun SettingsScreen(navController: NavController, authViewModel: AuthViewModel = viewModel()) {
    val user by authViewModel.currentUser.collectAsState()
    var autoScan by remember { mutableStateOf(GlobalSettings.autoScanEnabled) }
    var notifications by remember { mutableStateOf(GlobalSettings.notificationsEnabled) }

    Box(modifier = Modifier.fillMaxSize().background(MossGreen)) {
        // Close Button with Z-Index fix
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(24.dp)
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.2f))
                .clickable { navController.popBackStack() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close",
                tint = DarkGreen,
                modifier = Modifier.size(24.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .padding(top = 60.dp)
        ) {
            Text(
                "Settings",
                color = DarkGreen,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(32.dp))

            SettingToggle("Automatic Scanning", autoScan) {
                autoScan = it
                GlobalSettings.saveAutoScan(it)
            }
            
            SettingToggle("Notifications", notifications) {
                notifications = it
                GlobalSettings.saveNotifications(it)
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text("Account", color = DarkGreen, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(user?.email ?: "Not signed in", color = DarkGreen.copy(alpha = 0.6f))
            
            Spacer(modifier = Modifier.weight(1f))
            
            Button(
                onClick = { 
                    authViewModel.signOut()
                    navController.navigate("welcome") {
                        popUpTo(0) { inclusive = true }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = DarkGreen),
                shape = MaterialTheme.shapes.medium
            ) {
                Text("Logout", color = Color.White)
            }
        }
    }
}

@Composable
fun SettingToggle(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = DarkGreen, fontSize = 18.sp)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = White,
                checkedTrackColor = DarkGreen,
                uncheckedThumbColor = SageGreen,
                uncheckedTrackColor = Color.White.copy(alpha = 0.3f)
            )
        )
    }
}
