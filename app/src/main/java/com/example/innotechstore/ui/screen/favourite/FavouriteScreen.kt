package com.example.innotechstore.ui.screen.favourite

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.innotechstore.R
import com.example.innotechstore.data.local.entity.Favourite
import com.example.innotechstore.helper.ViewModelFactory
import com.example.innotechstore.ui.component.BoxEmptyAnimation
import com.example.innotechstore.ui.component.FavouriteItem
import com.example.innotechstore.ui.navigation.model.Screen
import com.example.innotechstore.ui.theme.InnotechStoreTheme
import com.example.innotechstore.ui.theme.poppinsFontFamily
import java.text.NumberFormat
import java.util.Locale

// FORMAT RUPIAH TANPA .00
private fun formatToRupiah(amount: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale("in", "ID"))
    formatter.minimumFractionDigits = 0
    formatter.maximumFractionDigits = 0
    return "Rp ${formatter.format(amount.toLong())}"
}

// CLEAN HARGA: "82606160.00" → 826061.60
private fun cleanPriceFromString(price: String): Double {
    val clean = price
        .replace("Rp", "", ignoreCase = true)
        .replace(".", "")
        .replace(",", ".")
        .trim()
    val value = clean.toDoubleOrNull() ?: 0.0
    return value / 100.0  // INI YANG PENTING!
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavouriteScreen(
    navController: NavController,
    viewModel: FavouriteViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = ViewModelFactory.getInstance(LocalContext.current)
    )
) {
    val favouriteItems by viewModel.allFavorites.observeAsState(emptyList())

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CenterAlignedTopAppBar(
                modifier = Modifier.padding(horizontal = 16.dp).statusBarsPadding(),
                title = {
                    Text(
                        text = stringResource(R.string.favourite),
                        fontFamily = poppinsFontFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .fillMaxSize()
        ) {
            if (favouriteItems.isEmpty()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    BoxEmptyAnimation(modifier = Modifier.size(200.dp))
                    Text(
                        text = "You don't have any favourite items",
                        fontFamily = poppinsFontFamily,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            } else {
                FavouriteContent(
                    state = favouriteItems,
                    navController = navController
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FavouriteContent(
    modifier: Modifier = Modifier,
    state: List<Favourite>,
    navController: NavController
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { visible = true }

    LazyColumn(modifier = modifier.background(MaterialTheme.colorScheme.background)) {
        items(items = state) { product ->
            AnimatedVisibility(
                modifier = Modifier.animateItemPlacement(tween(100)),
                visible = visible,
                enter = slideInVertically(
                    initialOffsetY = { -it },
                    animationSpec = tween(durationMillis = 300)
                ) + fadeIn(animationSpec = tween(durationMillis = 300))
            ) {
                // CLEAN HARGA SEBELUM DIKIRIM KE FavouriteItem
                val cleanPrice = cleanPriceFromString(product.productPrice)
                val formattedPrice = formatToRupiah(cleanPrice)

                FavouriteItem(
                    imageId = product.productImage,
                    productName = product.productName,
                    category = product.productCategory,
                    price = formattedPrice,  // PAKAI STRING YANG SUDAH BERSIH
                    modifier = Modifier.clickable {
                        navController.navigate(Screen.DetailProduct.createRoute(product.productId))
                    }
                )
            }
        }
    }
}

@Preview(showBackground = true, device = Devices.PIXEL_4_XL, showSystemUi = true)
@Composable
private fun FavouriteScreenPreview() {
    InnotechStoreTheme {
        FavouriteContent(
            state = listOf(
                Favourite(
                    productId = 1,
                    productName = "Fjallraven - Foldsack No. 1 Backpack, Fits 15 Laptops",
                    productPrice = "82606160.00",  // SIMULASI HARGA DARI DB
                    productImage = "https://fakestoreapi.com/img/81fPKd-2AYL._AC_SL1500_.jpg",
                    productCategory = "laptop's clothing",
                    productQuantity = 1
                )
            ),
            navController = rememberNavController()
        )
    }
}