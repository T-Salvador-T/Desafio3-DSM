package edu.udb.sv.model

import java.io.Serializable

data class Resource(
    val id: String? = null,
    val titulo: String,
    val descripcion: String,
    val tipo: String,
    val imagen: String,
    val enlace: String
) : Serializable