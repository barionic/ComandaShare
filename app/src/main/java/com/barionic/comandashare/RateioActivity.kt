package com.barionic.comandashare

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.barionic.comandashare.database.DatabaseHelper
import java.text.NumberFormat
import java.util.Locale

class RateioActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var lvResultadoRateio: ListView
    private lateinit var tvTotalRateio: TextView

    private val formatoMoeda =
        NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_rateio)

        dbHelper = DatabaseHelper(this)

        lvResultadoRateio = findViewById(R.id.lvResultadoRateio)
        tvTotalRateio = findViewById(R.id.tvTotalRateio)

        calcularEResultar()
    }

    private fun calcularEResultar() {
        val pessoas = dbHelper.listarPessoasParaRatear()

        if (pessoas.isEmpty()) {
            tvTotalRateio.text = "Nenhum participante cadastrado."

            val adapter = ArrayAdapter(
                this,
                android.R.layout.simple_list_item_1,
                listOf("Cadastre pessoas para realizar o rateio.")
            )

            lvResultadoRateio.adapter = adapter
            return
        }

        val resultado = dbHelper.calcularRateio()

        val total = resultado.sumOf { it.second }

        tvTotalRateio.text =
            "Total das despesas: ${formatoMoeda.format(total)}"

        val listaFormatada = resultado.map { (nome, valor) ->
            "$nome: ${formatoMoeda.format(valor)}"
        }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            listaFormatada
        )

        lvResultadoRateio.adapter = adapter

        if (total == 0.0) {
            Toast.makeText(
                this,
                "Nenhuma despesa lançada ainda.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
