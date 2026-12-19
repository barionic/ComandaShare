package com.barionic.comandashare

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val btnCadastro = findViewById<Button>(R.id.btnCadastro)
        val btnDespesas = findViewById<Button>(R.id.btnDespesas)
        val btnRateio = findViewById<Button>(R.id.btnRateio)

        btnCadastro.setOnClickListener {
            startActivity(Intent(this, CadastroPessoaActivity::class.java))
        }

        btnDespesas.setOnClickListener {
            startActivity(Intent(this, LancarDespesaActivity::class.java))
        }

        btnRateio.setOnClickListener {
            startActivity(Intent(this, RateioActivity::class.java))
        }
    }
}
