package com.example.innotechstore.ui.screen.address.add_address

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.livedata.observeAsState
import androidx.navigation.NavController
import android.preference.PreferenceManager
import com.example.innotechstore.helper.DialogHelper
import com.example.innotechstore.helper.ViewModelFactory
import com.example.innotechstore.ui.navigation.model.Screen
import com.example.innotechstore.ui.theme.poppinsFontFamily
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

@Composable
fun AddAddressScreen(
    navController: NavController,
    viewModel: AddAddressViewModel = viewModel(
        factory = ViewModelFactory.getInstance(LocalContext.current)
    )
) {
    val context = LocalContext.current
    var recipientName by remember { mutableStateOf("") }
    var selectedPoint by remember { mutableStateOf(GeoPoint(-6.200000, 106.816666)) }
    var addressName by remember { mutableStateOf("Geser peta untuk memilih lokasi") }
    var isSatellite by remember { mutableStateOf(false) }

    // Inisialisasi OSMDroid
    LaunchedEffect(Unit) {
        Configuration.getInstance().apply {
            load(context, PreferenceManager.getDefaultSharedPreferences(context))
            userAgentValue = context.packageName
        }
    }

    // Izin lokasi
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                MapView(ctx).apply {
                    setTileSource(if (isSatellite) TileSourceFactory.USGS_SAT else TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    controller.setZoom(16.0)
                    controller.setCenter(selectedPoint)

                    // Titik biru lokasi saya
                    val myLocation = MyLocationNewOverlay(GpsMyLocationProvider(ctx), this)
                    myLocation.enableMyLocation()
                    overlays.add(myLocation)

                    // Marker tengah (tetap di tengah layar)
                    val marker = Marker(this).apply {
                        position = selectedPoint
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    }
                    overlays.add(marker)

                    // PENTING: GESER LELUASA + KLIK BARU PINDAH MARKER!
                    // Ganti seluruh setOnTouchListener jadi ini:
                    setOnTouchListener { v, event ->
                        when (event.action) {
                            android.view.MotionEvent.ACTION_DOWN -> {
                                v.parent.requestDisallowInterceptTouchEvent(true)
                            }
                            android.view.MotionEvent.ACTION_UP -> {
                                // Cara paling stabil: ambil titik tengah layar langsung dari projection
                                val centerGeoPoint = projection.fromPixels(width / 2, height / 2) as GeoPoint
                                selectedPoint = centerGeoPoint
                                marker.position = centerGeoPoint
                                viewModel.getInitialLocationNameOsmand(centerGeoPoint.latitude, centerGeoPoint.longitude)
                                v.performClick()
                            }
                        }
                        false
                    }
                }
            },
            update = { mapView ->
                // Update marker saat peta digeser (tetap di tengah)
                mapView.overlays.filterIsInstance<Marker>().firstOrNull()?.position = selectedPoint
                mapView.setTileSource(if (isSatellite) TileSourceFactory.USGS_SAT else TileSourceFactory.MAPNIK)
                mapView.invalidate()
            }
        )

        // === TOMBOL-TOMBOL DI ATAS (RAPI, NGGAK NUMPUK LAGI!) ===
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            // Tombol kembali
            FloatingActionButton(
                onClick = { navController.navigateUp() },
                containerColor = Color.White,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.Black)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Tombol My Location
            FloatingActionButton(
                onClick = { Toast.makeText(context, "Fitur segera hadir!", Toast.LENGTH_SHORT).show() },
                containerColor = Color.White,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.Default.MyLocation, contentDescription = "My Location", tint = Color.Black)
            }
        }

        // Tombol Satelit (di kanan atas, nggak numpuk lagi!)
        FloatingActionButton(
            onClick = { isSatellite = !isSatellite },
            containerColor = Color.White,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 80.dp, end = 16.dp)
                .size(56.dp)
        ) {
            Text(
                text = if (isSatellite) "Peta" else "Satelit",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }

        // Pin tengah layar (tetap di tengah, nggak ikut geser)
        Icon(
            imageVector = Icons.Default.LocationOn,
            contentDescription = "Pin tengah",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .size(50.dp)
                .align(Alignment.Center)
        )

        // Card bawah (tetap sama, cantik)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(16.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Nama Penerima", fontFamily = poppinsFontFamily, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = recipientName,
                    onValueChange = { recipientName = it },
                    placeholder = { Text("Masukkan nama penerima") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(Modifier.height(16.dp))
                Text("Alamat Lengkap", fontFamily = poppinsFontFamily, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Text(addressName, color = Color.Gray, fontSize = 14.sp, fontFamily = poppinsFontFamily)

                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = {
                        if (recipientName.isBlank()) {
                            Toast.makeText(context, "Isi nama dulu ya!", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        viewModel.addUsersLocation(recipientName, addressName)
                        DialogHelper.showDialogSuccess(context, "Sukses!", "Alamat tersimpan", "OK") {
                            navController.navigate(Screen.Address.route) {
                                popUpTo(Screen.Address.route) { inclusive = true }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(55.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Simpan Alamat", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // Update alamat saat marker berubah
    val locationName by viewModel.locationName.observeAsState("Geser peta untuk memilih lokasi")
    LaunchedEffect(locationName) {
        if (locationName.isNotBlank()) {
            addressName = locationName
        }
    }
}