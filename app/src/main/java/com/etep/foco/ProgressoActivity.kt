package com.etep.foco

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class ProgressoActivity : AppCompatActivity() {

    private lateinit var database: FirebaseDatabase
    private lateinit var rootRef: DatabaseReference
    private var nomeRecebido: String = ""
    private var emailRecebido: String = ""
    private var turmaRecebida: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_progresso)

        nomeRecebido = intent.getStringExtra("EXTRA_NOME") ?: "Rafael Ferreira Nunes"
        emailRecebido = intent.getStringExtra("EXTRA_EMAIL") ?: "rafaelnunes_ferreira21@hotmail.com"
        turmaRecebida = intent.getStringExtra("EXTRA_TURMA") ?: "Estudante • 2º ano"

        database = FirebaseDatabase.getInstance("https://foco-682c9-default-rtdb.firebaseio.com")
        rootRef = database.getReference("foco_app")

        val tvAtividadesFeitas: TextView = findViewById(R.id.tvAtividadesFeitas)
        val tvSubAtividades: TextView = findViewById(R.id.tvSubAtividades)
        val tvTarefasPlanejadas: TextView = findViewById(R.id.tvTarefasPlanejadas)
        val tvSubLembretes: TextView = findViewById(R.id.tvSubLembretes)
        val tvPorcentagem: TextView = findViewById(R.id.tvPorcentagemAtual)
        val tvResumoTarefas: TextView = findViewById(R.id.tvResumoTarefas)
        val tvRestantes: TextView = findViewById(R.id.tvTarefasRestantes)
        val tvDesempenhoMateria: TextView = findViewById(R.id.tvDesempenhoMateria)
        val progressBar: ProgressBar = findViewById(R.id.progressBarTarefas)

        rootRef.child("tarefas").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                var totalTarefas = 0
                var totalConcluidas = 0
                val materias = mutableMapOf<String, Int>()

                for (item in snapshot.children) {
                    val tarefa = item.getValue(TarefaEstudo::class.java)
                    if (tarefa != null) {
                        totalTarefas++
                        if (tarefa.concluida) totalConcluidas++
                        materias[tarefa.materia] = (materias[tarefa.materia] ?: 0) + 1
                    }
                }

                val restantes = totalTarefas - totalConcluidas
                val percentual = if (totalTarefas > 0) (totalConcluidas * 100) / totalTarefas else 0

                tvAtividadesFeitas.text = totalConcluidas.toString()
                tvSubAtividades.text = if (totalTarefas == 0) "Nenhuma tarefa adicionada" else "$totalTarefas cadastradas"
                tvTarefasPlanejadas.text = totalTarefas.toString()
                tvPorcentagem.text = "$percentual%"
                tvResumoTarefas.text = "$totalConcluidas de $totalTarefas tarefas"
                tvRestantes.text = "$restantes restantes"
                progressBar.progress = percentual

                tvDesempenhoMateria.text = if (materias.isEmpty()) {
                    "Sem dados de desempenho\nAdicione tarefas para acompanhar o progresso por matéria."
                } else {
                    materias.entries.joinToString("\n") { "• ${it.key}: ${it.value} tarefa(s)" }
                }
            }

            override fun onCancelled(error: DatabaseError) {}
        })

        rootRef.child("lembretes").addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val qtd = snapshot.childrenCount
                tvSubLembretes.text = "$qtd lembretes na agenda"
            }

            override fun onCancelled(error: DatabaseError) {}
        })

        configurarNavegacaoInferior()
    }

    private fun configurarNavegacaoInferior() {
        findViewById<Button>(R.id.navInicio).setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java).apply {
                putExtra("EXTRA_NOME", nomeRecebido)
                putExtra("EXTRA_EMAIL", emailRecebido)
                putExtra("EXTRA_TURMA", turmaRecebida)
            })
        }
        findViewById<Button>(R.id.navAgenda).setOnClickListener {
            startActivity(Intent(this, AgendaActivity::class.java).apply {
                putExtra("EXTRA_NOME", nomeRecebido)
                putExtra("EXTRA_EMAIL", emailRecebido)
                putExtra("EXTRA_TURMA", turmaRecebida)
            })
        }
        findViewById<Button>(R.id.navPerfil).setOnClickListener {
            startActivity(Intent(this, PerfilActivity::class.java).apply {
                putExtra("EXTRA_NOME", nomeRecebido)
                putExtra("EXTRA_EMAIL", emailRecebido)
                putExtra("EXTRA_TURMA", turmaRecebida)
            })
        }
    }
}