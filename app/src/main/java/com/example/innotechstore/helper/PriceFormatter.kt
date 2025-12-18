package com.example.innotechstore.helper

import java.text.NumberFormat
import java.util.Locale

object PriceFormatter {

    /**
     * Format harga ke format Rupiah dengan titik sebagai pemisah ribuan
     * Contoh: 8260616.0 -> Rp 8.260.616
     */
    fun formatToRupiah(price: Double): String {
        return try {
            val format = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
            format.format(price)
                .replace("Rp", "Rp")
                .replace(",00", "")
        } catch (e: Exception) {
            "Rp ${price.toLong()}"
        }
    }
}