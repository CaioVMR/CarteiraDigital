package com.example.carteira

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class DepositoActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_deposito)

        val edtValor = findViewById<EditText>(R.id.edtValorDeposito)
        val txtSaldo = findViewById<TextView>(R.id.txtSaldoDeposito)
        val btnConfirmar = findViewById<Button>(R.id.btnConfirmarDeposito)


        txtSaldo.text = "Saldo atual: R$ " + Carteira.formatar("BRL", Carteira.getSaldo(this, "BRL"))

        btnConfirmar.setOnClickListener {

            val valor = edtValor.text.toString().replace(",", ".").toDoubleOrNull()


            if (valor == null || valor <= 0) {
                edtValor.error = "Informe um valor válido"
                return@setOnClickListener
            }


            val novoSaldo = Carteira.getSaldo(this, "BRL") + valor
            Carteira.setSaldo(this, "BRL", novoSaldo)

            txtSaldo.text = "Saldo atual: R$ " + Carteira.formatar("BRL", novoSaldo)
            edtValor.setText("")
            Toast.makeText(this, "Depósito realizado!", Toast.LENGTH_SHORT).show()
        }
    }
}
