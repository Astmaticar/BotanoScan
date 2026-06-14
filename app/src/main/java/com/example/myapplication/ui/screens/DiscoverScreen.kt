package com.example.myapplication.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Looper
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import com.example.myapplication.ui.components.BotanocanBottomBar
import com.example.myapplication.ui.theme.*
import com.google.android.gms.location.*
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import java.util.Locale

data class GardenCenter(val name: String, val location: GeoPoint, val imageUrls: List<String>)

// A more reliable real-world garden center image as default
const val DEFAULT_GARDEN_CENTER_IMAGE = "https://images.unsplash.com/photo-1585320806297-9794b3e4eeae?w=800"
const val FALLBACK_CENTER_IMAGE_1 = "https://images.unsplash.com/photo-1592150621124-3c58223c604b?w=800"
const val FALLBACK_CENTER_IMAGE_2 = "https://images.unsplash.com/photo-1466692476868-aef1dfb1e735?w=800"

@SuppressLint("MissingPermission")
@Composable
fun DiscoverScreen(navController: NavController) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var userLocation by remember { mutableStateOf<GeoPoint?>(null) }
    var mapCenter by remember { mutableStateOf<GeoPoint?>(null) }
    var showMap by remember { mutableStateOf(false) }

    val myLocationProvider = remember { GpsMyLocationProvider(context) }
    
    LaunchedEffect(showMap) {
        if (showMap) {
            Configuration.getInstance().load(context, context.getSharedPreferences("osm_prefs", Context.MODE_PRIVATE))
            Configuration.getInstance().userAgentValue = context.packageName
        }
    }

    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    
    val locationCallback = remember {
        object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                locationResult.lastLocation?.let {
                    userLocation = GeoPoint(it.latitude, it.longitude)
                }
            }
        }
    }

    val startLocationUpdates = {
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000)
            .setMinUpdateIntervalMillis(2000)
            .build()
        fusedLocationClient.requestLocationUpdates(request, locationCallback, Looper.getMainLooper())
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { permissions ->
            if (permissions.values.all { it }) {
                startLocationUpdates()
            }
        }
    )

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            startLocationUpdates()
        } else {
            launcher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            fusedLocationClient.removeLocationUpdates(locationCallback)
        }
    }

    val centers = remember {
        listOf(
            // --- ZAGREB & CENTRAL CROATIA (Expanded) ---
            GardenCenter("Vrtni centar Flora (Zagreb)", GeoPoint(45.7731, 15.9754), listOf("https://www.zrinjevac.hr/UserDocsImages/vrtni_centar_flora/flora_v_01.jpg")),
            GardenCenter("Iris MBM Lučko", GeoPoint(45.7667, 15.8944), listOf("https://www.iris-mbm.hr/wp-content/uploads/2018/03/iris-mbm-vrtni-centar-zagreb.jpg")),
            GardenCenter("Vrtni centar Kalia (Zagreb)", GeoPoint(45.7686, 16.0152), listOf("https://www.kalia.hr/wp-content/uploads/2017/03/kalia-zagreb-vrtni-centar.jpg")),
            GardenCenter("Bauhaus Buzin", GeoPoint(45.7480, 15.9950), listOf("https://media.bahag.cloud/m/670561/26.jpg")),
            GardenCenter("Pevex Sesvete", GeoPoint(45.8300, 16.1100), listOf("https://pevex.hr/media/wysiwyg/prodavaonice/Sesvete_naslovna.jpg")),
            GardenCenter("Vrtni centar Šestine", GeoPoint(45.8550, 15.9550), listOf("https://www.vrtnicentar-sestine.hr/slike/naslovna1.jpg")),
            GardenCenter("Drijen Botinec", GeoPoint(45.7450, 15.9300), listOf("https://drijen.hr/wp-content/uploads/2017/04/naslovna.jpg")),
            GardenCenter("Pevex Jankomir", GeoPoint(45.8020, 15.8750), listOf("https://pevex.hr/media/wysiwyg/prodavaonice/Jankomir_naslovna.jpg")),
            GardenCenter("Bauhaus Jankomir", GeoPoint(45.8010, 15.8850), listOf("https://media.bahag.cloud/m/670562/26.jpg")),
            GardenCenter("Vrtni centar Gorica", GeoPoint(45.7100, 16.0700), listOf("https://pevex.hr/media/wysiwyg/prodavaonice/VelikaGorica_naslovna.jpg")),
            GardenCenter("Vrtni centar Samobor", GeoPoint(45.8000, 15.7100), listOf("https://pevex.hr/media/wysiwyg/prodavaonice/Samobor_naslovna.jpg")),
            GardenCenter("Vrtlarija Horvat (Zagreb)", GeoPoint(45.8200, 16.0200), listOf("https://vrtlarijahorvat.hr/wp-content/uploads/2019/02/naslovna.jpg")),
            GardenCenter("Agro-Centar Jastrebarsko", GeoPoint(45.6700, 15.6500), listOf("https://agroproma.hr/wp-content/uploads/2021/04/naslovna.jpg")),
            GardenCenter("Vrtni centar Ivanić-Grad", GeoPoint(45.7100, 16.4000), listOf("https://pevex.hr/media/wysiwyg/prodavaonice/Kutina_naslovna.jpg")),

            // --- SLAVONIJA & BARANJA (Expanded) ---
            GardenCenter("Vrtni centar Jug (Osijek)", GeoPoint(45.5492, 18.6385), listOf("https://www.zrinjevac.hr/UserDocsImages/vrtni_centar_jug/vrtni_centar_jug_v_01.jpg")),
            GardenCenter("Agro-Kuća Osijek", GeoPoint(45.5347, 18.7300), listOf("https://agro-kuca.hr/wp-content/uploads/2019/04/agro-kuca-vrtni-centar-osijek-1.jpg")),
            GardenCenter("Bauhaus Osijek", GeoPoint(45.5410, 18.7150), listOf("https://media.bahag.cloud/m/670563/26.jpg")),
            GardenCenter("Pevex Osijek", GeoPoint(45.5425, 18.7180), listOf("https://pevex.hr/media/wysiwyg/prodavaonice/Osijek_naslovna.jpg")),
            GardenCenter("Eurogarden Osijek", GeoPoint(45.5550, 18.6900), listOf("https://eurogarden.hr/wp-content/uploads/2019/03/osijek-naslovna.jpg")),
            GardenCenter("Vrtni Centar Čepin", GeoPoint(45.5200, 18.5600), listOf("https://vrtnicentarcepin.hr/wp-content/uploads/2019/04/naslovna.jpg")),
            GardenCenter("Pevex Vinkovci", GeoPoint(45.2810, 18.7910), listOf("https://pevex.hr/media/wysiwyg/prodavaonice/Vinkovci_naslovna.jpg")),
            GardenCenter("Vrtni centar Đakovo", GeoPoint(45.3117, 18.4111), listOf("https://pevex.hr/media/wysiwyg/prodavaonice/Dakovo_naslovna.jpg")),
            GardenCenter("Agro-Vrt Vukovar", GeoPoint(45.3430, 19.0010), listOf("https://pevex.hr/media/wysiwyg/prodavaonice/Vukovar_naslovna.jpg")),
            GardenCenter("Pevex Slavonski Brod", GeoPoint(45.1650, 18.0200), listOf("https://pevex.hr/media/wysiwyg/prodavaonice/SlavonskiBrod_naslovna.jpg")),
            GardenCenter("Vrtni centar Požega", GeoPoint(45.3400, 17.6800), listOf("https://pevex.hr/media/wysiwyg/prodavaonice/SlavonskiBrod_naslovna.jpg")),
            GardenCenter("Agronom Našice", GeoPoint(45.4900, 18.0900), listOf("https://agronom.hr/wp-content/uploads/2019/02/agronom-naslovna.jpg")),
            GardenCenter("Vrtlarija Valpovo", GeoPoint(45.6600, 18.4200), listOf("https://eurogarden.hr/wp-content/uploads/2019/03/osijek-naslovna.jpg")),
            GardenCenter("Pevex Virovitica", GeoPoint(45.8300, 17.3800), listOf("https://pevex.hr/media/wysiwyg/prodavaonice/Virovitica_naslovna.jpg")),
            GardenCenter("Cvjećarnica Mirta Osijek", GeoPoint(45.5600, 18.6700), listOf("https://agronom.hr/wp-content/uploads/2019/02/agronom-naslovna.jpg")),

            // --- DALMACIJA (Expanded) ---
            GardenCenter("Vrtni centar Jadro (Split)", GeoPoint(43.5358, 16.4886), listOf("https://jadro-split.hr/wp-content/uploads/2019/05/vrtni-centar-1.jpg")),
            GardenCenter("Pevex Split", GeoPoint(43.5250, 16.4750), listOf("https://pevex.hr/media/wysiwyg/prodavaonice/Split_naslovna.jpg")),
            GardenCenter("Bauhaus Split", GeoPoint(43.5186, 16.4950), listOf("https://media.bahag.cloud/m/670564/26.jpg")),
            GardenCenter("Vrtni centar Kaštela", GeoPoint(43.5500, 16.3500), listOf("https://pevex.hr/media/wysiwyg/prodavaonice/Kukuljanovo_naslovna.jpg")),
            GardenCenter("Nasadi Zadar", GeoPoint(44.1194, 15.2314), listOf("https://www.nasadi.hr/images/vrtni-centar/vrtni-centar-01.jpg")),
            GardenCenter("Pevex Zadar", GeoPoint(44.1050, 15.2550), listOf("https://pevex.hr/media/wysiwyg/prodavaonice/Zadar_naslovna.jpg")),
            GardenCenter("Vrtni centar Šibenik", GeoPoint(43.7250, 15.9150), listOf("https://pevex.hr/media/wysiwyg/prodavaonice/Sibenik_naslovna.jpg")),
            GardenCenter("Vrtlar Dubrovnik", GeoPoint(42.6507, 18.0944), listOf("https://vrtlar-dubrovnik.hr/images/galerija/vrtni-centar/vrtni-centar-dubrovnik.jpg")),
            GardenCenter("Pevex Dubrovnik", GeoPoint(42.6600, 18.1000), listOf("https://pevex.hr/media/wysiwyg/prodavaonice/Dubrovnik_naslovna.jpg")),
            GardenCenter("Vrtni centar Makarska", GeoPoint(43.2900, 17.0200), listOf("https://pevex.hr/media/wysiwyg/prodavaonice/Split_naslovna.jpg")),
            GardenCenter("Vrtni centar Trogir", GeoPoint(43.5200, 16.2500), listOf("https://pevex.hr/media/wysiwyg/prodavaonice/Trogir_naslovna.jpg")),
            GardenCenter("Agro-Centar Metković", GeoPoint(43.0500, 17.6500), listOf("https://pevex.hr/media/wysiwyg/prodavaonice/Dubrovnik_naslovna.jpg")),
            GardenCenter("Vrtni centar Korčula", GeoPoint(42.9500, 17.1300), listOf("https://pevex.hr/media/wysiwyg/prodavaonice/Split_naslovna.jpg")),

            // --- ISTRA & KVARNER (Expanded) ---
            GardenCenter("Vrtni centar Viškovo", GeoPoint(45.3750, 14.3850), listOf("https://vrtnicentar-viskovo.hr/images/gallery/vrtni-centar-viskovo-1.jpg")),
            GardenCenter("Pevex Rijeka", GeoPoint(45.3150, 14.5350), listOf("https://pevex.hr/media/wysiwyg/prodavaonice/Kukuljanovo_naslovna.jpg")),
            GardenCenter("Vrtni centar Pula", GeoPoint(44.8850, 13.8550), listOf("https://pevex.hr/media/wysiwyg/prodavaonice/Pula_naslovna.jpg")),
            GardenCenter("Bauhaus Pula", GeoPoint(44.8900, 13.8600), listOf("https://media.bahag.cloud/m/670565/26.jpg")),
            GardenCenter("Vrtni centar Poreč", GeoPoint(45.2200, 13.5900), listOf("https://pevex.hr/media/wysiwyg/prodavaonice/Porec_naslovna.jpg")),
            GardenCenter("Pevex Pazin", GeoPoint(45.2400, 13.9300), listOf("https://pevex.hr/media/wysiwyg/prodavaonice/Pazin_naslovna.jpg")),
            GardenCenter("Vrtni centar Labin", GeoPoint(45.0900, 14.1200), listOf("https://pevex.hr/media/wysiwyg/prodavaonice/Labin_naslovna.jpg")),
            GardenCenter("Vrtni centar Krk", GeoPoint(45.0200, 14.5700), listOf("https://images.unsplash.com/photo-1598902108854-10e335adac99?w=800")),
            GardenCenter("Vrtni centar Opatija", GeoPoint(45.3300, 14.3000), listOf("https://images.unsplash.com/photo-1567331711402-509c20a4009e?w=800")),
            GardenCenter("Vrtlarija Rovinj", GeoPoint(45.0800, 13.6400), listOf("https://images.unsplash.com/photo-1518531933037-91b2f5f229cc?w=800")),

            // --- NORTHERN CROATIA (Expanded) ---
            GardenCenter("Vrtni centar Iva (Varaždin)", GeoPoint(46.3044, 16.3378), listOf("https://vrtnicentariva.hr/wp-content/uploads/2021/03/u_proljece_se_voli_vrt-960x750.jpg")),
            GardenCenter("Pevex Varaždin", GeoPoint(46.3083, 16.3400), listOf("https://pevex.hr/media/wysiwyg/prodavaonice/Varazdin_naslovna.jpg")),
            GardenCenter("Pevex Čakovec", GeoPoint(46.3900, 16.4400), listOf("https://pevex.hr/media/wysiwyg/prodavaonice/Cakovec_naslovna.jpg")),
            GardenCenter("Pevex Koprivnica", GeoPoint(46.1700, 16.8300), listOf("https://pevex.hr/media/wysiwyg/prodavaonice/Koprivnica_naslovna.jpg")),
            GardenCenter("Pevex Bjelovar", GeoPoint(45.9000, 16.8500), listOf("https://pevex.hr/media/wysiwyg/prodavaonice/Bjelovar_naslovna.jpg")),
            GardenCenter("Vrtni centar Zabok", GeoPoint(46.0300, 15.9100), listOf("https://images.unsplash.com/photo-1558905758-2c94a8888176?w=800")),
            GardenCenter("Vrtni centar Križevci", GeoPoint(46.0200, 16.5400), listOf("https://pevex.hr/media/wysiwyg/prodavaonice/Krizevci_naslovna.jpg")),
            GardenCenter("Vrtni centar Krapina", GeoPoint(46.1600, 15.8700), listOf("https://images.unsplash.com/photo-1510253687831-0f982d7862fc?w=800")),

            // --- LIKA & GORSKI KOTAR ---
            GardenCenter("Vrtni centar Gospić", GeoPoint(44.5400, 15.3700), listOf("https://images.unsplash.com/photo-1530546171585-cc042ea5d7ab?w=800")),
            GardenCenter("Agronom Otočac", GeoPoint(44.8700, 15.2300), listOf("https://agronom.hr/wp-content/uploads/2019/02/agronom-naslovna.jpg")),
            GardenCenter("Vrtlarija Delnice", GeoPoint(45.4000, 14.8000), listOf("https://images.unsplash.com/photo-1518531933037-91b2f5f229cc?w=800")),

        )
    }

    val filteredCenters = remember(searchQuery, userLocation) {
        centers.filter { center ->
            val matchesSearch = center.name.contains(searchQuery, ignoreCase = true)
            matchesSearch
        }.sortedBy { center ->
            if (userLocation != null) calculateDistanceValue(userLocation, center.location) ?: Double.MAX_VALUE else 0.0
        }
    }

    Scaffold(bottomBar = { BotanocanBottomBar(navController) }, containerColor = MossGreen) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(horizontal = 16.dp)) {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(), 
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.navigate("settings") }) { 
                    Icon(Icons.Default.Menu, contentDescription = "Menu", tint = DarkGreen) 
                }
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search...", color = Gray) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = DarkGreen) },
                    modifier = Modifier.weight(1f).height(50.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = White, 
                        unfocusedContainerColor = White, 
                        focusedIndicatorColor = Color.Transparent, 
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = DarkGreen,
                        unfocusedTextColor = DarkGreen
                    ),
                    shape = RoundedCornerShape(24.dp),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = { showMap = !showMap },
                    modifier = Modifier.background(if (showMap) SageGreen else White.copy(alpha = 0.3f), CircleShape)
                ) {
                    Icon(if (showMap) Icons.Default.List else Icons.Default.Map, contentDescription = "Toggle Map", tint = if (showMap) White else DarkGreen)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (showMap) {
                Card(modifier = Modifier.fillMaxWidth().height(300.dp), shape = RoundedCornerShape(24.dp), elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)) {
                    AndroidView(
                        factory = { ctx ->
                            MapView(ctx).apply {
                                setTileSource(TileSourceFactory.MAPNIK)
                                setMultiTouchControls(true)
                                setTilesScaledToDpi(true)
                                controller.setZoom(13.0)
                                controller.setCenter(userLocation ?: GeoPoint(45.8150, 15.9819))
                            }
                        },
                        update = { view ->
                            view.overlays.clear()
                            filteredCenters.forEach { center ->
                                val marker = Marker(view).apply { 
                                    position = center.location
                                    title = center.name
                                    icon = view.context.getDrawable(org.osmdroid.library.R.drawable.marker_default)
                                    setOnMarkerClickListener { m, mapView ->
                                        userLocation = m.position as GeoPoint
                                        mapView.controller.animateTo(m.position)
                                        mapView.controller.setZoom(18.0)
                                        m.showInfoWindow()
                                        true
                                    }
                                }
                                view.overlays.add(marker)
                            }
                            val myLocationOverlay = MyLocationNewOverlay(myLocationProvider, view)
                            myLocationOverlay.enableMyLocation()
                            view.overlays.add(myLocationOverlay)

                            mapCenter?.let {
                                view.controller.animateTo(it)
                                view.controller.setZoom(17.0)
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Text(
                "Nearby Garden Centers", 
                color = DarkGreen, 
                fontSize = 20.sp, 
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(vertical = 12.dp)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filteredCenters) { center ->
                    val dist = if (userLocation != null) calculateDistanceValue(userLocation, center.location) else null
                    val distanceText = if (dist != null) String.format(Locale.getDefault(), "%.1f km away", dist) else "Locating..."
                    
                    GardenCenterCard(
                        center = center, 
                        distanceText = distanceText,
                        onNavigate = {
                            val uri = "google.navigation:q=${center.location.latitude},${center.location.longitude}"
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(uri))
                            intent.setPackage("com.google.android.apps.maps")
                            try {
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                Toast.makeText(context, "Google Maps not found", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onClick = {
                            showMap = true
                            mapCenter = center.location
                            userLocation = center.location
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun GardenCenterCard(center: GardenCenter, distanceText: String, onNavigate: () -> Unit, onClick: () -> Unit) {
    val randomFallback = remember(center.name) {
        listOf(DEFAULT_GARDEN_CENTER_IMAGE, FALLBACK_CENTER_IMAGE_1, FALLBACK_CENTER_IMAGE_2).random()
    }
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            Box(modifier = Modifier.height(180.dp).fillMaxWidth()) {
                val model = center.imageUrls.firstOrNull() ?: randomFallback
                AsyncImage(
                    model = model,
                    contentDescription = center.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    error = rememberAsyncImagePainter(randomFallback)
                )
                Surface(
                    modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
                    color = Color.Black.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        distanceText, 
                        color = White, 
                        fontSize = 12.sp, 
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontWeight = FontWeight.Bold
                    )
                }
                
                IconButton(
                    onClick = onNavigate,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .background(SageGreen, CircleShape)
                        .size(40.dp)
                ) {
                    Icon(Icons.Default.Navigation, contentDescription = "Navigate", tint = White, modifier = Modifier.size(20.dp))
                }
            }
            Column(modifier = Modifier.padding(16.dp)) {
                Text(center.name, color = DarkGreen, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = SageGreen, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Hrvatska", color = Color.Gray, fontSize = 14.sp)
                }
            }
        }
    }
}

private fun calculateDistanceValue(start: GeoPoint?, end: GeoPoint): Double? {
    if (start == null) return null
    val results = FloatArray(1)
    android.location.Location.distanceBetween(start.latitude, start.longitude, end.latitude, end.longitude, results)
    return (results[0] / 1000).toDouble()
}
