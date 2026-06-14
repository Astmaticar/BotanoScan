package com.example.myapplication

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapplication.data.defaultPlants
import com.example.myapplication.data.globalPlantDatabase
import com.example.myapplication.data.Plant
import com.example.myapplication.ui.screens.*
import com.example.myapplication.ui.viewmodels.AuthViewModel
import com.example.myapplication.ui.viewmodels.PlantViewModel

@Composable
fun BotanocanApp() {
    // Inicijalizacija kontrolera za navigaciju
    val navController = rememberNavController()
    // ViewModels koji upravljaju podacima za biljke i korisnike
    val viewModel: PlantViewModel = viewModel()
    val authViewModel: AuthViewModel = viewModel()
    
    // Promatranje stanja: lista biljaka i trenutni korisnik
    val myPlants by viewModel.myPlants.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()

    // Svaki put kad se korisnik promijeni, ažuriraj ID u PlantViewModelu
    // Ovo osigurava da korisnik vidi samo svoje biljke (multi-user podrška)
    LaunchedEffect(currentUser) {
        viewModel.setUserId(currentUser?.uid ?: "")
    }

    // Određivanje početnog ekrana: Ako je korisnik ulogiran ide na 'home', inače na 'welcome'
    val startDest = remember(currentUser) { if (currentUser != null) "home" else "welcome" }

    key(startDest) {
        NavHost(
            navController = navController, 
            startDestination = startDest
        ) {
            // Definicija ruta unutar aplikacije
            composable("welcome") { WelcomeScreen(navController) }
            composable("signin") { SignInScreen(navController) }
            composable("signup") { SignUpScreen(navController) }
            
            composable("home") { 
                HomeScreen(
                    navController = navController, 
                    plantList = myPlants,
                    onDelete = { plant -> viewModel.removePlant(plant) }
                )
            }
            
            composable("discover") { DiscoverScreen(navController) }
            
            // Ekran za detalje biljke - prima ime biljke kao argument
            composable(
                route = "plantDetail/{plantName}",
                arguments = listOf(navArgument("plantName") { type = NavType.StringType })
            ) { backStackEntry ->
                val plantName = backStackEntry.arguments?.getString("plantName")
                
                // Potraga za biljkom u lokalnoj bazi ili globalnom popisu (case-insensitive)
                var plant = myPlants.find { 
                    it.nickname.equals(plantName, ignoreCase = true) || 
                    it.name.equals(plantName, ignoreCase = true) || 
                    it.scientificName.equals(plantName, ignoreCase = true) 
                }
                
                var isInMyPlants = true
                
                if (plant == null) {
                    plant = globalPlantDatabase.find { it.name.equals(plantName, ignoreCase = true) || it.scientificName.equals(plantName, ignoreCase = true) }
                        ?: defaultPlants.find { it.name.equals(plantName, ignoreCase = true) || it.scientificName.equals(plantName, ignoreCase = true) }
                    isInMyPlants = false
                }

                val displayPlant = plant ?: defaultPlants[0]
                // Prikaz ekrana s detaljima biljke
                PlantDetailScreen(navController, displayPlant, isInMyPlants) { plantToAdd ->
                    viewModel.addPlant(plantToAdd)
                }
            }
            
            // Ekran kamere - podržava 'identify' (prepoznavanje) i 'diagnose' (bolesti)
            composable(
                route = "camera/{mode}/{plantName}",
                arguments = listOf(
                    navArgument("mode") { type = NavType.StringType },
                    navArgument("plantName") { type = NavType.StringType; defaultValue = "" }
                )
            ) { backStackEntry ->
                val mode = backStackEntry.arguments?.getString("mode") ?: "identify"
                val name = backStackEntry.arguments?.getString("plantName") ?: ""
                // Otvaranje ekrana kamere
                CameraScreen(navController, mode, name)
            }
            
            // Legacy camera ruta za starije pozive
            composable("camera") {
                CameraScreen(navController, "identify", "")
            }

            // Postavke aplikacije (notifikacije, auto-scan)
            composable("settings") { SettingsScreen(navController) }
            // Korisnički profil
            composable("profile") { ProfileScreen(navController, myPlants.size) }
            
            // Rezultat AI analize - prima parametre poput slike, opisa i savjeta za njegu
            composable(
                route = "diagnosis/{mode}/{plantName}?imageUrl={imageUrl}&treatment={treatment}&description={description}&diagnosis={diagnosis}&water={water}&light={light}&fertilize={fertilize}&prune={prune}",
                arguments = listOf(
                    navArgument("mode") { type = NavType.StringType },
                    navArgument("plantName") { type = NavType.StringType },
                    navArgument("imageUrl") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("treatment") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("description") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("diagnosis") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("water") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("light") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("fertilize") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("prune") { type = NavType.StringType; nullable = true; defaultValue = null }
                )
            ) { backStackEntry ->
                val mode = backStackEntry.arguments?.getString("mode") ?: "diagnose"
                val rawPlantName = backStackEntry.arguments?.getString("plantName") ?: "Unknown"
                
                // Pomoćna funkcija za dekodiranje URL parametara (kako bi čitali razmake i znakove)
                fun decode(str: String?): String? {
                    return try {
                        if (str == null) null else java.net.URLDecoder.decode(str, "UTF-8")
                    } catch (_: Exception) {
                        str?.replace("+", " ")
                    }
                }
                
                val plantName = decode(rawPlantName) ?: "Unknown"
                val imageUrl = decode(backStackEntry.arguments?.getString("imageUrl"))
                val treatment = decode(backStackEntry.arguments?.getString("treatment"))
                val description = decode(backStackEntry.arguments?.getString("description"))
                val diagnosis = decode(backStackEntry.arguments?.getString("diagnosis"))
                val water = decode(backStackEntry.arguments?.getString("water"))
                val light = decode(backStackEntry.arguments?.getString("light"))
                val fertilize = decode(backStackEntry.arguments?.getString("fertilize"))
                val prune = decode(backStackEntry.arguments?.getString("prune"))
                
                // Prikaz ekrana s rezultatima AI analize (dijagnoza ili identifikacija)
                DiagnosisScreen(
                    navController = navController, 
                    mode = mode, 
                    resultName = plantName, 
                    passedImageUrl = imageUrl, 
                    treatmentAdvice = treatment, 
                    plantDescription = description,
                    diagnosisResult = diagnosis,
                    passedWater = water,
                    passedLight = light,
                    passedFertilize = fertilize,
                    passedPrune = prune
                ) { nickname: String, scientific: String, dynamicImageUrl: String? ->
                    if (mode == "identify") {
                        // Logika za dodavanje nove biljke u kolekciju korisnika
                        var finalNickname = nickname
                        var suffix = 2
                        while (myPlants.any { it.nickname.equals(finalNickname, ignoreCase = true) }) {
                            finalNickname = "$nickname ($suffix)"
                            suffix++
                        }
                        
                        val template = globalPlantDatabase.find { it.name.equals(scientific, ignoreCase = true) || it.scientificName.equals(scientific, ignoreCase = true) } 
                            ?: defaultPlants.find { it.name.equals(scientific, ignoreCase = true) || it.scientificName.equals(scientific, ignoreCase = true) }
                        
                        val plantToAdd = Plant(
                            id = 0,
                            userId = currentUser?.uid ?: "", 
                            name = scientific,
                            nickname = finalNickname,
                            scientificName = scientific,
                            imageUrl = dynamicImageUrl ?: template?.imageUrl ?: "",
                            description = (description ?: template?.description ?: "Botanical data provided by AI.").replace("+", " "),
                            water = if (!water.isNullOrEmpty()) water.replace("+", " ") else (template?.water ?: "Water when soil is dry"),
                            light = if (!light.isNullOrEmpty()) light.replace("+", " ") else (template?.light ?: "Bright indirect light"),
                            fertilize = if (!fertilize.isNullOrEmpty()) fertilize.replace("+", " ") else (template?.fertilize ?: "Fertilize monthly"),
                            pruning = if (!prune.isNullOrEmpty()) prune.replace("+", " ") else (template?.pruning ?: "Remove dead leaves"),
                            dateAdded = System.currentTimeMillis()
                        )
                        viewModel.addPlant(plantToAdd)
                    } else if (mode == "diagnose") {
                        // Logika za ažuriranje povijesti bolesti postojeće biljke
                        val existingPlant = myPlants.find { 
                            it.nickname.equals(plantName, ignoreCase = true) || 
                            it.name.equals(plantName, ignoreCase = true) 
                        }

                        if (existingPlant != null) {
                            val date = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
                            val diagnosisToSave = (diagnosis ?: scientific).replace("+", " ")
                            val newEntry = "$date: $diagnosisToSave\n"
                            
                            if (!existingPlant.healthHistory.contains(newEntry)) {
                                val updatedHistory = existingPlant.healthHistory + newEntry
                                viewModel.addPlant(existingPlant.copy(healthHistory = updatedHistory))
                            }
                        }
                    }
                } 
            }
        }
    }
}
