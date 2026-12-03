package com.etep.foco

import android.app.AlertDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CalendarView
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
import java.util.Locale

class AgendaActivity : AppCompatActivity() {

    private lateinit var database: FirebaseDatabase
    private lateinit var lembretesRef: DatabaseReference

    private var dataSelecionada: String = "22/05/2024"
    private var cabecalhoDataAtual: String = "22 DE MAIO"
    private var todosLembretes: List<LembreteAgenda> = emptyList()

    private var nomeRecebido: String = ""
    private var emailRecebido: String = ""
    private var turmaRecebida: String = ""

    private val mesesAno = arrayOf(
        "JANEIRO", "FEVEREIRO", "MARÇO", "ABRIL", "MAIO", "JUNHO",
        "JULHO", "AGOSTO", "SETEMBRO", "OUTUBRO", "NOVEMBRO", "DEZEMBRO"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agenda)

        nomeRecebido = intent.getStringExtra("EXTRA_NOME") ?: "Rafael Ferreira Nunes"
        emailRecebido = intent.getStringExtra("EXTRA_EMAIL") ?: "rafaelnunes_ferreira21@hotmail.com"
        turmaRecebida = intent.getStringExtra("EXTRA_TURMA") ?: "Estudante • 2º ano"

        database = FirebaseDatabase.getInstance("https://foco-682c9-default-rtdb.firebaseio.com")
        lembretesRef = database.getReference("foco_app").child("lembretes")

        val calendarView: CalendarView = findViewById(R.id.calendarViewAgenda)
        val tvDataSelecionada: TextView = findViewById(R.id.tvDataCompromisso)
        val tvContadorItens: TextView = findViewById(R.id.tvContadorItensAgenda)
        val tvListaCompromissos: TextView = findViewById(R.id.tvListaCompromissos)

        cabecalhoDataAtual = "22 DE ${mesesAno[4]}"
        tvDataSelecionada.text = cabecalhoDataAtual

        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val mesReal = month + 1
            dataSelecionada = String.format(Locale.getDefault(), "%02d/%02d/%04d", dayOfMonth, mesReal, year)
            val nomeMes = mesesAno.getOrElse(month) { "MAIO" }
            cabecalhoDataAtual = "$dayOfMonth DE $nomeMes"
            tvDataSelecionada.text = cabecalhoDataAtual
            atualizarListaDoDia(tvContadorItens, tvListaCompromissos)
        }

        findViewById<Button>(R.id.btnAdicionarLembrete).setOnClickListener {
            abrirModalAdicionarCompromisso()
        }

        lembretesRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val carregados = mutableListOf<LembreteAgenda>()
                for (child in snapshot.children) {
                    val item = child.getValue(LembreteAgenda::class.java)
                    if (item != null) {
                        carregados.add(item)
                    }
                }
                todosLembretes = carregados
                atualizarListaDoDia(tvContadorItens, tvListaCompromissos)
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(
                    this@AgendaActivity,
                    "Erro ao ler lembretes: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })

        configurarNavegacaoInferior()
    }

    private fun abrirModalAdicionarCompromisso() {
        val viewModal = layoutInflater.inflate(R.layout.dialog_adicionar_compromisso, null)

        val tvSubtitulo: TextView = viewModal.findViewById(R.id.tvSubtituloModal)
        val etTitulo: EditText = viewModal.findViewById(R.id.etTituloCompromisso)
        val etCategoria: EditText = viewModal.findViewById(R.id.etCategoriaCompromisso)
        val btnHorario: LinearLayout = viewModal.findViewById(R.id.btnSelecionarHorario)
        val tvHorario: TextView = viewModal.findViewById(R.id.tvHorarioCompromisso)
        val etDetalhes: EditText = viewModal.findViewById(R.id.etDetalhesCompromisso)
        val btnCancelar: Button = viewModal.findViewById(R.id.btnCancelarCompromisso)
        val btnSalvar: Button = viewModal.findViewById(R.id.btnSalvarCompromisso)

        tvSubtitulo.text = "NOVO LEMBRETE • $cabecalhoDataAtual"
        var horarioSelecionado = ""

        btnHorario.setOnClickListener {
            TimePickerDialog(
                this,
                { _, hora, minuto ->
                    horarioSelecionado = String.format(Locale.getDefault(), "%02d:%02d", hora, minuto)
                    tvHorario.text = horarioSelecionado
                },
                19,
                0,
                true
            ).show()
        }

        val dialog = AlertDialog.Builder(this)
            .setView(viewModal)
            .create()

        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)

        btnCancelar.setOnClickListener {
            dialog.dismiss()
        }

        btnSalvar.setOnClickListener {
            val titulo = etTitulo.text.toString().trim().ifEmpty { "Grupo de estudos" }
            val categoria = etCategoria.text.toString().trim().ifEmpty { "Geral" }
            val detalhes = etDetalhes.text.toString().trim()
            val horarioFinal = horarioSelecionado.ifEmpty { "19:00" }

            val id = lembretesRef.push().key ?: return@setOnClickListener
            val lembrete = LembreteAgenda(
                id = id,
                titulo = titulo,
                categoria = categoria,
                data = dataSelecionada,
                horario = horarioFinal,
                detalhes = detalhes
            )

            lembretesRef.child(id).setValue(lembrete)
                .addOnSuccessListener {
                    Toast.makeText(this, "Lembrete adicionado!", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                }
                .addOnFailureListener { erro ->
                    Toast.makeText(this, "Erro ao salvar: ${erro.message}", Toast.LENGTH_SHORT).show()
                }
        }

        dialog.show()
    }

    private fun atualizarListaDoDia(
        tvContadorItens: TextView,
        tvListaCompromissos: TextView
    ) {
        val lembretesDoDia = todosLembretes.filter { it.data == dataSelecionada }
        tvContadorItens.text = "${lembretesDoDia.size} itens"

        tvListaCompromissos.text = if (lembretesDoDia.isEmpty()) {
            "Nenhum compromisso neste dia\nAdicione um lembrete pelo calendário."
        } else {
            lembretesDoDia.joinToString("\n") { item ->
                val cat = if (item.categoria.isNotBlank()) " [${item.categoria}]" else ""
                val det = if (item.detalhes.isNotBlank()) " — ${item.detalhes}" else ""
                "• ${item.horario} - ${item.titulo}$cat$det"
            }
        }
    }

    private fun configurarNavegacaoInferior() {
        findViewById<Button>(R.id.navInicio).setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java).apply {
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