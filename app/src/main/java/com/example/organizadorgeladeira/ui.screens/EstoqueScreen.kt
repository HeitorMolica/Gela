package com.example.organizadorgeladeira.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import com.example.organizadorgeladeira.data.model.FiltroEstado
import com.example.organizadorgeladeira.util.Formatadores
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.organizadorgeladeira.data.model.Compartimento
import com.example.organizadorgeladeira.data.model.ItemEstoque
import com.example.organizadorgeladeira.data.model.UnidadeMedida
import com.example.organizadorgeladeira.ui.components.ItemCard
import com.example.organizadorgeladeira.ui.components.ItemGrupoCard
import com.example.organizadorgeladeira.data.model.EstadoItem
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import com.example.organizadorgeladeira.data.model.OrdenacaoEstoque



@Composable
fun EstoqueScreen(
    compartimentos: List<Compartimento>,
    itens: List<ItemEstoque>,
    onAdicionarCompartimento: (String) -> Unit,
    onRemoverCompartimento: (Compartimento) -> Unit,
    onAlterarQuantidade: (ItemEstoque, Double) -> Unit,
    onTrocarUnidade: (ItemEstoque, UnidadeMedida) -> Unit,
    onTrocarEstado: (ItemEstoque, EstadoItem) -> Unit,
    onToggleFavorito: (ItemEstoque) -> Unit,
    onEditarItem: (ItemEstoque) -> Unit,
    onMoverOrdem: (ItemEstoque, Boolean) -> Unit,
    onExportarEstoqueTexto: () -> Unit,
    onExportarBackupJson: () -> Unit,
    onMoverItem: (ItemEstoque, Compartimento) -> Unit,
    onExcluirItem: (ItemEstoque) -> Unit
) {
    var abaSelecionada by remember { mutableIntStateOf(0) }
    var mostrarDialogoNovo by remember { mutableStateOf(false) }
    var novoNomeCompartimento by remember { mutableStateOf("") }
    var mostrarDialogoRemover by remember { mutableStateOf(false) }
    var ordenacao by remember { mutableStateOf(OrdenacaoEstoque.MANUAL) }
    var mostrarFiltros by remember { mutableStateOf(false) }
    var textoBusca by remember { mutableStateOf("") }
    var filtroEstado by remember { mutableStateOf(FiltroEstado.TODOS) }

    var mostrarMenuExportar by remember { mutableStateOf(false) }



    val indiceSeguro = abaSelecionada.coerceIn(0, (compartimentos.size - 1).coerceAtLeast(0))
    var irParaUltimaAba by remember { mutableStateOf(false) }
    LaunchedEffect(compartimentos.size) {
        if (irParaUltimaAba) {
            abaSelecionada = (compartimentos.size - 1).coerceAtLeast(0)
            irParaUltimaAba = false
        }
    }

    val compartimentoAtual = compartimentos.getOrNull(indiceSeguro)
    val itensDoCompartimento = if (compartimentoAtual != null) {
        itens.filter { it.compartimento == compartimentoAtual }
    } else {
        emptyList()
    }

    val termoBusca = textoBusca.trim().lowercase()
    val itensFiltrados = itensDoCompartimento.filter { item ->
        val bateBusca = termoBusca.isEmpty() ||
                item.nome.lowercase().contains(termoBusca) ||
                (item.marca?.lowercase()?.contains(termoBusca) == true)

        val diasVencer = Formatadores.diasParaVencer(item.dataValidade)
        val vencido = diasVencer != null && diasVencer < 0

        val bateEstado = when (filtroEstado) {
            FiltroEstado.TODOS -> true
            FiltroEstado.ABERTO -> item.estado == EstadoItem.ABERTO
            FiltroEstado.CONGELADO -> item.estado == EstadoItem.CONGELADO
            FiltroEstado.VENCIDO -> vencido
            FiltroEstado.RESERVADO -> item.reservado
        }

        bateBusca && bateEstado
    }

    val podeReordenar = ordenacao == OrdenacaoEstoque.MANUAL &&
            filtroEstado == FiltroEstado.TODOS &&
            textoBusca.isBlank()


    val gruposBase = itensFiltrados
        .groupBy { it.nome.trim().lowercase() to it.unidade.categoria }
        .values
        .toList()

    val grupos = when (ordenacao) {
        OrdenacaoEstoque.MANUAL -> gruposBase
        OrdenacaoEstoque.ALFABETICA -> gruposBase.sortedBy { it.first().nome.lowercase() }
        OrdenacaoEstoque.QUANTIDADE -> gruposBase.sortedByDescending { lotes ->
            lotes.sumOf { it.unidade.converterPara(it.quantidade, lotes.first().unidade) }
        }
        OrdenacaoEstoque.VALIDADE -> gruposBase.sortedBy { lotes ->
            lotes.mapNotNull { it.dataValidade }.minOrNull() ?: Long.MAX_VALUE
        }
    }


    if (compartimentos.isEmpty() || compartimentoAtual == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Nenhum recipiente cadastrado",
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = {
                novoNomeCompartimento = ""
                mostrarDialogoNovo = true
            }) {
                Text("+ Adicionar recipiente")
            }
        }
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ScrollableTabRow(
                    selectedTabIndex = indiceSeguro,
                    modifier = Modifier.weight(1f),
                    edgePadding = 8.dp
                ) {
                    compartimentos.forEachIndexed { index, compartimento ->
                        Tab(
                            selected = indiceSeguro == index,
                            onClick = { abaSelecionada = index },
                            text = { Text(compartimento.label) }
                        )
                    }
                }

                IconButton(onClick = { mostrarFiltros = !mostrarFiltros }) {
                    Icon(
                        imageVector = Icons.Default.FilterList,
                        contentDescription = "Filtros",
                        tint = if (
                            mostrarFiltros ||
                            ordenacao != OrdenacaoEstoque.MANUAL ||
                            filtroEstado != FiltroEstado.TODOS ||
                            textoBusca.isNotBlank()
                        ) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }

                    )
                }

                Box {
                    IconButton(onClick = { mostrarMenuExportar = true }) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Exportar / Backup",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    DropdownMenu(
                        expanded = mostrarMenuExportar,
                        onDismissRequest = { mostrarMenuExportar = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Compartilhar estoque (Texto)") },
                            onClick = {
                                onExportarEstoqueTexto()
                                mostrarMenuExportar = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Exportar backup (JSON)") },
                            onClick = {
                                onExportarBackupJson()
                                mostrarMenuExportar = false
                            }
                        )
                    }
                }


                IconButton(onClick = {
                    novoNomeCompartimento = ""
                    mostrarDialogoNovo = true
                }) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Novo recipiente"
                    )
                }

                IconButton(onClick = { mostrarDialogoRemover = true }) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Remover recipiente",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            if (mostrarFiltros) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = textoBusca,
                        onValueChange = { textoBusca = it },
                        placeholder = { Text("Buscar por nome ou marca...") },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = "Buscar")
                        },
                        trailingIcon = {
                            if (textoBusca.isNotEmpty()) {
                                IconButton(onClick = { textoBusca = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Limpar")
                                }
                            }
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OrdenacaoEstoque.entries.forEach { op ->
                            FilterChip(
                                selected = ordenacao == op,
                                onClick = { ordenacao = op },
                                label = { Text(op.label) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FiltroEstado.entries.forEach { f ->
                            FilterChip(
                                selected = filtroEstado == f,
                                onClick = { filtroEstado = f },
                                label = { Text(f.label) }
                            )
                        }
                    }
                }
            }



            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(grupos, key = { it.first().id }) { lotes ->
                    val base = lotes.first()
                    val compartimentosComItem = itens
                        .filter { outro ->
                            outro.compartimento != base.compartimento &&
                                    outro.quantidade > 0.0 &&
                                    outro.nome.equals(base.nome, ignoreCase = true)
                        }
                        .map { it.compartimento }
                        .distinct()
                    val outrosCompartimentos = compartimentos.filter { it != base.compartimento }

                    if (lotes.size == 1) {
                        val passo = when (base.unidade) {
                            UnidadeMedida.QUILO, UnidadeMedida.LITRO -> 0.25
                            UnidadeMedida.GRAMA, UnidadeMedida.ML -> 50.0
                            else -> 1.0
                        }

                        ItemCard(
                            item = base,
                            compartimentosComItem = compartimentosComItem,
                            outrosCompartimentos = outrosCompartimentos,
                            onAumentar = { onAlterarQuantidade(base, passo) },
                            onDiminuir = { onAlterarQuantidade(base, -passo) },
                            onAlterarPor = { delta -> onAlterarQuantidade(base, delta) },
                            onTrocarUnidade = { nova -> onTrocarUnidade(base, nova) },
                            onTrocarEstado = { st -> onTrocarEstado(base, st) },
                            onToggleFavorito = { onToggleFavorito(base) },
                            onMoverPara = { destino -> onMoverItem(base, destino) },
                            onEditarItem = onEditarItem,
                            onExcluir = { onExcluirItem(base) },
                            onSubir = if (podeReordenar) {
                                { onMoverOrdem(base, true) }
                            } else null,
                            onDescer = if (podeReordenar) {
                                { onMoverOrdem(base, false) }
                            } else null

                        )
                    } else {
                        ItemGrupoCard(
                            lotes = lotes,
                            compartimentosComItem = compartimentosComItem,
                            outrosCompartimentos = outrosCompartimentos,
                            onAlterarQuantidade = onAlterarQuantidade,
                            onTrocarUnidade = onTrocarUnidade,
                            onTrocarEstado = onTrocarEstado,
                            onToggleFavorito = onToggleFavorito,
                            onMoverPara = onMoverItem,
                            onEditarItem = onEditarItem,
                            onExcluir = onExcluirItem
                        )
                    }
                }
            }
        }
    }


    if (mostrarDialogoNovo) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoNovo = false },
            title = { Text("Novo compartimento") },
            text = {
                OutlinedTextField(
                    value = novoNomeCompartimento,
                    onValueChange = { novoNomeCompartimento = it },
                    label = { Text("Nome do recipiente") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    val limpo = novoNomeCompartimento.trim()
                    if (limpo.isNotEmpty() && compartimentos.none { it.label.equals(limpo, ignoreCase = true) }) {
                        onAdicionarCompartimento(limpo)
                        irParaUltimaAba = true
                        mostrarDialogoNovo = false
                    }
                }) {
                    Text("Adicionar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoNovo = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (mostrarDialogoRemover && compartimentoAtual != null) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoRemover = false },
            title = { Text("Remover compartimento") },
            text = {
                val aviso = if (itensFiltrados.isNotEmpty()) {
                    "\"${compartimentoAtual.label}\" possui ${itensFiltrados.size} item(ns). Ao remover, esses itens também serão excluídos."
                } else {
                    "Deseja remover \"${compartimentoAtual.label}\"?"
                }
                Text(aviso)
            },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        onRemoverCompartimento(compartimentoAtual)
                        abaSelecionada = 0
                        mostrarDialogoRemover = false
                    }
                ) {
                    Text("Remover")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoRemover = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
