package com.etep.foco

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class PerfilActivity : AppCompatActivity() {

    private lateinit var database: FirebaseDatabase
    private lateinit var prefsRef: DatabaseReference
    private var nomeUsuario: String = ""
    private var emailUsuario: String = ""
    private var turmaUsuario: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_perfil)

        database = FirebaseDatabase.getInstance("https://foco-682c9-default-rtdb.firebaseio.com")
        prefsRef = database.getReference("foco_app").child("preferencias")

        nomeUsuario = intent.getStringExtra("EXTRA_NOME") ?: "Rafael Ferreira Nunes"
        emailUsuario = intent.getStringExtra("EXTRA_EMAIL") ?: "rafaelnunes_ferreira21@hotmail.com"
        turmaUsuario = intent.getStringExtra("EXTRA_TURMA") ?: "Estudante • 2º ano"

        val tvIniciais: TextView = findViewById(R.id.tvIniciaisAvatar)
        val tvNome: TextView = findViewById(R.id.tvNomePerfil)
        val tvEmail: TextView = findViewById(R.id.tvEmailPerfil)
        val tvTurma: TextView = findViewById(R.id.tvTurmaPerfil)
        val swNotificacoes: Switch = findViewById(R.id.swNotificacoes)
        val swLembretes: Switch = findViewById(R.id.swLembretesEstudo)

        tvNome.text = nomeUsuario
        tvEmail.text = emailUsuario
        tvTurma.text = turmaUsuario

        val partes = nomeUsuario.split(" ").filter { it.isNotBlank() }
        val iniciais = if (partes.size >= 2) {
            "${partes.first().first()}${partes.last().first()}".uppercase()
        } else {
            nomeUsuario.take(2).uppercase()
        }
        tvIniciais.text = iniciais

        prefsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val notifAtiva = snapshot.child("notificacoes").getValue(Boolean::class.java) ?: true
                val lembretesAtivos = snapshot.child("lembretes_estudo").getValue(Boolean::class.java) ?: true
                swNotificacoes.isChecked = notifAtiva
                swLembretes.isChecked = lembretesAtivos
            }

            override fun onCancelled(error: DatabaseError) {}
        })

        swNotificacoes.setOnCheckedChangeListener { _, isChecked ->
            prefsRef.child("notificacoes").setValue(isChecked)
        }

        swLembretes.setOnCheckedChangeListener { _, isChecked ->
            prefsRef.child("lembretes_estudo").setValue(isChecked)
        }

        findViewById<Button>(R.id.btnEditarPerfil).setOnClickListener {
            Toast.makeText(this, "Edição de perfil habilitada", Toast.LENGTH_SHORT).show()
        }

        findViewById<LinearLayout>(R.id.btnSairConta).setOnClickListener {
            val intentLogin = Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intentLogin)
            finish()
        }

        configurarNavegacaoInferior()
    }

    private fun configurarNavegacaoInferior() {
        findViewById<Button>(R.id.navInicio).setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java).apply {
                putExtra("EXTRA_NOME", nomeUsuario)
                putExtra("EXTRA_EMAIL", emailUsuario)
                putExtra("EXTRA_TURMA", turmaUsuario)
            })
        }
        findViewById<Button>(R.id.navAgenda).setOnClickListener {
            startActivity(Intent(this, AgendaActivity::class.java).apply {
                putExtra("EXTRA_NOME", nomeUsuario)
                putExtra("EXTRA_EMAIL", emailUsuario)
                putExtra("EXTRA_TURMA", turmaUsuario)
            })
        }
        findViewById<Button>(R.id.navProgresso).setOnClickListener {
            startActivity(Intent(this, ProgressoActivity::class.java).apply {
                putExtra("EXTRA_NOME", nomeUsuario)
                putExtra("EXTRA_EMAIL", emailUsuario)
                putExtra("EXTRA_TURMA", turmaUsuario)
            })
        }
    }
}