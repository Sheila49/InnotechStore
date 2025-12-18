package com.example.innotechstore.ui.screen.mycart

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.innotechstore.data.local.entity.Cart
import com.example.innotechstore.data.local.entity.Order
import com.example.innotechstore.data.repository.InnotechStoreRepository
import kotlinx.coroutines.launch

class MyCartViewModel(
    private val repository: InnotechStoreRepository
) : ViewModel() {

    val cartItems: LiveData<List<Cart>> = repository.getAllCartItems()
    private val _selectedCartItems = MutableLiveData<Set<Cart>>(emptySet())
    val selectedCartItems: LiveData<Set<Cart>> = _selectedCartItems

    val totalPrice: LiveData<Double> = _selectedCartItems.map { items ->
        items.sumOf { cart ->
            cleanPriceValue(cart.productPrice) * cart.productQuantity
        }
    }

    fun updateQuantity(cart: Cart, quantity: Int) {
        viewModelScope.launch {
            if (quantity > 0) {
                repository.updateCartById(cart.id, quantity)
            } else {
                repository.deleteCartById(cart.id)
            }

            val currentItems = _selectedCartItems.value.orEmpty().toMutableSet()
            if (currentItems.contains(cart)) {
                val updatedCart = cart.copy(productQuantity = quantity)
                currentItems.remove(cart)
                if (quantity > 0) currentItems.add(updatedCart)
                _selectedCartItems.value = currentItems
            }
        }
    }

    fun createOrderFromSelectedItems() {
        val selectedItems = _selectedCartItems.value.orEmpty()
        if (selectedItems.isNotEmpty()) {
            val totalPrice = selectedItems.sumOf {
                cleanPriceValue(it.productPrice) * it.productQuantity
            }

            val order = Order(
                totalPrice = totalPrice,
                items = selectedItems.toList()
            )

            viewModelScope.launch {
                repository.addOrder(order)
                _selectedCartItems.value = emptySet()
            }
        }
    }

    fun updateCheckedItem(cart: Cart, isChecked: Boolean) {
        val currentItems = _selectedCartItems.value.orEmpty().toMutableSet()
        if (isChecked) {
            currentItems.add(cart)
        } else {
            currentItems.remove(cart)
        }
        _selectedCartItems.value = currentItems
    }

    // PERBAIKAN UTAMA: BAGI 100
    private fun cleanPriceValue(price: String): Double {
        val clean = price
            .replace("Rp", "", ignoreCase = true)
            .replace(".", "")
            .replace(",", ".")
            .trim()
        val value = clean.toDoubleOrNull() ?: 0.0
        return value / 100.0  // 82606160.00 → 826061.60
    }
}