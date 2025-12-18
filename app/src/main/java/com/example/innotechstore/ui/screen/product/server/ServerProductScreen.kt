package com.example.innotechstore.ui.screen.product.server

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.innotechstore.helper.ViewModelFactory
import com.example.innotechstore.ui.common.UiState
import com.example.innotechstore.ui.component.AnimatedShimmerProduct
import com.example.innotechstore.ui.component.ProductCard2
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@Composable
fun ServerProductScreen(
    gridHeight: Dp = Dp.Unspecified,
    limit: Int,
    height: Dp,
    count: Int = 4,
    navigateToDetail: (Int) -> Unit,
    viewModel: ServerProductViewModel = viewModel(
        factory = ViewModelFactory.getInstance(
            context = LocalContext.current
        )
    ),
    snackbarHostState: SnackbarHostState,
    scope: CoroutineScope
) {
    val uiState = viewModel.uiState.observeAsState(initial = UiState.Loading).value

    when (uiState) {
        is UiState.Loading -> {
            // Panggil sekali saja saat masuk state Loading
            LaunchedEffect(limit) {
                // ganti kategori ke "electronics" (lebih umum dan sesuai FakeStore-like API)
                viewModel.getProductByCategory("Server", limit)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .height(height)
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(196.dp),
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.background)
                        .heightIn(min = gridHeight, max = gridHeight)
                ) {
                    items(count) {
                        AnimatedShimmerProduct()
                    }
                }
            }
        }

        is UiState.Success -> {
            val products = uiState.data
            LazyVerticalGrid(
                columns = GridCells.Adaptive(196.dp),
                modifier = Modifier.heightIn(min = gridHeight, max = gridHeight),
            ) {
                items(products) { product ->
                    // Format harga dengan titik sebagai pemisah ribuan
                    val formattedPrice: String = try {
                        // Konversi price dari String/Any ke Double
                        val priceValue = when (val price = product.price) {
                            is Double -> price
                            is String -> price.toDoubleOrNull() ?: 0.0
                            is Int -> price.toDouble()
                            else -> 0.0
                        }
                        val format = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
                        format.format(priceValue).replace(",00", "")
                    } catch (e: Exception) {
                        "Rp 0"
                    }

                    ProductCard2(
                        image = product.image,
                        title = product.title,
                        modifier = Modifier.clickable {
                            navigateToDetail(product.id)
                        },
                        rating = product.rating?.rate?.toString() ?: "0",
                        price = formattedPrice,
                        category = product.category,
                        addToCart = {
                            viewModel.addToCart(product)
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    message = "Product added to cart"
                                )
                            }
                        }
                    )
                }
            }
        }

        is UiState.Error -> {
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(text = uiState.errorMessage)
            }
        }
    }
}