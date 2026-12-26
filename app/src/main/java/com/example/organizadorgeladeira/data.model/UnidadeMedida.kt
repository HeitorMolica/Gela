package com.example.organizadorgeladeira.data.model

enum class CategoriaUnidade {
    DISCRETA, PESO, VOLUME
}

enum class UnidadeMedida(
    val sigla: String,
    val label: String,
    val categoria: CategoriaUnidade,
    val fatorParaBase: Double // g para PESO, mL para VOLUME, 1.0 para DISCRETA
) {
    UNIDADE("un", "Unidade", CategoriaUnidade.DISCRETA, 1.0),
    PACOTE("pct", "Pacote", CategoriaUnidade.DISCRETA, 1.0),

    QUILO("kg", "Quilo (kg)", CategoriaUnidade.PESO, 1000.0),
    GRAMA("g", "Grama (g)", CategoriaUnidade.PESO, 1.0),

    LITRO("L", "Litro (L)", CategoriaUnidade.VOLUME, 1000.0),
    ML("mL", "Mililitro (mL)", CategoriaUnidade.VOLUME, 1.0),
    COLHER_SOPA("cs", "Colher de sopa (15 mL)", CategoriaUnidade.VOLUME, 15.0),
    XICARA("xíc", "Xícara (240 mL)", CategoriaUnidade.VOLUME, 240.0),

    CAIXA("cx", "Caixa", CategoriaUnidade.DISCRETA, 1.0);
    val ehFracionada: Boolean
        get() = categoria != CategoriaUnidade.DISCRETA

    // Retorna todas as unidades compatíveis para conversão
    fun unidadesCompativeis(): List<UnidadeMedida> =
        entries.filter { it.categoria == this.categoria }

    // Converte um valor desta unidade para outra unidade da mesma categoria
    fun converterPara(valor: Double, destino: UnidadeMedida): Double {
        if (this == destino || this.categoria != destino.categoria) return valor
        val valorNaBase = valor * this.fatorParaBase
        return valorNaBase / destino.fatorParaBase
    }
}
