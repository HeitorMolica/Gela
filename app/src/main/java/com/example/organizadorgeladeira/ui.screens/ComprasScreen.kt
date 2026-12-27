package com.example.organizadorgeladeira.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.ui.platform.LocalContext
import com.example.organizadorgeladeira.util.Exportador
import androidx.compose.runtime.*
import androidx.compose.foundation.clickable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.organizadorgeladeira.data.model.ItemCompra
import com.example.organizadorgeladeira.data.model.ItemEstoque
import com.example.organizadorgeladeira.data.model.UnidadeMedida
import com.example.organizadorgeladeira.util.Formatadores
import com.example.organizadorgeladeira.ui.theme.CoresApp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Close
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.DocumentScanner
import com.example.organizadorgeladeira.ui.components.LeitorReciboDialog
import com.example.organizadorgeladeira.util.ParserRecibo
import androidx.compose.foundation.lazy.rememberLazyListState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComprasScreen(
    listaCompras: List<ItemCompra>,
    sugestoesZerados: List<ItemEstoque>,
    onAdicionarCompra: (ItemCompra) -> Unit,
    onEditarCompra: (ItemCompra) -> Unit,
    onRemoverCompra: (ItemCompra) -> Unit,
    onAlternarComprado: (ItemCompra) -> Unit,
    onConfirmarCompra: () -> Unit,
    onDispensarSugestao: (ItemEstoque) -> Unit,
    onReciboLido: (List<ItemCompra>) -> Unit = {}

) {
    var nome by remember { mutableStateOf("") }
    var marca by remember { mutableStateOf("") }
    var qtdTexto by remember { mutableStateOf("1") }
    var unidade by remember { mutableStateOf(UnidadeMedida.UNIDADE) }
    var menuUnidade by remember { mutableStateOf(false) }
    var itemParaExcluir by remember { mutableStateOf<ItemCompra?>(null) }
    var itemEditando by remember { mutableStateOf<ItemCompra?>(null) }
    var mostrarSugestoes by remember { mutableStateOf(false) }
    var mostrarLeitorRecibo by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    var scrollPendente by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    val context = LocalContext.current
    val listaOrdenada = remember(listaCompras) {
        listaCompras.sortedBy { it.comprado }
    }
    val qtdComprados = listaCompras.count { it.comprado }

    LaunchedEffect(listaOrdenada) {
        scrollPendente?.let { (idx, offset) ->
            listState.scrollToItem(idx, offset)
            scrollPendente = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Lista de Compras", style = MaterialTheme.typography.headlineSmall)
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { mostrarLeitorRecibo = true }) {
                    Icon(
                        imageVector = Icons.Default.DocumentScanner,
                        contentDescription = "Ler recibo",
                        tint = CoresApp.AzulTitulo
                    )
                }
                if (listaCompras.isNotEmpty()) {
                    IconButton(
                        onClick = {
                            val texto = Exportador.formatarListaComprasTexto(listaCompras)
                            Exportador.compartilharTexto(context, "Lista de Compras", texto)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Compartilhar lista",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }

        }


        if (sugestoesZerados.isNotEmpty()) {
            Text(
                text = if (mostrarSugestoes) "Sugestões ▲" else "Sugestões (${sugestoesZerados.size}) ▼",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { mostrarSugestoes = !mostrarSugestoes }
                    .padding(vertical = 4.dp)
            )

            if (mostrarSugestoes) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sugestoesZerados.forEach { item ->
                        InputChip(
                            selected = false,
                            onClick = {
                                nome = item.nome
                                marca = item.marca ?: ""
                                unidade = item.unidade
                                qtdTexto = if (item.unidade.ehFracionada) {
                                    item.ultimaQuantidadeCompra.toString()
                                } else {
                                    item.ultimaQuantidadeCompra.toLong().toString()
                                }
                            },
                            label = {
                                Text(if (item.favorito) "★ ${item.nome}" else item.nome)
                            },
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Remover sugestão ${item.nome}",
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable { onDispensarSugestao(item) }
                                )
                            }
                        )
                    }
                }
            }

        }


        OutlinedTextField(
            value = nome,
            onValueChange = { nome = it },
            label = { Text("Nome do item") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = marca,
            onValueChange = { marca = it },
            label = { Text("Marca (opcional)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = qtdTexto,
                onValueChange = { novo ->
                    qtdTexto = if (unidade.ehFracionada) novo else novo.filter { it.isDigit() }
                },
                label = { Text("Qtd") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (unidade.ehFracionada) KeyboardType.Decimal else KeyboardType.Number
                ),
                modifier = Modifier.weight(1f)
            )

            ExposedDropdownMenuBox(
                expanded = menuUnidade,
                onExpandedChange = { menuUnidade = !menuUnidade },
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = unidade.sigla,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Unidade") },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = menuUnidade,
                    onDismissRequest = { menuUnidade = false }
                ) {
                    UnidadeMedida.entries.forEach { op ->
                        DropdownMenuItem(
                            text = { Text(op.label) },
                            onClick = {
                                unidade = op
                                if (!op.ehFracionada) {
                                    qtdTexto = qtdTexto.filter { it.isDigit() }.ifEmpty { "1" }
                                }
                                menuUnidade = false
                            }
                        )
                    }
                }
            }

            Button(
                onClick = {
                    val qtdBruta = qtdTexto.replace(",", ".").toDoubleOrNull() ?: 0.0
                    val qtdValida = Formatadores.normalizarQuantidade(qtdBruta, unidade)
                    if (nome.isNotBlank() && qtdValida > 0.0) {
                        onAdicionarCompra(
                            ItemCompra(
                                nome = nome.trim(),
                                quantidade = qtdValida,
                                unidade = unidade,
                                marca = marca.trim().ifEmpty { null }
                            )
                        )
                        nome = ""
                        marca = ""
                        qtdTexto = "1"
                    }
                }
            ) {
                Text("+")
            }
        }

        if (listaCompras.isEmpty()) {
            Text(
                text = "Nenhum item na lista.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(listaOrdenada, key = { it.id }) { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { itemEditando = item },
                        colors = CardDefaults.cardColors(
                            containerColor = if (item.comprado) CoresApp.SucessoFundo else CoresApp.CardFundo
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.nome,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (item.comprado) CoresApp.SucessoTexto else CoresApp.TextoPrincipal
                                )
                                Text(
                                    text = Formatadores.formatarQuantidade(item.quantidade, item.unidade),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (item.comprado) CoresApp.SucessoTexto.copy(alpha = 0.8f) else CoresApp.TextoSecundario
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        scrollPendente = listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset
                                        onAlternarComprado(item)
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = if (item.comprado) "Desmarcar comprado" else "Marcar como comprado",
                                        tint = if (item.comprado) CoresApp.SucessoTexto else CoresApp.TextoSecundario
                                    )
                                }

                                IconButton(onClick = { itemParaExcluir = item }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Remover",
                                        tint = CoresApp.VermelhoErro
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (qtdComprados > 0) {
            Button(
                onClick = onConfirmarCompra,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CoresApp.AzulPrincipal,
                    contentColor = CoresApp.TextoPrincipal
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Text("Confirmar compra ($qtdComprados)")
            }
        }


        if (itemParaExcluir != null) {
            val alvo = itemParaExcluir!!
            AlertDialog(
                onDismissRequest = { itemParaExcluir = null },
                containerColor = CoresApp.CardFundo,
                title = {
                    Text(
                        text = "Remover da lista?",
                        color = CoresApp.TextoPrincipal
                    )
                },
                text = {
                    Text(
                        text = "Tem certeza que deseja remover \"${alvo.nome}\" da lista de compras?",
                        color = CoresApp.TextoSecundario
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            onRemoverCompra(alvo)
                            itemParaExcluir = null
                        }
                    ) {
                        Text("Remover", color = CoresApp.VermelhoErro)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { itemParaExcluir = null }) {
                        Text("Cancelar", color = CoresApp.AzulTitulo)
                    }
                }
            )
        }
        if (mostrarLeitorRecibo) {
            LeitorReciboDialog(
                onTextoLido = { textoBruto ->
                    mostrarLeitorRecibo = false
                    val itensExtraidos = ParserRecibo.extrairItens(textoBruto)
                    if (itensExtraidos.isNotEmpty()) {
                        onReciboLido(itensExtraidos)
                    }
                },
                onFechar = { mostrarLeitorRecibo = false }
            )
        }

    }

    itemEditando?.let { original ->
        var nomeEdit by remember(original.id) { mutableStateOf(original.nome) }
        var marcaEdit by remember(original.id) { mutableStateOf(original.marca ?: "") }
        var qtdEdit by remember(original.id) {
            mutableStateOf(
                if (original.unidade.ehFracionada) original.quantidade.toString()
                else original.quantidade.toLong().toString()
            )
        }
        var unidadeEdit by remember(original.id) { mutableStateOf(original.unidade) }
        var menuUnidadeEdit by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { itemEditando = null },
            title = { Text("Editar item da lista") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nomeEdit,
                        onValueChange = { nomeEdit = it },
                        label = { Text("Nome") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = marcaEdit,
                        onValueChange = { marcaEdit = it },
                        label = { Text("Marca (opcional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = qtdEdit,
                            onValueChange = { novo ->
                                qtdEdit = if (unidadeEdit.ehFracionada) novo else novo.filter { it.isDigit() }
                            },
                            label = { Text("Qtd") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = if (unidadeEdit.ehFracionada) KeyboardType.Decimal else KeyboardType.Number
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        ExposedDropdownMenuBox(
                            expanded = menuUnidadeEdit,
                            onExpandedChange = { menuUnidadeEdit = !menuUnidadeEdit },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = unidadeEdit.sigla,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Unidade") },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = menuUnidadeEdit,
                                onDismissRequest = { menuUnidadeEdit = false }
                            ) {
                                UnidadeMedida.entries.forEach { op ->
                                    DropdownMenuItem(
                                        text = { Text(op.label) },
                                        onClick = {
                                            unidadeEdit = op
                                            if (!op.ehFracionada) {
                                                qtdEdit = qtdEdit.filter { it.isDigit() }.ifEmpty { "1" }
                                            }
                                            menuUnidadeEdit = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val qtdBruta = qtdEdit.replace(",", ".").toDoubleOrNull() ?: 0.0
                    val qtdValida = Formatadores.normalizarQuantidade(qtdBruta, unidadeEdit)
                    if (nomeEdit.isNotBlank() && qtdValida > 0.0) {
                        onEditarCompra(
                            original.copy(
                                nome = nomeEdit.trim(),
                                marca = marcaEdit.trim().ifEmpty { null },
                                quantidade = qtdValida,
                                unidade = unidadeEdit
                            )
                        )
                        itemEditando = null
                    }
                }) {
                    Text("Salvar")
                }
            },
            dismissButton = {
                TextButton(onClick = { itemEditando = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
