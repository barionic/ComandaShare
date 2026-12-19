
package com.barionic.comandashare

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.barionic.comandashare.database.DatabaseHelper

class CadastroPessoaActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var actvNomePessoa: AutoCompleteTextView
    private lateinit var lvPessoasRateio: ListView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cadastro_pessoa)

        dbHelper = DatabaseHelper(this)

        actvNomePessoa = findViewById(R.id.actvNomePessoa)
        lvPessoasRateio = findViewById(R.id.lvPessoasRateio)

        val btnCadastrarPessoa =
            findViewById<Button>(R.id.btnCadastrarPessoa)

        atualizarSugestoes()
        atualizarListaPessoas()

        btnCadastrarPessoa.setOnClickListener {
            cadastrarPessoa()
        }
    }

    private fun cadastrarPessoa() {
        val nome = actvNomePessoa.text.toString().trim()

        if (nome.isEmpty()) {
            Toast.makeText(
                this,
                "Digite o nome da pessoa.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val cadastrada = dbHelper.cadastrarPessoa(nome)

        if (cadastrada) {
            Toast.makeText(
                this,
                "$nome adicionado ao rateio!",
                Toast.LENGTH_SHORT
            ).show()

            actvNomePessoa.text.clear()

            atualizarSugestoes()
            atualizarListaPessoas()

        } else {
            Toast.makeText(
                this,
                "$nome já participa deste rateio.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun atualizarSugestoes() {
        val nomes = dbHelper.listarTodasAsPessoas()

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            nomes
        )

        actvNomePessoa.setAdapter(adapter)
    }

    private fun atualizarListaPessoas() {
        val pessoas = dbHelper.listarPessoasParaRatear()

        val nomes = pessoas.map { it.second }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            nomes
        )

        lvPessoasRateio.adapter = adapter
    }
}
