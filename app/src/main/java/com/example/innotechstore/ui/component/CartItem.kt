package com.example.innotechstore.ui.component

import java.text.NumberFormat
import java.util.*
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.innotechstore.ui.theme.InnotechStoreTheme
import com.example.innotechstore.ui.theme.poppinsFontFamily
import android.widget.Toast
import com.example.innotechstore.R

// ======================
// 🔢 Format dan parsing (FIXED)
// ======================
fun formatToRupiah(value: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply {
        maximumFractionDigits = 0 // hilangkan desimal
        minimumFractionDigits = 0
    }
    val formatted = format.format(value)
    return formatted.replace("Rp", "Rp ").trim()
}

/**
 * Parse harga dari string ke Double dengan logika:
 * - Hapus semua karakter selain digit, '.' dan ','
 * - Jika ada '.' dan ',' -> asumsikan '.' ribuan, ',' desimal => remove '.' lalu ganti ',' -> '.'
 * - Jika hanya ',' -> ganti ',' -> '.'
 * - Jika hanya '.' -> jika bagian setelah last '.' panjangnya 3 => treat as thousands (remove '.')
 *                          else treat as decimal (keep '.')
 */
private fun cleanPriceValue(price: String): Double {
    // Keep only digits and separators
    var s = price.replace(Regex("[^0-9.,]"), "")

    if (s.isEmpty()) return 0.0

    val hasDot = s.contains('.')
    val hasComma = s.contains(',')

    s = when {
        hasDot && hasComma -> {
            // example: "82.606.160,00" -> remove dots, replace comma with dot -> "82606160.00"
            s.replace(".", "").replace(",", ".")
        }
        hasComma -> {
            // example: "82606160,00" or "82.606.160,00" (dots removed above) -> treat comma as decimal
            s.replace(",", ".")
        }
        hasDot -> {
            // only dots present
            val afterLastDot = s.substringAfterLast('.', "")
            if (afterLastDot.length == 3) {
                // likely thousand separators, remove them
                s.replace(".", "")
            } else {
                // likely decimal separator, keep as-is (e.g., "82606160.00")
                s
            }
        }
        else -> s
    }

    return s.toDoubleOrNull() ?: 0.0
}

// ======================
// 🧩 Data model
// ======================
data class CartItemModel(
    val id: String,
    val imageId: String,
    val productName: String,
    val category: String,
    val price: String,
    var orderCount: Int,
    var isChecked: Boolean = false
)

// ======================
// 🧱 Komponen utama
// ======================
@Composable
fun CartItem(
    modifier: Modifier = Modifier,
    imageId: String,
    productName: String,
    category: String,
    price: String,
    orderCount: Int,
    checkedValue: Boolean = false,
    onQuantityChange: (Int) -> Unit,
    onCheckedChange: (Boolean) -> Unit
) {
    var checked by remember { mutableStateOf(checkedValue) }
    var quantity by remember { mutableIntStateOf(orderCount) }

    val unitPrice = cleanPriceValue(price)
    val totalPrice = unitPrice * quantity

    LaunchedEffect(checkedValue) {
        checked = checkedValue
    }

    Row(
        modifier = modifier
            .padding(vertical = 8.dp, horizontal = 16.dp)
            .height(120.dp)
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Box {
            RoundedCornerCheckbox(
                label = "",
                isChecked = checked,
                onValueChange = {
                    checked = it
                    onCheckedChange(it)
                },
            )
        }
        Spacer(modifier = Modifier.size(8.dp))
        AsyncImage(
            modifier = Modifier
                .size(90.dp)
                .align(Alignment.CenterVertically),
            model = imageId,
            contentDescription = null
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp)
                .weight(1f)
        ) {
            Text(
                text = productName,
                fontFamily = poppinsFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 2
            )
            Text(
                text = category,
                fontFamily = poppinsFontFamily,
                fontSize = 12.sp,
                maxLines = 1,
                color = MaterialTheme.colorScheme.outline
            )
            Spacer(modifier = Modifier.padding(top = 8.dp))
            Text(
                text = formatToRupiah(unitPrice),
                fontFamily = poppinsFontFamily,
                fontWeight = FontWeight.Medium
            )
        }
        ProductCounter(
            modifier = Modifier.align(Alignment.CenterVertically),
            orderCount = orderCount,
            onIncrement = {
                quantity += 1
                onQuantityChange(quantity)
                if (checked) onCheckedChange(checked)
            },
            onDecrement = {
                quantity = (quantity - 1).coerceAtLeast(0)
                onQuantityChange(quantity)
                if (checked) onCheckedChange(checked)
            }
        )
    }
}

// ======================
// ✅ Fungsi Cart Section
// ======================
@Composable
fun CartListSection() {
    val context = LocalContext.current
    var cartItems by remember {
        mutableStateOf(
            listOf(
                CartItemModel("1", "", "Laptop HP Envy", "Electronics", "Rp 12.000.000", 1),
                CartItemModel("2", "", "Logitech MX Master 3S", "Accessories", "Rp 1.500.000", 2),
                CartItemModel("3", "", "Samsung Monitor 27\"", "Electronics", "Rp 3.200.000", 1)
            )
        )
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        cartItems.forEach { item ->
            CartItem(
                imageId = item.imageId,
                productName = item.productName,
                category = item.category,
                price = item.price,
                orderCount = item.orderCount,
                checkedValue = item.isChecked,
                onQuantityChange = { newQty ->
                    cartItems = cartItems.map {
                        if (it.id == item.id) it.copy(orderCount = newQty) else it
                    }
                },
                onCheckedChange = { checked ->
                    cartItems = cartItems.map {
                        if (it.id == item.id) it.copy(isChecked = checked) else it
                    }
                }
            )
        }

        Button(
            onClick = {
                val selected = cartItems.filter { it.isChecked }
                cartItems = cartItems.filter { !it.isChecked }

                Toast.makeText(
                    context,
                    "Checkout berhasil untuk ${selected.size} item!",
                    Toast.LENGTH_SHORT
                ).show()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text("Checkout", color = Color.White, fontFamily = poppinsFontFamily)
        }
    }
}

// ======================
// 🔲 Checkbox
// ======================
@Composable
fun RoundedCornerCheckbox(
    label: String,
    isChecked: Boolean,
    modifier: Modifier = Modifier,
    size: Float = 20f,
    checkedColor: Color = MaterialTheme.colorScheme.primary,
    uncheckedColor: Color = MaterialTheme.colorScheme.background,
    onValueChange: (Boolean) -> Unit
) {
    val checkboxColor: Color by animateColorAsState(
        if (isChecked) checkedColor else uncheckedColor,
        label = ""
    )
    val density = LocalDensity.current
    val duration = 200

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.toggleable(value = isChecked, role = Role.Checkbox, onValueChange = onValueChange)
    ) {
        Box(
            modifier = Modifier
                .size(size.dp)
                .background(color = checkboxColor, shape = RoundedCornerShape(4.dp))
                .border(
                    width = 1.5.dp,
                    color = if (isChecked) checkedColor else MaterialTheme.colorScheme.outline,
                    shape = RoundedCornerShape(4.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.animation.AnimatedVisibility(
                visible = isChecked,
                enter = slideInHorizontally(animationSpec = tween(duration)) {
                    with(density) { (size * -0.5).dp.roundToPx() }
                } + expandHorizontally(
                    expandFrom = Alignment.Start,
                    animationSpec = tween(duration)
                ),
                exit = fadeOut()
            ) {
                Icon(Icons.Default.Check, contentDescription = null, tint = uncheckedColor)
            }
        }
        if (label.isNotEmpty()) {
            Text(
                modifier = Modifier.padding(start = 16.dp),
                text = label,
                fontFamily = poppinsFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Light,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Preview(showBackground = true, device = Devices.PIXEL_4_XL)
@Composable
private fun CartSectionPreview() {
    InnotechStoreTheme(dynamicColor = false) {
        CartListSection()
    }
}
