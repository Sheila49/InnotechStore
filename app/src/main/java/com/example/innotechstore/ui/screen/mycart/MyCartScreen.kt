package com.example.innotechstore.ui.screen.mycart

import java.text.NumberFormat
import java.util.Locale
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.AnimatedVisibility as ComposeAnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Devices
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.innotechstore.R
import com.example.innotechstore.data.local.entity.Cart
import com.example.innotechstore.helper.ViewModelFactory
import com.example.innotechstore.ui.component.CartEmptyAnimation
import com.example.innotechstore.ui.component.CartItem
import com.example.innotechstore.ui.navigation.model.Screen
import com.example.innotechstore.ui.theme.InnotechStoreTheme
import com.example.innotechstore.ui.theme.poppinsFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyCartScreen(
    navHostController: NavHostController,
    viewModel: MyCartViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = ViewModelFactory.getInstance(LocalContext.current)
    )
) {
    val cartItems by viewModel.cartItems.observeAsState(emptyList())
    val totalPrice by viewModel.totalPrice.observeAsState(0.0)
    val selectedCartItems by viewModel.selectedCartItems.observeAsState(emptySet())
    var checkedAllValue by remember { mutableStateOf(false) }
    val isCheckoutEnabled = selectedCartItems.isNotEmpty()

    LaunchedEffect(cartItems.size, selectedCartItems.size) {
        checkedAllValue = cartItems.isNotEmpty() && selectedCartItems.size == cartItems.size
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .statusBarsPadding(),
                title = {
                    Text(
                        text = stringResource(R.string.my_cart),
                        fontFamily = poppinsFontFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "back",
                        modifier = Modifier.clickable {
                            navHostController.navigateUp()
                        }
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
            if (cartItems.isEmpty()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    CartEmptyAnimation(modifier = Modifier.size(100.dp))
                    Text(
                        text = "Cart is empty",
                        fontFamily = poppinsFontFamily,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        text = "C'mon add some items",
                        fontFamily = poppinsFontFamily,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            } else {
                MyCartContent(
                    selectedCartItems = selectedCartItems,
                    state = cartItems,
                    onQuantityChange = { cart, quantity ->
                        viewModel.updateQuantity(cart, quantity)
                    },
                    totalPrice = totalPrice,
                    navController = navHostController,
                    onCheckedChange = { cart, isChecked ->
                        viewModel.updateCheckedItem(cart, isChecked)
                    },
                    checkedAllValue = checkedAllValue,
                    addOrder = {
                        viewModel.createOrderFromSelectedItems()
                        navHostController.navigate(Screen.Checkout.createRoute(-1))
                    },
                    onCheckedAllChange = { isChecked ->
                        cartItems.forEach { item ->
                            viewModel.updateCheckedItem(item, isChecked)
                        }
                    },
                    isCheckoutEnabled = isCheckoutEnabled
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MyCartContent(
    navController: NavController,
    state: List<Cart>,
    onQuantityChange: (Cart, Int) -> Unit,
    modifier: Modifier = Modifier,
    totalPrice: Double,
    selectedCartItems: Set<Cart>,
    checkedAllValue: Boolean,
    onCheckedChange: (Cart, Boolean) -> Unit,
    onCheckedAllChange: (Boolean) -> Unit,
    addOrder: () -> Unit,
    isCheckoutEnabled: Boolean = false
) {
    Column(modifier = modifier.fillMaxSize()) {
        var visible by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { visible = true }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .background(MaterialTheme.colorScheme.background)
        ) {
            items(items = state, key = { it.id }) { cartItem ->
                ComposeAnimatedVisibility(
                    modifier = Modifier.animateItemPlacement(tween(100)),
                    visible = visible,
                    enter = slideInVertically(
                        initialOffsetY = { -it },
                        animationSpec = tween(durationMillis = 300)
                    ) + fadeIn(animationSpec = tween(durationMillis = 300))
                ) {
                    CartItem(
                        imageId = cartItem.productImage,
                        productName = cartItem.productName,
                        category = cartItem.productCategory,
                        price = cartItem.productPrice,
                        orderCount = cartItem.productQuantity,
                        onQuantityChange = { newQuantity ->
                            onQuantityChange(cartItem, newQuantity)
                        },
                        checkedValue = checkedAllValue || cartItem.id in selectedCartItems.map { it.id },
                        modifier = Modifier.clickable {
                            navController.navigate(Screen.DetailProduct.createRoute(cartItem.productId))
                        },
                        onCheckedChange = { isChecked ->
                            onCheckedChange(cartItem, isChecked)
                        }
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(85.dp)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Divider()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                // PASTIKAN FUNGSI INI ADA DI BAWAH
                RoundedCornerCheckbox(
                    label = "Select All",
                    isChecked = checkedAllValue,
                    onValueChange = onCheckedAllChange,
                    modifier = Modifier.padding(end = 8.dp)
                )

                Column(
                    modifier = Modifier
                        .weight(1.5f)
                        .padding(end = 8.dp)
                ) {
                    Text(
                        text = "Total",
                        fontFamily = poppinsFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.outline
                    )

                    // DI BAGIAN TOTAL HARGA (di MyCartContent)
                    val formattedPrice = remember(totalPrice) {
                        val priceAsLong = totalPrice.toLong()  // 826061.60 → 826061
                        val formatted = NumberFormat
                            .getNumberInstance(Locale("in", "ID"))
                            .format(priceAsLong)
                        "Rp $formatted"
                    }

                    Text(
                        text = formattedPrice,
                        fontFamily = poppinsFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.size(8.dp))

                Button(
                    enabled = isCheckoutEnabled,
                    onClick = addOrder,
                    modifier = Modifier
                        .height(48.dp)
                        .width(110.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    ),
                    contentPadding = ButtonDefaults.ContentPadding
                ) {
                    Text(
                        text = stringResource(R.string.checkout),
                        fontFamily = poppinsFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

// PASTIKAN FUNGSI INI ADA DI SINI (DI BAWAH MyCartContent)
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
        modifier = modifier.toggleable(
            value = isChecked,
            role = Role.Checkbox,
            onValueChange = onValueChange
        )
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
                Icon(
                    Icons.Default.Check,
                    contentDescription = null,
                    tint = uncheckedColor
                )
            }
        }

        if (label.isNotEmpty()) {
            Text(
                modifier = Modifier.padding(start = 12.dp),
                text = label,
                fontFamily = poppinsFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Preview(showBackground = true, device = Devices.PIXEL_4_XL)
@Composable
private fun MyCartScreenPreview() {
    InnotechStoreTheme(dynamicColor = false) {
        MyCartContent(
            state = listOf(
                Cart(
                    productId = 1,
                    productName = "Fjallraven - Foldsack No. 1 Backpack, Fits 15 Laptops",
                    productPrice = "82606160.00",
                    productImage = "https://fakestoreapi.com/img/81fPKd-2AYL._AC_SL1500_.jpg",
                    productCategory = "Laptop",
                    productQuantity = 1
                )
            ),
            onQuantityChange = { _, _ -> },
            totalPrice = 82606160.0,
            navController = rememberNavController(),
            onCheckedChange = { _, _ -> },
            addOrder = {},
            onCheckedAllChange = {},
            checkedAllValue = false,
            selectedCartItems = emptySet()
        )
    }
}