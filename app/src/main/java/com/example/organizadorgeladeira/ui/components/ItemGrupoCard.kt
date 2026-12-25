package com.example.organizadorgeladeira.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import com.example.organizadorgeladeira.data.model.EstadoItem
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.organizadorgeladeira.data.model.Compartimento
import com.example.organizadorgeladeira.data.model.ItemEstoque
import com.example.organizadorgeladeira.data.model.UnidadeMedida
import com.example.organizadorgeladeira.util.Formatadores

@Composable
fun ItemGrupoCard(
    lotes: List<ItemEstoque>,
    compartimentosComItem: List<Compartimento>,
    outrosCompartimentos: List<Compartimento>,
    onAlterarQuantidade: (ItemEstoque, Double) -> Unit,
    onTrocarUnidade: (ItemEstoque, UnidadeMedida) -> Unit,
    onTrocarEstado: (ItemEstoque, EstadoItem) -> Unit,
    onToggleFavorito: (ItemEstoque) -> Unit,
    onMoverPara: (ItemEstoque, Compartimento) -> Unit,
    onExcluir: (ItemEstoque) -> Unit,
    onEditarItem: (ItemEstoque) -> Unit,
    ) {
    var expandido by remember { mutableStateOf(false) }

    val base = lotes.first()
    val unidadeExibicao = base.unidade
    val quantidadeTotal = lotes.sumOf { lote ->
        lote.unidade.converterPara(lote.quantidade, unidadeExibicao)
    }
    val totalNormalizado = Formatadores.normalizarQuantidade(quantidadeTotal, unidadeExibicao)
    val zerado = totalNormalizado <= 0.0
    val alertaAmarelo = zerado && compartimentosComItem.isNotEmpty()
    val algumFavorito = lotes.any { it.favorito }

    val corAmareloFundo = Color(0xFFFFF8E1)
    val corAmareloBorda = Color(0xFFFBC02D)
    val corAmareloTexto = Color(0xFF9E6B00)

    Column(modifier = Modifier.fillMaxWidth()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .clickable { expandido = !expandido },
            colors = when {
                alertaAmarelo -> CardDefaults.cardColors(containerColor = corAmareloFundo)
                zerado -> CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                else -> CardDefaults.cardColors()
            },
            border = when {
                alertaAmarelo -> BorderStroke(1.dp, corAmareloBorda)
                zerado -> BorderStroke(1.dp, MaterialTheme.colorScheme.error)
                else -> null
            },
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (algumFavorito) {
                            Text(
                                text = "★",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = base.nome,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (zerado) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        text = "${lotes.size} lotes • ${if (expandido) "ocultar" else "ver detalhes"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (alertaAmarelo) {
                        val nomes = compartimentosComItem.joinToString(", ") { it.label }
                        Text(
                            text = "Disponível em: $nomes",
                            style = MaterialTheme.typography.bodySmall,
                            color = corAmareloTexto,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Text(
                    text = Formatadores.formatarQuantidade(totalNormalizado, unidadeExibicao),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (zerado) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            }
        }

        if (expandido) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp)
            ) {
                lotes.forEach { lote ->
                    val passo = when (lote.unidade) {
                        UnidadeMedida.QUILO, UnidadeMedida.LITRO -> 0.25
                        UnidadeMedida.GRAMA, UnidadeMedida.ML -> 50.0
                        else -> 1.0
                    }

                    ItemCard(
                        item = lote,
                        compartimentosComItem = compartimentosComItem,
                        outrosCompartimentos = outrosCompartimentos,
                        onAumentar = { onAlterarQuantidade(lote, passo) },
                        onDiminuir = { onAlterarQuantidade(lote, -passo) },
                        onAlterarPor = { delta -> onAlterarQuantidade(lote, delta) },
                        onTrocarUnidade = { nova -> onTrocarUnidade(lote, nova) },
                        onTrocarEstado = { st -> onTrocarEstado(lote, st) },
                        onToggleFavorito = { onToggleFavorito(lote) },
                        onEditarItem = onEditarItem,
                        onMoverPara = { destino -> onMoverPara(lote, destino) },
                        onExcluir = { onExcluir(lote) }
                    )
                }
            }
        }
    }
}
