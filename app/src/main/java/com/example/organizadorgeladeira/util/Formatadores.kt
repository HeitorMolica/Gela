package com.example.organizadorgeladeira.util

import com.example.organizadorgeladeira.data.model.CategoriaUnidade
import com.example.organizadorgeladeira.data.model.UnidadeMedida
import java.util.Locale
import kotlin.math.roundToLong
import java.text.SimpleDateFormat
import java.util.Date
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation


object Formatadores {
    const val LIMITE_DISCRETO = 1000.0
    const val LIMITE_BASE_CONTINUO = 1_000_000.0 // 1000 kg em g  ou  1000 L em mL

    // Garante precisão de 0.1 na unidade base (g ou mL) e respeita o limite de 1000 kg / 1000 L / 1000 un
    fun normalizarQuantidade(valor: Double, unidade: UnidadeMedida): Double {
        if (!valor.isFinite()) return 0.0
        return if (unidade.categoria == CategoriaUnidade.DISCRETA) {
            valor.roundToLong().toDouble().coerceIn(0.0, LIMITE_DISCRETO)
        } else {
            val base = (valor * unidade.fatorParaBase).coerceIn(0.0, LIMITE_BASE_CONTINUO)
            val baseArredondada = (base * 10.0).roundToLong() / 10.0 // precisão de 0.1 g ou 0.1 mL
            baseArredondada / unidade.fatorParaBase
        }
    }

    // Formata o texto para exibir na tela sem lixo de ponto flutuante (ex: "1,5 kg", "250 g", "12 un")
    fun formatarQuantidade(valor: Double, unidade: UnidadeMedida): String {
        val limpo = normalizarQuantidade(valor, unidade)
        val numeroTexto = when (unidade.categoria) {
            CategoriaUnidade.DISCRETA -> limpo.toLong().toString()
            else -> {
                // Mostra até 4 casas quando for kg/L (para não esconder 0.1 g = 0.0001 kg),
                // mas remove zeros desnecessários à direita.
                String.format(Locale.US, "%.4f", limpo)
                    .trimEnd('0')
                    .trimEnd('.')
                    .ifEmpty { "0" }
            }
        }
        return "$numeroTexto ${unidade.sigla}"
    }

    fun formatarData(timestamp: Long?): String? {
        if (timestamp == null) return null
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))
        return sdf.format(Date(timestamp))
    }

    fun parseData(texto: String): Long? {
        val limpo = texto.trim()
        if (limpo.isEmpty()) return null
        return try {
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")).apply {
                isLenient = false
            }
            sdf.parse(limpo)?.time
        } catch (_: Exception) {
            null
        }
    }
    // Mantém apenas dígitos (máx. 8) e insere "/" automaticamente: 25122026 -> 25/12/2026
    val mascaraDataVisual = VisualTransformation { texto ->
        val digitos = texto.text.filter { it.isDigit() }.take(8)
        val formatado = buildString {
            for (i in digitos.indices) {
                append(digitos[i])
                if ((i == 1 || i == 3) && i != digitos.lastIndex) {
                    append('/')
                }
            }
        }
        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val o = offset.coerceIn(0, digitos.length)
                return when {
                    o <= 1 -> o
                    o <= 3 -> o + 1
                    else -> o + 2
                }.coerceAtMost(formatado.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                val o = offset.coerceIn(0, formatado.length)
                return when {
                    o <= 2 -> o
                    o <= 5 -> o - 1
                    else -> o - 2
                }.coerceIn(0, digitos.length)
            }
        }
        TransformedText(AnnotatedString(formatado), offsetMapping)
    }

    // Converte 8 dígitos "24122026" ou "24/12/2026" para timestamp
    fun parseDataFlexivel(texto: String): Long? {
        val digitos = texto.filter { it.isDigit() }
        if (digitos.length != 8) return null
        val formatada = "${digitos.substring(0, 2)}/${digitos.substring(2, 4)}/${digitos.substring(4, 8)}"
        return parseData(formatada)
    }

    // Converte timestamp para 8 dígitos "24122026" (para preencher o campo de edição)
    fun timestampParaDigitos(timestamp: Long?): String {
        val data = formatarData(timestamp) ?: return ""
        return data.filter { it.isDigit() }
    }


    // Retorna dias até vencer (negativo = vencido, 0..3 = prestes a vencer, null = sem validade)
    fun diasParaVencer(dataValidade: Long?): Long? {
        if (dataValidade == null) return null
        val agora = System.currentTimeMillis()
        val umDiaMs = 86_400_000L
        return (dataValidade - agora) / umDiaMs
    }

    fun normalizarNome(nome: String): String {
        return nome.trim().replace(Regex("\\s+"), " ").lowercase()
    }


}
