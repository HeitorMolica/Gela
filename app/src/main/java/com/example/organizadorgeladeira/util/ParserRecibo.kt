package com.example.organizadorgeladeira.util

import com.example.organizadorgeladeira.data.model.ItemCompra
import com.example.organizadorgeladeira.data.model.UnidadeMedida

object ParserRecibo {

    private val palavrasIgnoradas = listOf(
        // Endereço e localização
        "rua ", "r. ", "av ", "av. ", "avenida", "alameda", "travessa", "rodovia",
        "endereco", "endereço", "end.", "end:", "bairro", "centro", "municipio", "município",
        "s/n", "s/n°", "s/nº", "s.n", "sn ", "cep", "cep:", "cep.",

        // Dados da empresa / loja
        "empresa", "supermercado", "mercado", "hipermercado", "atacadao", "atacadão",
        "atacadista", "comercio", "comércio", "comercial", "varejista",
        "ltda", "ltda.", "s/a", "s.a.", "eireli", "me ", "epp ",
        "fone", "fone:", "tel ", "tel.", "tel:", "telefone", "contato", "atendimento", "sac ",

        // Cliente / consumidor
        "cliente", "consumidor", "nao identificado", "não identificado",
        "cnpj", "cpf", "ie:", "ie ", "i.e.", "im:", "im ", "i.m.", "insc. est", "inscricao estadual", "inscrição estadual",

        // Cabeçalho / rodapé do cupom
        "comprovante", "cupom", "fiscal", "cupom fiscal", "nao fiscal", "não fiscal",
        "nota fiscal", "nfce", "nfc-e", "nf-e", "danfe", "auxiliar", "documento",
        "ccf", "ccf:", "coo", "coo:", "extrato", "adicional", "informacoes adicionais", "informações adicionais",
        "venda", "data", "hora", "emissao", "emissão", "caixa", "operador", "vendedor",

        // Cabeçalho da tabela de itens
        "codigo", "código", "cod ", "cod.", "cod:", "descricao", "descrição", "desc.", "desc:",
        "qtd", "qtde", "vl unit", "vl. unit", "vl total", "vl. total", "item ", "itens",

        // Totais, descontos e pagamentos
        "total", "subtotal", "sub-total", "valor total", "total r$", "pagar",
        "desconto", "descontos", "desc ", "acrescimo", "acrécimo", "acréscimo",
        "liquido", "líquido", "vl liq", "vl. liq", "bruto", "troco",
        "dinheiro", "cartao", "cartão", "credito", "crédito", "debito", "débito", "pix", "pagamento",

        // Impostos e leis
        "imposto", "impostos", "taxa", "taxas", "tributo", "tributos", "trib.", "ibpt",
        "isento", "isenta", "icms", "pis ", "pis:", "pis/", "cofins", "confins", "lei ", "lei nº", "lei n°",
        "12.741", "12741", "federal", "estadual", "municipal"
    )


    private val regexPreco = Regex("""(r\$\s*)?\d{1,5}[.,]\d{2}\s*$""", RegexOption.IGNORE_CASE)
    private val regexCodigoInicio = Regex("""^\d{1,14}\s+""")
    private val regexQtdUnidade = Regex(
        """(\d+(?:[.,]\d+)?)\s*(kg|g|gr|ml|l|lt|un|und|cx|pct|dz|lata|garrafa)\b""",
        RegexOption.IGNORE_CASE
    )
    private val regexMultiplicador = Regex("""\b(\d+)\s*[xX]\b""")



    fun extrairItens(textoBruto: String): List<ItemCompra> {
        val linhas = textoBruto
            .lines()
            .map { it.trim() }
            .filter { it.length >= 3 }

        val resultado = mutableListOf<ItemCompra>()
        val baseId = System.currentTimeMillis()
        var contador = 0

        for (linhaOriginal in linhas) {
            val lower = linhaOriginal.lowercase()

            // 1. Ignora cabeçalhos, rodapés e linhas que não são produtos
            if (palavrasIgnoradas.any { lower.contains(it) }) continue
            // Ignora linhas sem letras ou com menos de 3 letras no total (ex.: "123456", "001 7891000 R$")
            val totalLetras = linhaOriginal.count { it.isLetter() }
            if (totalLetras < 3) continue

            if (linhaOriginal.none { it.isLetter() }) continue

            var linha = linhaOriginal

            // 2. Remove preço no final da linha (ex.: "4,99" ou "R$ 12,50")
            linha = regexPreco.replace(linha, "").trim()

            // 3. Remove código de produto/EAN no início da linha (ex.: "001 7891000100103 ")
            while (regexCodigoInicio.containsMatchIn(linha)) {
                linha = regexCodigoInicio.replaceFirst(linha, "").trim()
            }

            // 4. Tenta extrair quantidade e unidade
            var quantidade = 1.0
            var unidade = UnidadeMedida.UNIDADE

            val matchQtdUn = regexQtdUnidade.find(linha)
            if (matchQtdUn != null) {
                val qtdStr = matchQtdUn.groupValues[1].replace(",", ".")
                quantidade = qtdStr.toDoubleOrNull() ?: 1.0
                unidade = mapearUnidade(matchQtdUn.groupValues[2])
                linha = linha.removeRange(matchQtdUn.range).trim()
            } else {
                val matchMult = regexMultiplicador.find(linha)
                if (matchMult != null) {
                    quantidade = matchMult.groupValues[1].toDoubleOrNull() ?: 1.0
                    linha = linha.removeRange(matchMult.range).trim()
                }
            }

            // 5. Limpa sobras de pontuação no nome
            val nomeLimpo = linha
                .replace(Regex("""[|•*_=]+"""), " ")
                .replace(Regex("""\s+"""), " ")
                .trim(' ', '-', '.', ',', ':')

            // Ignora linhas que sobraram só com 1-2 letras (provável ruído do OCR)
            if (nomeLimpo.length < 3 || nomeLimpo.none { it.isLetter() }) continue

            val nomeFormatado = nomeLimpo
                .lowercase()
                .split(" ")
                .joinToString(" ") { palavra ->
                    palavra.replaceFirstChar { it.uppercase() }
                }

            val qtdNormalizada = Formatadores.normalizarQuantidade(
                quantidade.coerceAtLeast(if (unidade.ehFracionada) 0.1 else 1.0),
                unidade
            )

            resultado.add(
                ItemCompra(
                    id = baseId + contador,
                    nome = nomeFormatado,
                    quantidade = qtdNormalizada,
                    unidade = unidade,
                    comprado = true
                )
            )
            contador++
        }

        return resultado
    }

    private fun mapearUnidade(sigla: String): UnidadeMedida {
        return when (sigla.lowercase()) {
            "kg" -> UnidadeMedida.QUILO
            "g", "gr" -> UnidadeMedida.GRAMA
            "l", "lt" -> UnidadeMedida.LITRO
            "ml" -> UnidadeMedida.ML
            "cx" -> UnidadeMedida.CAIXA
            "pct" -> UnidadeMedida.PACOTE
            else -> UnidadeMedida.UNIDADE
        }
    }
}
