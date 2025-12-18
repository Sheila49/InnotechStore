package com.example.innotechstore.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.innotechstore.R
import com.example.innotechstore.ui.theme.poppinsFontFamily
import com.example.innotechstore.ui.theme.InnotechStoreTheme

@Composable
fun CardPaymentItem(
    modifier: Modifier = Modifier,
    icon: Int,
    name: String,
    isChoose: Boolean,
    onChoose: () -> Unit
) {
    // Tentukan deskripsi berdasarkan nama metode pembayaran
    val description = when (name.lowercase()) {
        "cash on delivery" -> "Bayar langsung kepada kurir saat pesanan tiba."
        "paypal" -> "Gunakan akun PayPal Anda untuk transaksi cepat dan aman."
        "visa" -> "Pembayaran dengan kartu kredit Visa."
        "master card" -> "Gunakan kartu MasterCard Anda untuk membayar."
        "discover" -> "Bayar dengan kartu Discover secara instan."
        else -> "Metode pembayaran virtual account atau kartu digital."
    }

    Card(
        border = BorderStroke(width = 1.dp, color = Color.LightGray),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.background
        ),
        modifier = modifier
            .padding(vertical = 8.dp)
            .fillMaxWidth()
            .clickable { onChoose() }
            .wrapContentHeight()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = name,
                tint = Color.Unspecified,
                modifier = Modifier
                    .size(width = 100.dp, height = 60.dp)
            )

            Spacer(modifier = Modifier.weight(1f))

            Column(
                modifier = Modifier.weight(2f)
            ) {
                Text(
                    text = name,
                    fontFamily = poppinsFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = description,
                    fontFamily = poppinsFontFamily,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            RadioButton(
                selected = isChoose,
                onClick = onChoose
            )
        }
    }
}

@Composable
@Preview(showBackground = true)
private fun CardPaymentItemPreview() {
    InnotechStoreTheme(dynamicColor = false) {
        CardPaymentItem(
            icon = R.drawable.icon_master_card,
            name = "Master Card",
            isChoose = true,
            onChoose = {}
        )
    }
}
