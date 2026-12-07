package com.example.carteira

import android.content.Context


object Carteira {

    val codigos = listOf("BRL", "USD", "EUR", "BTC", "ETH")
    val nomes = listOf("Real (R$)", "Dólar ($)", "Euro (€)", "Bitcoin (BTC)", "Ethereum (ETH)")

    private fun prefs(context: Context) =
        context.getSharedPreferences("carteira", Context.MODE_PRIVATE)


    fun getSaldo(context: Context, codigo: String): Double {
        return prefs(context).getString(codigo, "0")!!.toDouble()
    }


    fun setSaldo(context: Context, codigo: String, valor: Double) {
        prefs(context).edit().putString(codigo, valor.toString()).apply()
    }


    fun formatar(codigo: String, valor: Double): String {
        val casas = if (codigo == "BTC" || codigo == "ETH") 8 else 2
        return String.format("%." + casas + "f", valor)
    }
}
