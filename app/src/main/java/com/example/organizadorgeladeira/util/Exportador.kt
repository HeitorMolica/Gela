package com.example.organizadorgeladeira.util

import android.content.Context
import android.content.Intent
import com.example.organizadorgeladeira.data.model.Compartimento
import com.example.organizadorgeladeira.data.model.ItemCompra
import com.example.organizadorgeladeira.data.model.ItemEstoque
import org.json.JSONArray
import org.json.JSONObject

object Exportador {

    fun formatarListaComprasTexto(lista: List<ItemCompra>): String {
        if (lista.isEmpty()) return "Lista de compras vazia."
        return buildString {
            appendLine("🛒 *Lista de Compras*")
            appendLine()
            lista.forEach { item ->
                val qtd = Formatadores.formatarQuantidade(item.quantidade, item.unidade)
                val marca = if (!item.marca.isNullOrBlank()) " (${item.marca})" else ""
                appendLine("• $qtd — ${item.nome}$marca")
            }
        }.trim()
    }

    fun formatarEstoqueTexto(
        compartimentos: List<Compartimento>,
        itens: List<ItemEstoque>
    ): String {
        if (compartimentos.isEmpty() && itens.isEmpty()) return "Estoque vazio."
        return buildString {
            appendLine("📦 *Estoque da Cozinha*")
            compartimentos.forEach { comp ->
                val doComp = itens.filter { it.compartimento.id == comp.id }
                appendLine()
                appendLine("*${comp.label}* (${doComp.size})")
                if (doComp.isEmpty()) {
                    appendLine("  (vazio)")
                } else {
                    doComp.forEach { item ->
                        val qtd = Formatadores.formatarQuantidade(item.quantidade, item.unidade)
                        val valStr = Formatadores.formatarData(item.dataValidade)?.let { " • Val: $it" } ?: ""
                        appendLine("  • $qtd — ${item.nome}$valStr")
                    }
                }
            }
        }.trim()
    }

    fun gerarBackupJson(
        compartimentos: List<Compartimento>,
        itensEstoque: List<ItemEstoque>,
        listaCompras: List<ItemCompra>
    ): String {
        val root = JSONObject()

        val compsArr = JSONArray()
        compartimentos.forEach { c ->
            compsArr.put(JSONObject().put("id", c.id).put("label", c.label))
        }
        root.put("compartimentos", compsArr)

        val estArr = JSONArray()
        itensEstoque.forEach { i ->
            estArr.put(
                JSONObject()
                    .put("id", i.id)
                    .put("nome", i.nome)
                    .put("marca", i.marca ?: JSONObject.NULL)
                    .put("compartimentoId", i.compartimento.id)
                    .put("compartimentoLabel", i.compartimento.label)
                    .put("quantidade", i.quantidade)
                    .put("unidade", i.unidade.name)
                    .put("estado", i.estado.name)
                    .put("dataValidade", i.dataValidade ?: JSONObject.NULL)
                    .put("dataCongelado", i.dataCongelado ?: JSONObject.NULL)
                    .put("favorito", i.favorito)
                    .put("reservado", i.reservado)
                    .put("motivoReserva", i.motivoReserva ?: JSONObject.NULL)
            )
        }
        root.put("itensEstoque", estArr)

        val compArr = JSONArray()
        listaCompras.forEach { c ->
            compArr.put(
                JSONObject()
                    .put("id", c.id)
                    .put("nome", c.nome)
                    .put("quantidade", c.quantidade)
                    .put("unidade", c.unidade.name)
                    .put("marca", c.marca ?: JSONObject.NULL)
            )
        }
        root.put("listaCompras", compArr)

        return root.toString(2)
    }

    fun compartilharTexto(context: Context, titulo: String, conteudo: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, titulo)
            putExtra(Intent.EXTRA_TEXT, conteudo)
        }
        context.startActivity(Intent.createChooser(intent, titulo))
    }
}
