package com.etep.foco

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class HomeActivity : AppCompatActivity() {

    private lateinit var database: FirebaseDatabase
    private lateinit var databaseRef: DatabaseReference
    private var nomeRecebido: String = "Rafael Ferreira Nunes"
    private var emailRecebido: String = "rafaelnunes_ferreira21@hotmail.com"
    private var turmaRecebida: String = "Estudante • 2º ano"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        database = FirebaseDatabase.getInstance("https://foco-682c9-default-rtdb.firebaseio.com")
        databaseRef = database.getReference("foco_app")

        nomeRecebido = intent.getStringExtra("EXTRA_NOME") ?: nomeRecebido
        emailRecebido = intent.getStringExtra("EXTRA_EMAIL") ?: emailRecebido
        turmaRecebida = intent.getStringExtra("EXTRA_TURMA") ?: turmaRecebida

        val tvSaudacao: TextView = findViewById(R.id.tvSaudacaoUsuario)
        val tvContadorHoje: TextView = findViewById(R.id.tvContadorHoje)
        val cardVazio: LinearLayout = findViewById(R.id.cardVazioTarefas)
        val tvStatusVazio: TextView = findViewById(R.id.tvStatusVazio)
        val tvSubstatusVazio: TextView = findViewById(R.id.tvSubstatusVazio)
        val tvPorcentagem: TextView = findViewById(R.id.tvPorcentagemCircular)
        val containerLista: LinearLayout = findViewById(R.id.containerListaTarefas)

        tvSaudacao.text = "Olá, $nomeRecebido!"

        databaseRef.child("tarefas").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                var total = 0
                var concluidas = 0
                containerLista.removeAllViews()

                for (child in snapshot.children) {
                    val t = child.getValue(TarefaEstudo::class.java)
                    if (t != null) {
                        val tarefaId = t.id.ifEmpty { child.key ?: "" }
                        total++
                        if (t.concluida) concluidas++

                        containerLista.addView(criarCardTarefa(t, tarefaId))
                    }
                }

                val pct = if (total > 0) (concluidas * 100) / total else 0
                tvPorcentagem.text = "$pct%\nconcluído"
                tvContadorHoje.text = "$concluidas de $total"

                if (total == 0) {
                    cardVazio.visibility = View.VISIBLE
                    containerLista.visibility = View.GONE
                    tvStatusVazio.text = "Nenhuma tarefa adicionada"
                    tvSubstatusVazio.text = "Use o botão abaixo para planejar seu dia."
                } else {
                    cardVazio.visibility = View.GONE
                    containerLista.visibility = View.VISIBLE
                }
            }

            override fun onCancelled(error: DatabaseError) {
                cardVazio.visibility = View.VISIBLE
                tvSubstatusVazio.text = "Erro ao carregar tarefas: ${error.message}"
                Toast.makeText(
                    this@HomeActivity,
                    "Erro ao carregar tarefas: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })

        findViewById<LinearLayout>(R.id.btnAdicionarTarefa).setOnClickListener {
            abrirDialogNovaTarefa()
        }

        configurarNavegacaoInferior()
    }

    private fun criarCardTarefa(tarefa: TarefaEstudo, tarefaId: String): View {
        val densidade = resources.displayMetrics.density
        fun dp(valor: Int): Int = (valor * densidade).toInt()

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(12))
            background = GradientDrawable().apply {
                setColor(if (tarefa.concluida) Color.parseColor("#F3F4F6") else Color.WHITE)
                cornerRadius = dp(14).toFloat()
                setStroke(dp(1), Color.parseColor("#E5E7EB"))
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dp(10)
            }
        }

        val colunaTexto = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val tvTitulo = TextView(this).apply {
            text = tarefa.titulo
            textSize = 14f
            setTextColor(Color.parseColor("#111111"))
            paintFlags = if (tarefa.concluida) {
                paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }
        }

        val tvMateria = TextView(this).apply {
            text = tarefa.materia
            textSize = 12f
            setTextColor(Color.parseColor("#6B7280"))
        }

        colunaTexto.addView(tvTitulo)
        colunaTexto.addView(tvMateria)

        val cbFeito = CheckBox(this).apply {
            text = "Feito"
            textSize = 12f
            isChecked = tarefa.concluida
            setOnClickListener {
                if (tarefaId.isNotEmpty()) {
                    databaseRef.child("tarefas")
                        .child(tarefaId)
                        .child("concluida")
                        .setValue(isChecked)
                }
            }
        }

        card.addView(colunaTexto)
        card.addView(cbFeito)
        return card
    }

    private fun abrirDialogNovaTarefa() {
        Log.d("FOCO_HOME", "abrirDialogNovaTarefa chamado")
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 32, 48, 16)
        }
        val inputTitulo = EditText(this).apply { hint = "Título da tarefa (ex: Estudar Intent)" }
        val inputMateria = EditText(this).apply { hint = "Matéria (ex: Mobile)" }
        layout.addView(inputTitulo)
        layout.addView(inputMateria)

        AlertDialog.Builder(this)
            .setTitle("Adicionar nova tarefa")
            .setView(layout)
            .setPositiveButton("Salvar") { _, _ ->
                Log.d("FOCO_HOME", "Botão Salvar clicado")
                val titulo = inputTitulo.text.toString().trim().ifEmpty { "Revisar Kotlin" }
                val materia = inputMateria.text.toString().trim().ifEmpty { "Mobile" }
                salvarTarefaNoFirebase(titulo, materia)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun salvarTarefaNoFirebase(titulo: String, materia: String) {
        Toast.makeText(this, "Tentando salvar: $titulo", Toast.LENGTH_SHORT).show()
        val tarefasRef = databaseRef.child("tarefas")
        val id = tarefasRef.push().key
        Log.d("FOCO_HOME", "push().key = $id | ref = $tarefasRef")

        if (id == null) {
            Log.e("FOCO_HOME", "Falha: push().key retornou null")
            Toast.makeText(this, "Erro: push().key veio nulo", Toast.LENGTH_LONG).show()
            return
        }

        val tarefa = TarefaEstudo(id = id, titulo = titulo, materia = materia, concluida = false)

        tarefasRef.child(id).setValue(tarefa)
            .addOnSuccessListener {
                Log.d("FOCO_HOME", "Sucesso ao salvar tarefa $id")
                Toast.makeText(this, "Tarefa salva no Firebase!", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { erro ->
                Log.e("FOCO_HOME", "Erro ao salvar tarefa", erro)
                Toast.makeText(this, "Erro ao salvar: ${erro.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun configurarNavegacaoInferior() {
        findViewById<Button>(R.id.navAgenda).setOnClickListener {
            val intent = Intent(this, AgendaActivity::class.java).apply {
                putExtra("EXTRA_NOME", nomeRecebido)
                putExtra("EXTRA_EMAIL", emailRecebido)
                putExtra("EXTRA_TURMA", turmaRecebida)
            }
            startActivity(intent)
        }
        findViewById<Button>(R.id.navProgresso).setOnClickListener {
            val intent = Intent(this, ProgressoActivity::class.java).apply {
                putExtra("EXTRA_NOME", nomeRecebido)
                putExtra("EXTRA_EMAIL", emailRecebido)
                putExtra("EXTRA_TURMA", turmaRecebida)
            }
            startActivity(intent)
        }
        findViewById<Button>(R.id.navPerfil).setOnClickListener {
            val intent = Intent(this, PerfilActivity::class.java).apply {
                putExtra("EXTRA_NOME", nomeRecebido)
                putExtra("EXTRA_EMAIL", emailRecebido)
                putExtra("EXTRA_TURMA", turmaRecebida)
            }
            startActivity(intent)
        }
    }
}