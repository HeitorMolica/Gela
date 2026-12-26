package com.example.organizadorgeladeira.data.model

data class ItemCompra(
    val id: Long = System.currentTimeMillis(),
    val nome: String,
    val quantidade: Double,
    val unidade: UnidadeMedida,
    val marca: String? = null,
    val comprado: Boolean = false
)

