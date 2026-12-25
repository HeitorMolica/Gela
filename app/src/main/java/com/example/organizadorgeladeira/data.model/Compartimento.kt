package com.example.organizadorgeladeira.data.model

data class Compartimento(
    val id: String,
    val label: String
) {
    companion object {
        val GELADEIRA = Compartimento("geladeira", "Geladeira")
        val FREEZER = Compartimento("freezer", "Freezer")
        val DESPENSA = Compartimento("despensa", "Despensa")

        val padroes = listOf(GELADEIRA, FREEZER, DESPENSA)
    }
}
