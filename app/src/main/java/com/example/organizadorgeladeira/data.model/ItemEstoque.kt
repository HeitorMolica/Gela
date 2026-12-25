package com.example.organizadorgeladeira.data.model

enum class EstadoItem(val label: String) {
    FECHADO("Fechado"),
    ABERTO("Aberto"),
    CONGELADO("Congelado")
}

data class ItemEstoque(
    val id: Long = 0,
    val nome: String,
    val codigoBarras: String? = null,
    val compartimento: Compartimento,
    val quantidade: Double,
    val unidade: UnidadeMedida,
    val dataValidade: Long? = null,
    val dataCongelado: Long? = null,
    val estado: EstadoItem = EstadoItem.FECHADO,
    val reservado: Boolean = false,
    val motivoReserva: String? = null,
    val marca: String? = null,
    val favorito: Boolean = false,
    val ultimaQuantidadeCompra: Double = quantidade
)
