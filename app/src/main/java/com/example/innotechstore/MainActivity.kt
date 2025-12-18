package com.example.innotechstore

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.innotechstore.ui.theme.InnotechStoreTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
            )
        )

        // ✅ Handle data deep link pertama kali (kalau app dibuka dari Maps)
        handleIncomingIntent(intent)

        setContent {
            InnotechStoreTheme(dynamicColor = false) {
                val navController = rememberNavController()
                RootNavigationGraph(navController = navController)
            }
        }
    }

    // ✅ versi benar override-nya, tanpa tanda tanya
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingIntent(intent)
    }

    // ✅ fungsi untuk ambil data dari Google Maps deep link
    private fun handleIncomingIntent(intent: Intent?) {
        val data: Uri? = intent?.data
        if (data != null) {
            val lat = data.getQueryParameter("lat")
            val lng = data.getQueryParameter("lng")
            val address = data.getQueryParameter("address")

            Log.d("MapReturn", "Lat: $lat, Lng: $lng, Address: $address")

            // TODO: kirim data ini ke ViewModel / DataStore agar bisa dipakai di AddAddressScreen
            SelectedLocationHolder.lat = lat
            SelectedLocationHolder.lng = lng
            SelectedLocationHolder.address = address
        }
    }
}

// ✅ Temporary holder (bisa kamu ganti pakai ViewModel / DataStore)
object SelectedLocationHolder {
    var lat: String? = null
    var lng: String? = null
    var address: String? = null
}
