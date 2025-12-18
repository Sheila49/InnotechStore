package com.example.innotechstore.ui.screen.foryou

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.innotechstore.helper.ViewModelFactory
import com.example.innotechstore.ui.common.UiState
import com.example.innotechstore.ui.component.AnimatedShimmerProduct
import com.example.innotechstore.ui.component.ProductCardForYou  // IMPORT BARU
import kotlinx.coroutines.CoroutineScope
import androidx.compose.material3.MaterialTheme
import com.example.innotechstore.ui.theme.poppinsFontFamily

@Composable
fun ForYouScreen(
    navigateToDetail: (Int) -> Unit,
    viewModel: ForYouViewModel = viewModel(
        factory = ViewModelFactory.getInstance(LocalContext.current)
    ),
    snackbarHostState: SnackbarHostState,
    scope: CoroutineScope
) {
    viewModel.uiState.observeAsState(initial = UiState.Loading).value.let { uiState ->
        when (uiState) {
            is UiState.Loading -> {
                viewModel.getAllProducts()
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(275.dp)
                ) {
                    LazyRow {
                        items(4) {
                            AnimatedShimmerProduct()
                        }
                    }
                }
            }

            is UiState.Success -> {
                val forYouProduct = uiState.data.filter { product ->
                    val rate = when (val r = product.rating?.rate) {
                        is Number -> r.toDouble()
                        else -> 0.0
                    }
                    rate in 4.0..5.0
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "For You",
                        fontFamily = poppinsFontFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    )

                    if (forYouProduct.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "Tidak ada produk dengan rating 4–5 stars")
                        }
                    } else {
                        LazyRow(
                            modifier = Modifier.padding(start = 8.dp, bottom = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(forYouProduct.take(6)) { product ->
                                ProductCardForYou(
                                    image = product.image,
                                    title = product.title,
                                    rating = ((product.rating?.rate as? Number)?.toDouble() ?: 0.0).toString(),
                                    category = product.category,
                                    onClick = { navigateToDetail(product.id) }
                                )
                            }
                        }
                    }
                }
            }

            is UiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = uiState.errorMessage)
                }
            }
        }
    }
}