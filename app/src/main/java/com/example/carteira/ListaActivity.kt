package com.example.carteira

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity

class ListaActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lista)

        val lista = findViewById<ListView>(R.id.listaRecursos)


        val itens = ArrayList<String>()
        for (i in Carteira.codigos.indices) {
            val codigo = Carteira.codigos[i]
            val saldo = Carteira.getSaldo(this, codigo)
            itens.add(Carteira.nomes[i] + ": " + Carteira.formatar(codigo, saldo))
        }

        lista.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, itens)
    }
}
