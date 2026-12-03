package com.etep.foco

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase

class LoginActivity : AppCompatActivity() {

    private var nomeUsuario: String = ""
    private var emailUsuario: String = ""
    private var senhaUsuario: String = ""
    private var cursoTurma: String = "Estudante • 2º ano"
    private var loginValido: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val database = FirebaseDatabase.getInstance("https://foco-682c9-default-rtdb.firebaseio.com")
        try {
            database.setPersistenceEnabled(true)
        } catch (_: Exception) {
        }
        val usuarioRef = database.getReference("foco_app").child("usuario_atual")

        val etNome: EditText = findViewById(R.id.etNomeUsuario)
        val etEmail: EditText = findViewById(R.id.etEmail)
        val etSenha: EditText = findViewById(R.id.etSenha)
        val btnEntrar: Button = findViewById(R.id.btnEntrar)

        btnEntrar.setOnClickListener {
            nomeUsuario = etNome.text.toString().trim().ifEmpty { "Rafael Ferreira Nunes" }
            emailUsuario = etEmail.text.toString().trim().ifEmpty { "rafaelnunes_ferreira21@hotmail.com" }
            senhaUsuario = etSenha.text.toString().trim()

            if (senhaUsuario.isNotEmpty() && senhaUsuario.length < 4) {
                loginValido = false
                Toast.makeText(this, "A senha deve ter pelo menos 4 caracteres.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            loginValido = true
            val dadosUsuario = mapOf(
                "nome" to nomeUsuario,
                "email" to emailUsuario,
                "turma" to cursoTurma
            )
            usuarioRef.setValue(dadosUsuario)
            abrirHome()
        }
    }

    private fun abrirHome() {
        val intentHome = Intent(this, HomeActivity::class.java).apply {
            putExtra("EXTRA_NOME", nomeUsuario)
            putExtra("EXTRA_EMAIL", emailUsuario)
            putExtra("EXTRA_TURMA", cursoTurma)
        }
        startActivity(intentHome)
        finish()
    }
}