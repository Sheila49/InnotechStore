package com.example.innotechstore.data.repository

import android.annotation.SuppressLint
import android.location.Geocoder
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.innotechstore.data.local.dao.*
import com.example.innotechstore.data.local.entity.*
import com.example.innotechstore.data.remote.retrofit.ApiService
import com.example.innotechstore.model.LoginResponse
import com.example.innotechstore.model.ProductResponseItem
import com.example.innotechstore.model.UserResponse
import com.example.innotechstore.util.SessionPreferences
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

@Suppress("DEPRECATION")
class InnotechStoreRepository private constructor(
    private val apiService: ApiService,
    private val pref: SessionPreferences,
    private val cartDao: CartDao,
    private val favouriteDao: FavouriteDao,
    private val orderDao: OrderDao,
    private val checkoutDao: CheckoutDao,
    private val notificationDao: NotificationDao,
    private val userLocationDao: UserLocationDao,
    private val fusedLocationClient: FusedLocationProviderClient,
    private val geocoder: Geocoder
) {

    // Auth
    fun getSession(): Flow<LoginResponse> = pref.getSession()
    fun getUsername(): Flow<String> = pref.getUsername()

    suspend fun saveLoginData(username: String, token: String) = pref.saveLoginData(username, token)
    suspend fun logout() {
        pref.logout()
        cartDao.deleteAllItems()
        favouriteDao.deleteAllItems()
        orderDao.deleteAllOrders()
        checkoutDao.deleteAllitems()
        notificationDao.deleteAllNotifications()
        userLocationDao.deleteAllItems()
    }

    suspend fun login(username: String, password: String) = apiService.login(username, password)
    suspend fun register(username: String, email: String, password: String) = apiService.register(username, email, password)

    // Notification
    suspend fun addNotification(notification: Notification) = notificationDao.insert(notification)
    fun getAllNotifications(): LiveData<List<Notification>> = notificationDao.getAllNotifications()
    suspend fun markAsRead(notificationId: Int) = notificationDao.markAsRead(notificationId)
    fun getUnReadNotification(): LiveData<Int> = notificationDao.getUnreadNotificationCount()

    // Checkout
    suspend fun addCheckout(checkout: Checkout) = checkoutDao.insert(checkout)
    fun getLatestCheckout(): LiveData<Checkout> = checkoutDao.getLatestCheckout()
    fun getAllCheckout(): LiveData<List<Checkout>> = checkoutDao.getAllCheckouts()
    suspend fun updatePaymentMethodCheckout(checkoutId: Int, paymentMethod: String) =
        checkoutDao.updatePaymentMethod(checkoutId, paymentMethod)

    // User Location
    suspend fun addUsersLocation(userLocation: UserLocation) = userLocationDao.insertUserLocation(userLocation)
    suspend fun deleteUsersLocation(id: Int) = userLocationDao.deleteUserLocation(id)
    fun getAllUsersLocation(): LiveData<List<UserLocation>> = userLocationDao.getAllUserLocations()
    fun getUserLocationById(id: Int): LiveData<UserLocation> = userLocationDao.getUserLocationById(id)

    @SuppressLint("MissingPermission")
    fun getCurrentLocation(): LiveData<LatLng?> {
        val liveData = MutableLiveData<LatLng?>()
        fusedLocationClient.lastLocation.addOnSuccessListener { location ->
            if (location != null) {
                Log.d("Repository", "Location: ${location.latitude}, ${location.longitude}")
                liveData.value = LatLng(location.latitude, location.longitude)
            } else {
                liveData.value = null
            }
        }
        return liveData
    }

    suspend fun getAddressFromLatLng(latLng: LatLng): String = withContext(Dispatchers.IO) {
        val addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1)
        addresses?.firstOrNull()?.getAddressLine(0) ?: "Lokasi tidak diketahui"
    }

    // Order
    fun getLatestOrder(): LiveData<Order> = orderDao.getLatestOrder()
    suspend fun addOrder(order: Order) = orderDao.insert(order)

    // Favourite
    fun isProductFavorited(productId: Int): LiveData<Boolean> = favouriteDao.isProductFavorited(productId)
    suspend fun addToFavourite(favourite: Favourite) = favouriteDao.insert(favourite)
    fun getAllFavourites(): LiveData<List<Favourite>> = favouriteDao.getAllFavourites()
    suspend fun deleteFavouriteById(id: Int) = favouriteDao.deleteById(id)

    // Cart
    suspend fun updateCartById(cartId: Int, quantity: Int) = cartDao.updateQuantity(cartId, quantity)
    suspend fun deleteCartById(cartId: Int) = cartDao.deleteById(cartId)
    fun getAllCartItems(): LiveData<List<Cart>> = cartDao.getAllCart()
    suspend fun addToCart(cart: Cart) {
        val existing = cartDao.getCartItemByProductId(cart.productId)
        if (existing != null) {
            val newQty = existing.productQuantity + cart.productQuantity
            cartDao.updateQuantity(existing.id, newQty)
        } else {
            cartDao.insert(cart)
        }
    }

    // Product API
    suspend fun getAllProducts(limit: Int) = apiService.getAllProduct(limit)
    suspend fun getProductByCategory(category: String, limit: Int) = apiService.getProductByCategory(category, limit)
    suspend fun getSingleProduct(id: Int) = apiService.getSingleProduct(id)
    suspend fun sortProduct(sort: String) = apiService.sortProduct(sort)
    suspend fun searchProduct(query: String): List<ProductResponseItem> {
        val all = apiService.getAllProduct(Int.MAX_VALUE)
        return all.filter { it.title.contains(query, ignoreCase = true) }
    }

    companion object {
        @Volatile private var instance: InnotechStoreRepository? = null

        fun getInstance(
            apiService: ApiService,
            pref: SessionPreferences,
            cartDao: CartDao,
            favouriteDao: FavouriteDao,
            orderDao: OrderDao,
            checkoutDao: CheckoutDao,
            notificationDao: NotificationDao,
            userLocationDao: UserLocationDao,
            fusedLocationClient: FusedLocationProviderClient,
            geocoder: Geocoder
        ) = instance ?: synchronized(this) {
            instance ?: InnotechStoreRepository(
                apiService, pref, cartDao, favouriteDao, orderDao,
                checkoutDao, notificationDao, userLocationDao,
                fusedLocationClient, geocoder
            ).also { instance = it }
        }
    }
}