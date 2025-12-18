package com.example.innotechstore.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.toColorInt
import coil.compose.AsyncImage
import com.example.innotechstore.R
import com.example.innotechstore.ui.theme.InnotechStoreTheme
import com.example.innotechstore.ui.theme.poppinsFontFamily
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.text.style.TextOverflow


@Composable
fun ProductCard(
    modifier: Modifier = Modifier,
    image: String,
    title: String,
) {
    Column(
        modifier = modifier
            .width(196.dp)
            .padding(16.dp)
            .wrapContentHeight(),
        horizontalAlignment = Alignment.Start
    ) {
        AsyncImage(
            model = image,
            contentDescription = null,
            contentScale = ContentScale.FillHeight,
            modifier = Modifier
                .padding(16.dp)
                .width(196.dp)
                .height(196.dp)
                .clip(RoundedCornerShape(10.dp))
        )
        Text(
            text = title,
            maxLines = 1,
            fontSize = 12.sp,
            fontFamily = poppinsFontFamily,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
fun ProductCard2(
    image: String,
    title: String,
    rating: String = "0.0", // ✅ default biar optional
    price: String,
    category: String,
    modifier: Modifier = Modifier,
    addToCart: () -> Unit = {},
    showCart: Boolean = true,
)
 {
    val ratingState by remember { mutableFloatStateOf(rating.toFloat()) }

    Column(
        modifier = modifier
            .width(160.dp)
            .padding(16.dp)
            .wrapContentHeight(),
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

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (price.startsWith("Rp")) price else "Rp $price",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (price.length > 10) 16.sp else 18.sp,
                    fontFamily = poppinsFontFamily,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // 🔹 Tampilkan ikon cart hanya kalau showCart = true
                if (showCart) {
                    Icon(
                        painter = painterResource(R.drawable.icon_cart_outlined),
                        contentDescription = "Cart",
                        tint = MaterialTheme.colorScheme.background,
                        modifier = Modifier
                            .size(32.dp)
                            .background(
                                color = MaterialTheme.colorScheme.primary,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { addToCart() }
                            .padding(6.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProductCardPreview2() {
    InnotechStoreTheme {
        ProductCard2(
            image = "https://cdn.rri.co.id/berita/1/images/1689391542821-images_(22)/1689391542821-images_(22).jpeg",
            title = "Nasi Padang Nasi Padang",
            rating = "3.5",
            price = "23.22",
            category = "Makanan",
            addToCart = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProductCardPreview() {
    InnotechStoreTheme {
        ProductCard(
            image = "https://cdn.rri.co.id/berita/1/images/1689391542821-images_(22)/1689391542821-images_(22).jpeg",
            title = "Nasi Padang",
        )
    }
}

@Composable
fun RatingBar(
    rating: Float,
    modifier: Modifier = Modifier,
    starCount: Int = 5,
    filledStarColor: Color = Color("#FFB000".toColorInt()),
    unfilledStarColor: Color = MaterialTheme.colorScheme.outline,
) {
    Row(modifier = modifier) {
        for (i in 1..starCount) {
            val starFraction = rating - i + 1
            val iconTint = when {
                starFraction >= 1 -> filledStarColor
                else -> unfilledStarColor
            }
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier
                    .size(15.dp)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RatingBarPreview() {
    val rating by remember { mutableFloatStateOf(3.5f) }

    RatingBar(
        rating = rating,
    )
}
