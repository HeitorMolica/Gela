package com.example.organizadorgeladeira.data.model

enum class OrdenacaoEstoque(val label: String) {
    MANUAL("Manual"),
    ALFABETICA("A-Z"),
    QUANTIDADE("Qtd"),
    VALIDADE("Validade")
}

enum class FiltroEstado(val label: String) {
    TODOS("Todos"),
    ABERTO("Aberto"),
    CONGELADO("Congelado"),
    VENCIDO("Vencido"),
    RESERVADO("Reservado")
}
