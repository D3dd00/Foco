package com.etep.foco

import java.io.Serializable

data class TarefaEstudo(
    val id: String = "",
    val titulo: String = "",
    val materia: String = "",
    val concluida: Boolean = false
) : Serializable

data class LembreteAgenda(
    val id: String = "",
    val titulo: String = "",
    val categoria: String = "",
    val data: String = "",
    val horario: String = "",
    val detalhes: String = ""
) : Serializable