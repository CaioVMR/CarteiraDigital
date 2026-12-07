package com.example.carteira

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var txtSaldo: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        txtSaldo = findViewById(R.id.txtSaldo)

        findViewById<Button>(R.id.btnDepositar).setOnClickListener {
            startActivity(Intent(this, DepositoActivity::class.java))
        }
        findViewById<Button>(R.id.btnListar).setOnClickListener {
            startActivity(Intent(this, ListaActivity::class.java))
        }
        findViewById<Button>(R.id.btnConverter).setOnClickListener {
            startActivity(Intent(this, ConverterActivity::class.java))
        }
    }


    override fun onResume() {
        super.onResume()
        val saldo = Carteira.getSaldo(this, "BRL")
        txtSaldo.text = "Saldo em R$: " + Carteira.formatar("BRL", saldo)
    }
}
