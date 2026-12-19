
package com.barionic.comandashare

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.barionic.comandashare.database.DatabaseHelper

class LancarDespesaActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var etValorDespesa: EditText
    private lateinit var cbDespesaCompartilhada: CheckBox
    private lateinit var spQuemPaga: Spinner

    private var pessoas = listOf<Pair<Int, String>>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lancar_despesa)

        dbHelper = DatabaseHelper(this)

        etValorDespesa = findViewById(R.id.etValorDespesa)
        cbDespesaCompartilhada = findViewById(R.id.cbDespesaCompartilhada)
        spQuemPaga = findViewById(R.id.spQuemPaga)

        val btnAdicionarDespesa =
            findViewById<Button>(R.id.btnAdicionarDespesa)

        carregarPessoas()

        cbDespesaCompartilhada.setOnCheckedChangeListener { _, marcada ->
            spQuemPaga.isEnabled = !marcada
        }

        btnAdicionarDespesa.setOnClickListener {
            adicionarDespesa()
        }
    }

    private fun carregarPessoas() {
        pessoas = dbHelper.listarPessoasParaRatear()

        val nomes = pessoas.map { it.second }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            nomes
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spQuemPaga.adapter = adapter
    }

    private fun adicionarDespesa() {
        val valorTexto = etValorDespesa.text.toString()
            .trim()
            .replace(",", ".")

        val valor = valorTexto.toDoubleOrNull()

        if (valor == null || valor <= 0) {
            Toast.makeText(
                this,
                "Informe um valor válido.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val compartilhada = cbDespesaCompartilhada.isChecked

        if (pessoas.isEmpty()) {
            Toast.makeText(
                this,
                "Cadastre pelo menos uma pessoa primeiro.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val pessoaId = if (compartilhada) {
            null
        } else {
            pessoas[spQuemPaga.selectedItemPosition].first
        }

        val sucesso = dbHelper.cadastrarDespesa(
            valor,
            compartilhada,
            pessoaId
        )

        if (sucesso) {
            Toast.makeText(
                this,
                "Despesa adicionada com sucesso!",
                Toast.LENGTH_SHORT
            ).show()

            etValorDespesa.text.clear()
            cbDespesaCompartilhada.isChecked = false
            spQuemPaga.isEnabled = true

        } else {
            Toast.makeText(
                this,
                "Não foi possível adicionar a despesa.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
