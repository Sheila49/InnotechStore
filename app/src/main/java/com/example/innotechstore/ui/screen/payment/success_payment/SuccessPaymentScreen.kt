package com.example.innotechstore.ui.screen.payment.success_payment

import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.core.view.drawToBitmap
import androidx.navigation.NavController
import com.example.innotechstore.helper.ViewModelFactory
import com.example.innotechstore.ui.component.SuccessAnimation
import com.example.innotechstore.ui.theme.poppinsFontFamily
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.util.Locale

@Composable
fun SuccessPaymentScreen(
    modifier: Modifier = Modifier,
    navController: NavController,
    viewModel: SuccessPaymentViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = ViewModelFactory.getInstance(
            context = LocalContext.current,
        )
    )
) {
    val latestCheckout by viewModel.latestCheckout.observeAsState()
    val context = LocalContext.current
    val view = LocalView.current

    val rupiahFormat = NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply {
        maximumFractionDigits = 0
    }

    LaunchedEffect(Unit) {
        android.widget.Toast.makeText(
            context,
            "📸 Mengirim bukti pembayaran ke admin...",
            android.widget.Toast.LENGTH_SHORT
        ).show()

        kotlinx.coroutines.delay(1200)

        val bitmap = view.drawToBitmap()
        val file = File(context.cacheDir, "success_payment.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }

        val adminNumber = "6281232900098"
        val message = """
        ✅ Pembayaran Berhasil!
        Nama Penerima: ${latestCheckout?.receiverName ?: "Sheila"}
        Metode Pembayaran: ${latestCheckout?.paymentMethod ?: "Master Card"}
        Total Pembayaran: ${rupiahFormat.format(latestCheckout?.totalPrice ?: 200727320.0)}
        Tanggal: ${latestCheckout?.formattedCheckoutDate ?: "11 Oktober 2025"}

        Hi Admin 👋,
        Aku baru saja membuat pesanan. Bantu aku menyelesaikan pembayaran dengan aman 🙏
        """.trimIndent()

        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                file
            )

            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, message)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                setPackage("com.whatsapp")
                putExtra("jid", "$adminNumber@s.whatsapp.net")
            }

            context.startActivity(sendIntent)

        } catch (e: Exception) {
            e.printStackTrace()
            android.widget.Toast.makeText(
                context,
                "❌ WhatsApp tidak ditemukan di perangkat ini.",
                android.widget.Toast.LENGTH_LONG
            ).show()
        }
    }

    // ✅ Tampilan UI
    Box(
        modifier = modifier
            .fillMaxSize()
            .systemBarsPadding()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .align(Alignment.TopCenter)
        ) {
            SuccessAnimation(modifier = Modifier.size(250.dp))

            // Judul "Pembayaran Berhasil"
            Text(
                modifier = Modifier.offset(y = (-30).dp),
                fontSize = 24.sp,
                text = "Pembayaran Berhasil",
                fontFamily = poppinsFontFamily,
                fontWeight = FontWeight.Medium,
            )

            // 💰 Total Harga (dipusatkan di bawah judul)
            Text(
                text = latestCheckout?.totalPrice?.let {
                    rupiahFormat.format(it)
                } ?: "Rp0",
                fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = poppinsFontFamily,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .align(Alignment.CenterHorizontally)
            )

            // Kupon (jika ada)
            if (latestCheckout?.coupon?.isNotEmpty() == true) {
                val couponText = if (latestCheckout?.coupon == "FREE SHIPPING") {
                    "Kupon GRATIS ONGKIR"
                } else {
                    "Hemat ${latestCheckout?.coupon}"
                }

                Text(
                    text = couponText,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontFamily = poppinsFontFamily,
                    style = TextStyle(
                        shadow = Shadow(
                            color = Color.Gray,
                            offset = Offset(2f, 2f),
                            blurRadius = 4f
                        )
                    ),
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .align(Alignment.CenterHorizontally)
                )
            }

            Divider(
                color = Color(0xFFE3E3E3),
                modifier = Modifier.padding(top = 24.dp, bottom = 16.dp)
            )

            InfoRow("No. Referensi", "12345678910")
            InfoRow("Waktu", latestCheckout?.formattedCheckoutTime ?: "-")
            InfoRow("Pengiriman", latestCheckout?.shippingMethod ?: "-")
            InfoRow("Total Pesanan", latestCheckout?.orderItems?.size.toString())
            InfoRow("Penerima", latestCheckout?.receiverName ?: "-")
            InfoRow("Metode Pembayaran", latestCheckout?.paymentMethod ?: "-")
            InfoRow("Tanggal", latestCheckout?.formattedCheckoutDate ?: "-")
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .padding(bottom = 16.dp)
            .fillMaxWidth()
    ) {
        Text(
            fontFamily = poppinsFontFamily,
            text = label,
            color = MaterialTheme.colorScheme.outline,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            fontFamily = poppinsFontFamily,
        )
    }
}
