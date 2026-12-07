package com.example.carteira

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class ConverterActivity : AppCompatActivity() {

    private lateinit var spnOrigem: Spinner
    private lateinit var spnDestino: Spinner
    private lateinit var edtValor: EditText
    private lateinit var btnConverter: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var txtResultado: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_converter)

        spnOrigem = findViewById(R.id.spnOrigem)
        spnDestino = findViewById(R.id.spnDestino)
        edtValor = findViewById(R.id.edtValorConverter)
        btnConverter = findViewById(R.id.btnConverterMoeda)
        progressBar = findViewById(R.id.progressBar)
        txtResultado = findViewById(R.id.txtResultado)


        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, Carteira.nomes)
        spnOrigem.adapter = adapter
        spnDestino.adapter = adapter
        spnDestino.setSelection(1) // começa em Dólar

        btnConverter.setOnClickListener { converter() }
    }

    private fun converter() {
        val origem = Carteira.codigos[spnOrigem.selectedItemPosition]
        val destino = Carteira.codigos[spnDestino.selectedItemPosition]
        val valor = edtValor.text.toString().replace(",", ".").toDoubleOrNull()

        if (valor == null || valor <= 0) {
            edtValor.error = "Informe um valor válido"
            return
        }
        if (origem == destino) {
            Toast.makeText(this, "Escolha moedas diferentes", Toast.LENGTH_SHORT).show()
            return
        }

        if (Carteira.getSaldo(this, origem) < valor) {
            Toast.makeText(this, "Saldo insuficiente em $origem", Toast.LENGTH_LONG).show()
            return
        }

        buscarCotacoes(origem, destino, valor)
    }

    private fun buscarCotacoes(origem: String, destino: String, valor: Double) {

        progressBar.visibility = View.VISIBLE
        btnConverter.isEnabled = false
        txtResultado.text = ""


        Thread {
            try {
                val url = URL("https://economia.awesomeapi.com.br/json/last/USD-BRL,EUR-BRL,BTC-BRL,ETH-BRL")
                val conexao = url.openConnection() as HttpURLConnection
                conexao.requestMethod = "GET"
                conexao.connectTimeout = 10000
                conexao.readTimeout = 10000
                val texto = conexao.inputStream.bufferedReader().use { it.readText() }
                conexao.disconnect()


                val json = JSONObject(texto)
                val taxas = HashMap<String, Double>()
                taxas["BRL"] = 1.0
                for (codigo in listOf("USD", "EUR", "BTC", "ETH")) {
                    taxas[codigo] = json.getJSONObject(codigo + "BRL").getString("bid").toDouble()
                }


                runOnUiThread { finalizarConversao(origem, destino, valor, taxas) }

            } catch (e: Exception) {
                runOnUiThread {
                    progressBar.visibility = View.GONE
                    btnConverter.isEnabled = true
                    Toast.makeText(this, "Erro ao buscar cotação. Verifique a internet.", Toast.LENGTH_LONG).show()
                }
            }
        }.start()
    }

    private fun finalizarConversao(origem: String, destino: String, valor: Double, taxas: HashMap<String, Double>) {

        val emReais = valor * taxas[origem]!!
        val convertido = emReais / taxas[destino]!!


        Carteira.setSaldo(this, origem, Carteira.getSaldo(this, origem) - valor)
        Carteira.setSaldo(this, destino, Carteira.getSaldo(this, destino) + convertido)


        progressBar.visibility = View.GONE
        btnConverter.isEnabled = true
        edtValor.setText("")
        txtResultado.text = "Valor convertido: " + Carteira.formatar(destino, convertido) + " " + destino
    }
}
