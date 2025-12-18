package com.example.innotechstore.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import coil.compose.AsyncImage
import com.example.innotechstore.R
import com.example.innotechstore.ui.theme.poppinsFontFamily

@Composable
fun ProductCardForYou(
    image: String,
    title: String,
    rating: String,
    category: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val ratingState by remember { mutableFloatStateOf(rating.toFloatOrNull() ?: 0f) }

    Column(
        modifier = modifier
            .width(160.dp)
            .padding(16.dp)
            .wrapContentHeight()
            .clickable { onClick() },
        horizontalAlignment = Alignment.Start
    ) {
        AsyncImage(
            model = image,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .padding(8.dp)
                .width(160.dp)
                .height(160.dp)
                .clip(RoundedCornerShape(10.dp))
        )

        Column {
            Text(
                text = category,
                color = MaterialTheme.colorScheme.outline,
                fontSize = 14.sp,
                fontFamily = poppinsFontFamily
            )
            Text(
                text = title,
                maxLines = 1,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                fontFamily = poppinsFontFamily
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "$rating/5",
                    color = MaterialTheme.colorScheme.outline,
                    fontSize = 14.sp,
                    fontFamily = poppinsFontFamily
                )
                Spacer(modifier = Modifier.width(4.dp))
                RatingBar(rating = ratingState)
            }

            // HARGA DIHILANGKAN TOTAL!
            // Bisa diganti "Lihat Harga" kalau mau
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Lihat Harga",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.primary,
                fontFamily = poppinsFontFamily
            )
        }
    }
}