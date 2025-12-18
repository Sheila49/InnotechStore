package com.example.innotechstore.ui.screen.checkout

import java.text.NumberFormat
import java.util.Locale
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.example.innotechstore.R
import com.example.innotechstore.data.local.DataDummy
import com.example.innotechstore.data.local.entity.Cart
import com.example.innotechstore.data.local.entity.Order
import com.example.innotechstore.data.local.entity.UserLocation
import com.example.innotechstore.helper.ViewModelFactory
import com.example.innotechstore.model.Coupon
import com.example.innotechstore.model.Shipping
import com.example.innotechstore.ui.component.AddressItemScreen
import com.example.innotechstore.ui.component.CouponInactiveSelected
import com.example.innotechstore.ui.component.CouponItem
import com.example.innotechstore.ui.component.CouponItemSelected
import com.example.innotechstore.ui.component.ShippingItem
import com.example.innotechstore.ui.navigation.model.Screen
import com.example.innotechstore.ui.theme.InnotechStoreTheme
import com.example.innotechstore.ui.theme.poppinsFontFamily

// FORMAT RUPIAH TANPA .00
fun formatToRupiah(amount: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale("in", "ID"))
    formatter.minimumFractionDigits = 0
    formatter.maximumFractionDigits = 0
    return "Rp ${formatter.format(amount.toLong())}"
}

// CLEAN HARGA DARI STRING "82606160.00" → 826061.60
private fun cleanPriceFromString(price: String): Double {
    val clean = price
        .replace("Rp", "", ignoreCase = true)
        .replace(".", "")
        .replace(",", ".")
        .trim()
    val value = clean.toDoubleOrNull() ?: 0.0
    return value / 100.0
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    navController: NavController,
    viewModel: CheckoutViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = ViewModelFactory.getInstance(LocalContext.current)
    ),
    selectedLocationId: Int
) {
    val latestOrder by viewModel.orderItems.observeAsState()
    var showDialog by remember { mutableStateOf(false) }
    var isSheetShippingOpen by remember { mutableStateOf(false) }
    var isSheetCouponOpen by remember { mutableStateOf(false) }
    val selectedLocation by viewModel.getUserLocationById(selectedLocationId).observeAsState()
    val shippingItem = DataDummy.dummyShipping
    val couponItem = DataDummy.dummyCoupon
    val selectedCouponId by viewModel.selectedCouponId.observeAsState()
    val selectedShippingId by viewModel.selectedShippingId.observeAsState()
    val isButtonEnabled = (selectedLocationId != -1 && selectedShippingId != null)

    val subTotal = latestOrder?.totalPrice ?: 0.0
    // shipping tidak punya price => kita tidak gunakan shipping cost untuk perhitungan
    val selectedCoupon = selectedCouponId?.let { couponItem[it] }
    val finalPrice = calculateFinalPrice(subTotal, selectedCoupon)

    if (isSheetShippingOpen) {
        BottomSheetShipping(
            onDismiss = { isSheetShippingOpen = false },
            state = shippingItem,
            selectedShippingId = selectedShippingId,
            onChoose = { viewModel.selectShipping(it) },
            onConfirmationShipping = { isSheetShippingOpen = false }
        )
    }

    if (isSheetCouponOpen) {
        BottomSheetCoupon(
            onDismiss = { isSheetCouponOpen = false },
            state = couponItem,
            selectedCouponId = selectedCouponId,
            onChoose = { viewModel.selectCoupon(it) },
            onConfirmationCoupon = { isSheetCouponOpen = false }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .statusBarsPadding(),
                title = {
                    Text(
                        text = stringResource(R.string.checkout),
                        fontFamily = poppinsFontFamily,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "back",
                        modifier = Modifier.clickable { navController.navigateUp() }
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        CheckoutContent(
            modifier = Modifier.padding(innerPadding),
            onEditAddress = { navController.navigate(Screen.Address.route) },
            state = latestOrder,
            onShowDialog = { showDialog = true },
            onChooseShipping = { isSheetShippingOpen = true },
            selectedLocation = selectedLocation ?: UserLocation(0, "", ""),
            selectedLocationId = selectedLocationId,
            selectedShippingId = selectedShippingId,
            shippingItem = shippingItem,
            onChooseCoupon = { isSheetCouponOpen = true },
            selectedCouponId = selectedCouponId,
            couponItem = couponItem,
            isButtonEnabled = isButtonEnabled,
            finalPrice = finalPrice,
            onChoosePayment = {
                if (selectedLocationId != -1 && selectedShippingId != null) {
                    viewModel.addNotification(
                        message = "Your order has been placed",
                        notificationType = "Shopping",
                        firstProductName = latestOrder?.items?.firstOrNull()?.productName ?: "",
                        quantityCheckout = latestOrder?.items?.size ?: 0,
                        firstProductImage = latestOrder?.items?.firstOrNull()?.productImage ?: ""
                    )

                    val shippingMethodName = shippingItem[selectedShippingId!!].name
                    val shippingDescription = shippingItem[selectedShippingId!!].description

                    if (selectedCouponId != null) {
                        viewModel.addToCheckout(
                            receiverName = selectedLocation?.name ?: "",
                            receiverAddress = selectedLocation?.address ?: "",
                            orderItems = latestOrder?.items ?: emptyList(),
                            shippingMethod = shippingMethodName,
                            shippingCost = 0.0, // shipping gratis / tidak ada price di model
                            shippingDescription = shippingDescription,
                            paymentMethod = "Cash On Delivery",
                            coupon = couponItem[selectedCouponId!!].discountedPrice,
                            totalPrice = finalPrice
                        )
                    } else {
                        viewModel.addToCheckout(
                            receiverName = selectedLocation?.name ?: "",
                            receiverAddress = selectedLocation?.address ?: "",
                            orderItems = latestOrder?.items ?: emptyList(),
                            shippingMethod = shippingMethodName,
                            shippingCost = 0.0, // shipping gratis / tidak ada price di model
                            shippingDescription = shippingDescription,
                            paymentMethod = "Cash On Delivery",
                            totalPrice = finalPrice
                        )
                    }
                    navController.navigate(Screen.Payment.route)
                }
            }
        )

        if (showDialog) {
            CartItemDialog(
                items = latestOrder?.items ?: emptyList(),
                onDismiss = { showDialog = false }
            )
        }
    }
}

@Composable
fun CheckoutContent(
    modifier: Modifier = Modifier,
    onEditAddress: () -> Unit,
    state: Order?,
    selectedLocationId: Int?,
    selectedLocation: UserLocation,
    onShowDialog: () -> Unit,
    onChooseShipping: () -> Unit,
    onChooseCoupon: () -> Unit,
    selectedShippingId: Int?,
    shippingItem: List<Shipping>,
    selectedCouponId: Int?,
    couponItem: List<Coupon>,
    isButtonEnabled: Boolean = false,
    onChoosePayment: () -> Unit,
    finalPrice: Double,
) {
    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .weight(1f)
        ) {
            // Address
            if (selectedLocationId == -1) {
                Card(
                    border = BorderStroke(1.dp, Color.LightGray),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .fillMaxWidth()
                        .clickable { onEditAddress() }
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            modifier = Modifier.padding(16.dp).align(Alignment.Center),
                            text = "Choose Address",
                            fontSize = 14.sp,
                            fontFamily = poppinsFontFamily,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            } else {
                Card(
                    border = BorderStroke(1.dp, Color.LightGray),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                    modifier = Modifier
                        .padding(bottom = 16.dp)
                        .fillMaxWidth()
                        .clickable { onEditAddress() }
                        .height(125.dp)
                ) {
                    AddressItemScreen(name = selectedLocation.name, address = selectedLocation.address)
                }
            }

            // Cart Item Mini (tampilkan item pertama)
            state?.items?.firstOrNull()?.let { item ->
                val cleanPrice = cleanPriceFromString(item.productPrice)
                CartItemMini(
                    productName = item.productName,
                    imageId = item.productImage,
                    price = cleanPrice,
                    orderCount = item.productQuantity,
                    totalOrder = state.items.size,
                    onDetailOrder = onShowDialog
                )
            }

            // Shipping (sheet)
            if (selectedShippingId == null) {
                Card(
                    border = BorderStroke(1.dp, Color.LightGray),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .fillMaxWidth()
                        .clickable { onChooseShipping() }
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Choose Shipping",
                            fontSize = 14.sp,
                            fontFamily = poppinsFontFamily,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = "Edit", fontSize = 14.sp, fontFamily = poppinsFontFamily)
                            Spacer(modifier = Modifier.size(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                                contentDescription = "",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            } else {
                val shipping = shippingItem[selectedShippingId]
                Card(
                    border = BorderStroke(1.dp, Color.LightGray),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .fillMaxWidth()
                        .clickable { onChooseShipping() }
                ) {
                    // ShippingItem sekarang tanpa price parameter
                    ShippingItem(
                        isChoose = true,
                        onChoose = { onChooseShipping() },
                        name = shipping.name,
                        description = shipping.description
                    )
                }
            }

            // Coupon
            if (selectedCouponId == null) {
                CouponInactiveSelected(modifier = Modifier.clickable { onChooseCoupon() })
            } else {
                val coupon = couponItem[selectedCouponId]
                CouponItemSelected(
                    modifier = Modifier.padding(top = 8.dp).clickable { onChooseCoupon() },
                    discountTittle = coupon.discountedPrice
                )
            }
        }

        // Payment Summary (URUTAN: Sub-total, Final Price, Shipping (nama ekspedisi))
        Box(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Payment Summary", fontFamily = poppinsFontFamily, fontWeight = FontWeight.SemiBold)

                // 1. Sub-total
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Sub-total",
                        modifier = Modifier.weight(1f),
                        fontFamily = poppinsFontFamily,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Text(
                        formatToRupiah(state?.totalPrice ?: 0.0),
                        fontFamily = poppinsFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 2. Final Price (apply coupon discount if any)
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Final Price",
                        modifier = Modifier.weight(1f),
                        fontFamily = poppinsFontFamily,
                        color = MaterialTheme.colorScheme.outline
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // jika ada coupon, tampilkan harga sebelum diskon ter-coret
                        if (selectedCouponId != null) {
                            Text(
                                text = formatToRupiah(state?.totalPrice ?: 0.0),
                                fontFamily = poppinsFontFamily,
                                textDecoration = TextDecoration.LineThrough,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(
                            formatToRupiah(finalPrice),
                            fontFamily = poppinsFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 3. Shipping (tampilkan nama ekspedisi, bukan nominal)
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Shipping",
                        modifier = Modifier.weight(1f),
                        fontFamily = poppinsFontFamily,
                        color = MaterialTheme.colorScheme.outline
                    )
                    val shippingName = selectedShippingId?.let { shippingItem[it].name } ?: "-"
                    Text(
                        shippingName,
                        fontFamily = poppinsFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Divider(modifier = Modifier.padding(vertical = 8.dp))

                Button(
                    enabled = isButtonEnabled,
                    modifier = Modifier
                        .padding(top = 8.dp, bottom = 8.dp)
                        .height(55.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    onClick = onChoosePayment,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Choose Payment", fontFamily = poppinsFontFamily, fontSize = 16.sp, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun CartItemDialog(
    items: List<Cart>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        modifier = Modifier.wrapContentHeight(),
        shape = RoundedCornerShape(10.dp),
        containerColor = MaterialTheme.colorScheme.background,
        onDismissRequest = onDismiss,
        title = {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Your Order", fontFamily = poppinsFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        },
        text = {
            LazyColumn(modifier = Modifier.height(364.dp)) {
                itemsIndexed(items) { _, cartItem ->
                    val cleanPrice = cleanPriceFromString(cartItem.productPrice)
                    CartItemMini(
                        productName = cartItem.productName,
                        price = cleanPrice,
                        orderCount = cartItem.productQuantity,
                        imageId = cartItem.productImage,
                        totalOrder = 0,
                        onDetailOrder = {}
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("OK", fontFamily = poppinsFontFamily, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

@Composable
fun CartItemMini(
    productName: String,
    price: Double,
    orderCount: Int,
    imageId: String,
    totalOrder: Int,
    onDetailOrder: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { onDetailOrder() },
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, Color.LightGray),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background)
    ) {
        Row(modifier = Modifier.padding(12.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = rememberAsyncImagePainter(model = imageId),
                contentDescription = null,
                modifier = Modifier.size(60.dp).background(Color(0xFFF5F5F5), RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(productName, fontFamily = poppinsFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(4.dp))
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Qty: $orderCount", fontSize = 12.sp, color = Color.Gray, fontFamily = poppinsFontFamily)
                    Text(formatToRupiah(price * orderCount), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary, fontFamily = poppinsFontFamily, textAlign = TextAlign.End)
                }
                if (totalOrder > 1) {
                    Text("+${totalOrder - 1} more", fontSize = 12.sp, color = Color.Gray, fontFamily = poppinsFontFamily, modifier = Modifier.padding(top = 2.dp))
                }
            }
        }
    }
}

// BottomSheet Coupon (tidak diubah secara logika)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheetCoupon(
    onDismiss: () -> Unit,
    state: List<Coupon>,
    selectedCouponId: Int?,
    onChoose: (Int) -> Unit,
    onConfirmationCoupon: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.background) {
        BottomSheetCouponContent(
            modifier = Modifier.navigationBarsPadding().wrapContentHeight(),
            state = state,
            selectedCouponId = selectedCouponId,
            onChoose = onChoose,
            onConfirmationCoupon = onConfirmationCoupon
        )
    }
}

@Composable
fun BottomSheetCouponContent(
    modifier: Modifier = Modifier,
    state: List<Coupon>,
    selectedCouponId: Int?,
    onChoose: (Int) -> Unit,
    onConfirmationCoupon: () -> Unit
) {
    var tempId by rememberSaveable { mutableStateOf(selectedCouponId) }
    Box(modifier = modifier.background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp).align(Alignment.BottomCenter)) {
            LazyColumn {
                itemsIndexed(state) { index, coupon ->
                    CouponItem(
                        isChoose = tempId == index,
                        onChoose = { tempId = index },
                        discount = coupon.discountedPrice,
                        description = coupon.description,
                        color1 = coupon.color1,
                        color2 = coupon.color2,
                        expiredDate = coupon.expiredDate
                    )
                }
            }
            Button(
                modifier = Modifier.padding(top = 8.dp).height(55.dp).fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                onClick = { onChoose(tempId!!); onConfirmationCoupon() },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Confirmation", fontFamily = poppinsFontFamily, fontSize = 14.sp, color = Color.White)
            }
        }
    }
}

// BottomSheet Shipping (updated: ShippingItem without price)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheetShipping(
    onDismiss: () -> Unit,
    state: List<Shipping>,
    selectedShippingId: Int?,
    onChoose: (Int) -> Unit,
    onConfirmationShipping: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.background) {
        BottomSheetShippingContent(
            modifier = Modifier.navigationBarsPadding().wrapContentHeight(),
            state = state,
            selectedShippingId = selectedShippingId,
            onChoose = onChoose,
            onConfirmationShipping = onConfirmationShipping
        )
    }
}

@Composable
fun BottomSheetShippingContent(
    modifier: Modifier = Modifier,
    state: List<Shipping>,
    selectedShippingId: Int?,
    onChoose: (Int) -> Unit,
    onConfirmationShipping: () -> Unit
) {
    var tempId by rememberSaveable { mutableStateOf(selectedShippingId) }
    Box(modifier = modifier.background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp).align(Alignment.BottomCenter)) {
            LazyColumn {
                itemsIndexed(state) { index, shipping ->
                    ShippingItem(
                        isChoose = tempId == index,
                        onChoose = { tempId = index },
                        name = shipping.name,
                        description = shipping.description
                    )
                }
            }
            Button(
                modifier = Modifier.height(55.dp).fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                onClick = { onChoose(tempId!!); onConfirmationShipping() },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Confirmation", fontFamily = poppinsFontFamily, fontSize = 14.sp, color = Color.White)
            }
        }
    }
}

// calculateFinalPrice: shipping tidak diperhitungkan karena free/no price in model
fun calculateFinalPrice(subTotal: Double, coupon: Coupon?): Double {
    var final = subTotal
    coupon?.discountedPrice?.let { discount ->
        if (discount.endsWith("%")) {
            val percent = discount.replace("%", "").toDoubleOrNull() ?: 0.0
            final -= (final * (percent / 100))
        }
    }
    return final
}

@Preview(showBackground = true)
@Composable
private fun CheckoutContentPreview() {
    InnotechStoreTheme(dynamicColor = false) {
        CheckoutContent(
            onEditAddress = {},
            onShowDialog = {},
            onChooseShipping = {},
            selectedLocation = UserLocation(0, "", ""),
            selectedLocationId = -1,
            selectedShippingId = 2,
            shippingItem = DataDummy.dummyShipping,
            onChooseCoupon = {},
            selectedCouponId = 2,
            couponItem = DataDummy.dummyCoupon,
            onChoosePayment = {},
            finalPrice = 0.0,
            state = null,
            isButtonEnabled = false
        )
    }
}
