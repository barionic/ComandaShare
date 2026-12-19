package com.barionic.comandashare.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {

        db.execSQL(
            """
            CREATE TABLE $TABLE_ALL_PEOPLE (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nome TEXT NOT NULL UNIQUE
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_RATEIO_PEOPLE (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nome TEXT NOT NULL UNIQUE
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_EXPENSES (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                valor REAL NOT NULL,
                compartilhada INTEGER NOT NULL,
                pessoaId INTEGER,
                FOREIGN KEY (pessoaId)
                    REFERENCES $TABLE_RATEIO_PEOPLE(id)
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_EXPENSES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_RATEIO_PEOPLE")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_ALL_PEOPLE")
        onCreate(db)
    }

    // Cadastra uma pessoa no histórico e no rateio atual
    fun cadastrarPessoa(nome: String): Boolean {

        val db = writableDatabase
        val nomeFormatado = nome.trim()

        if (nomeFormatado.isEmpty()) return false

        val valores = ContentValues().apply {
            put("nome", nomeFormatado)
        }

        return try {
            db.beginTransaction()

            db.insertWithOnConflict(
                TABLE_ALL_PEOPLE,
                null,
                valores,
                SQLiteDatabase.CONFLICT_IGNORE
            )

            val resultado = db.insertWithOnConflict(
                TABLE_RATEIO_PEOPLE,
                null,
                valores,
                SQLiteDatabase.CONFLICT_IGNORE
            )

            db.setTransactionSuccessful()
            resultado != -1L

        } finally {
            db.endTransaction()
        }
    }

    // Recupera todos os nomes já cadastrados
    fun listarTodasAsPessoas(): List<String> {

        val pessoas = mutableListOf<String>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT nome FROM $TABLE_ALL_PEOPLE ORDER BY nome",
            null
        )

        cursor.use {
            while (it.moveToNext()) {
                pessoas.add(it.getString(0))
            }
        }

        return pessoas
    }

    // Recupera as pessoas que participam do rateio atual
    fun listarPessoasParaRatear(): List<Pair<Int, String>> {

        val pessoas = mutableListOf<Pair<Int, String>>()
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT id, nome FROM $TABLE_RATEIO_PEOPLE ORDER BY nome",
            null
        )

        cursor.use {
            while (it.moveToNext()) {
                pessoas.add(
                    Pair(it.getInt(0), it.getString(1))
                )
            }
        }

        return pessoas
    }

    // Insere uma despesa
    fun cadastrarDespesa(
        valor: Double,
        compartilhada: Boolean,
        pessoaId: Int?
    ): Boolean {

        if (valor <= 0) return false
        if (!compartilhada && pessoaId == null) return false

        val valores = ContentValues().apply {
            put("valor", valor)
            put("compartilhada", if (compartilhada) 1 else 0)

            if (pessoaId != null) {
                put("pessoaId", pessoaId)
            } else {
                putNull("pessoaId")
            }
        }

        val resultado = writableDatabase.insert(
            TABLE_EXPENSES,
            null,
            valores
        )

        return resultado != -1L
    }

    // Calcula quanto cada participante deve pagar
    fun calcularRateio(): List<Pair<String, Double>> {
        val resultado = mutableListOf<Pair<String, Double>>()
        val db = readableDatabase

        val pessoas = listarPessoasParaRatear()

        if (pessoas.isEmpty()) {
            return resultado
        }

        // Soma todas as despesas compartilhadas
        val cursorCompartilhadas = db.rawQuery(
            "SELECT COALESCE(SUM(valor), 0) FROM Despesas WHERE compartilhada = 1",
            null
        )

        var totalCompartilhado = 0.0

        cursorCompartilhadas.use {
            if (it.moveToFirst()) {
                totalCompartilhado = it.getDouble(0)
            }
        }

        // Divide o total compartilhado entre todos
        val valorPorPessoa = totalCompartilhado / pessoas.size

        // Busca as despesas individuais de cada participante
        val cursorIndividuais = db.rawQuery(
            """
            SELECT p.id, p.nome,
                COALESCE(SUM(
                    CASE WHEN d.compartilhada = 0
                    THEN d.valor ELSE 0 END
                ), 0) AS totalIndividual
            FROM pessoaParaRatear p
            LEFT JOIN Despesas d ON d.pessoaId = p.id
            GROUP BY p.id, p.nome
            ORDER BY p.nome
            """.trimIndent(),
            null
        )

        cursorIndividuais.use {
            while (it.moveToNext()) {
                val nome = it.getString(1)
                val totalIndividual = it.getDouble(2)

                val totalPessoa = valorPorPessoa + totalIndividual

                resultado.add(Pair(nome, totalPessoa))
            }
        }

        return resultado
    }

    companion object {
        private const val DATABASE_NAME = "ComandaShare.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_ALL_PEOPLE = "todasAsPessoas"
        private const val TABLE_RATEIO_PEOPLE = "pessoaParaRatear"
        private const val TABLE_EXPENSES = "Despesas"
    }
}
