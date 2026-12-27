package com.example.organizadorgeladeira.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.organizadorgeladeira.data.model.Compartimento
import com.example.organizadorgeladeira.data.model.EstadoItem
import com.example.organizadorgeladeira.data.model.ItemCompra
import com.example.organizadorgeladeira.data.model.ItemEstoque
import com.example.organizadorgeladeira.data.model.UnidadeMedida
import com.example.organizadorgeladeira.ui.theme.CoresApp
import com.example.organizadorgeladeira.ui.theme.JetBrainsMonoFont
import com.example.organizadorgeladeira.util.Formatadores
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material.icons.filled.Close
import androidx.compose.foundation.lazy.rememberLazyListState

private data class ItemEntradaCompra(
    val compraOriginal: ItemCompra,
    val nome: String,
    val quantidade: Double,
    val unidade: UnidadeMedida,
    val compartimento: Compartimento,
    val estado: EstadoItem = EstadoItem.FECHADO,
    val marca: String = "",
    val validadeTexto: String = "",
    val favorito: Boolean = false,
    val reservado: Boolean = false,
    val motivoReserva: String = "",
    val expandido: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmarCompraScreen(
    itensComprados: List<ItemCompra>,
    compartimentos: List<Compartimento>,
    ultimosCompartimentosPorNome: Map<String, String>,
    onVoltar: () -> Unit,
    onSalvarTudo: (novosItensEstoque: List<ItemEstoque>, comprasOriginais: List<ItemCompra>) -> Unit
) {
    val compartimentoPadrao = compartimentos.firstOrNull() ?: Compartimento.GELADEIRA
    val listState = rememberLazyListState()

    var entradas by remember(itensComprados, compartimentos) {
        mutableStateOf(
            itensComprados.map { compra ->
                val chave = Formatadores.normalizarNome(compra.nome)
                val idUltimoComp = ultimosCompartimentosPorNome[chave]
                val compInicial = compartimentos.find { it.id == idUltimoComp } ?: compartimentoPadrao
                ItemEntradaCompra(
                    compraOriginal = compra,
                    nome = compra.nome,
                    quantidade = compra.quantidade,
                    unidade = compra.unidade,
                    compartimento = compInicial,
                    marca = compra.marca ?: ""
                )
            }
        )
    }

    Scaffold(
        containerColor = CoresApp.Fundo,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CoresApp.Superficie,
                    titleContentColor = CoresApp.TextoPrincipal
                ),
                title = {
                    Text(
                        text = "Confirmar compra (${entradas.size})",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onVoltar) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar",
                            tint = CoresApp.TextoPrincipal
                        )
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = CoresApp.Superficie,
                modifier = Modifier.navigationBarsPadding()
            ) {
                Button(
                    onClick = {
                        val agora = System.currentTimeMillis()
                        val novosItens = entradas.mapIndexed { idx, e ->
                            val dataCong = if (e.estado == EstadoItem.CONGELADO) agora else null
                            ItemEstoque(
                                id = agora + idx,
                                nome = e.nome.trim().replace(Regex("\\s+"), " "),
                                marca = e.marca.trim().ifEmpty { null },
                                compartimento = e.compartimento,
                                quantidade = Formatadores.normalizarQuantidade(e.quantidade, e.unidade),
                                unidade = e.unidade,
                                dataValidade = Formatadores.parseDataFlexivel(e.validadeTexto),
                                dataCongelado = dataCong,
                                estado = e.estado,
                                favorito = e.favorito,
                                ultimaQuantidadeCompra = Formatadores.normalizarQuantidade(e.quantidade, e.unidade),
                                reservado = e.reservado,
                                motivoReserva = e.motivoReserva.trim().ifEmpty { null }
                            )
                        }
                        onSalvarTudo(novosItens, entradas.map { it.compraOriginal })
                    },
                    enabled = entradas.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = CoresApp.AzulPrincipal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text("Salvar tudo no estoque (${entradas.size})")
                }
            }
        }

    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            state = listState,
        ) {
            itemsIndexed(entradas, key = { _, e -> e.compraOriginal.id }) { index, entrada ->
                var menuComp by remember { mutableStateOf(false) }
                var menuEstado by remember { mutableStateOf(false) }
                var menuUnidade by remember { mutableStateOf(false) }

                val passo = if (entrada.unidade == UnidadeMedida.GRAMA || entrada.unidade == UnidadeMedida.ML) {
                    50.0
                } else if (entrada.unidade.ehFracionada) {
                    0.5
                } else {
                    1.0
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = CoresApp.CardFundo)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entrada.nome,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CoresApp.TextoPrincipal
                                )
                                if (entrada.marca.isNotBlank()) {
                                    Text(
                                        text = entrada.marca,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CoresApp.TextoSecundario
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        entradas = entradas.filterIndexed { i, _ -> i != index }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Remover item",
                                        tint = CoresApp.VermelhoErro
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        entradas = entradas.toMutableList().also {
                                            it[index] = entrada.copy(expandido = !entrada.expandido)
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (entrada.expandido) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                        contentDescription = if (entrada.expandido) "Ocultar detalhes" else "Editar detalhes",
                                        tint = CoresApp.AzulTitulo
                                    )
                                }
                            }
                        }

                        // Controle rápido de quantidade + Compartimento
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        val novaQtd = Formatadores.normalizarQuantidade(
                                            (entrada.quantidade - passo).coerceAtLeast(passo),
                                            entrada.unidade
                                        )
                                        entradas = entradas.toMutableList().also {
                                            it[index] = entrada.copy(quantidade = novaQtd)
                                        }
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Remove,
                                        contentDescription = "Diminuir",
                                        tint = CoresApp.TextoPrincipal
                                    )
                                }

                                Text(
                                    text = Formatadores.formatarQuantidade(entrada.quantidade, entrada.unidade),
                                    fontFamily = JetBrainsMonoFont,
                                    fontWeight = FontWeight.SemiBold,
                                    color = CoresApp.TextoPrincipal
                                )

                                IconButton(
                                    onClick = {
                                        val novaQtd = Formatadores.normalizarQuantidade(
                                            entrada.quantidade + passo,
                                            entrada.unidade
                                        )
                                        entradas = entradas.toMutableList().also {
                                            it[index] = entrada.copy(quantidade = novaQtd)
                                        }
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Aumentar",
                                        tint = CoresApp.AzulTitulo
                                    )
                                }
                            }

                            ExposedDropdownMenuBox(
                                expanded = menuComp,
                                onExpandedChange = { menuComp = !menuComp },
                                modifier = Modifier.widthIn(min = 140.dp, max = 180.dp)
                            ) {
                                OutlinedTextField(
                                    value = entrada.compartimento.label,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Local") },
                                    singleLine = true,
                                    modifier = Modifier.menuAnchor()
                                )
                                ExposedDropdownMenu(
                                    expanded = menuComp,
                                    onDismissRequest = { menuComp = false }
                                ) {
                                    compartimentos.forEach { comp ->
                                        DropdownMenuItem(
                                            text = { Text(comp.label) },
                                            onClick = {
                                                entradas = entradas.toMutableList().also {
                                                    it[index] = entrada.copy(compartimento = comp)
                                                }
                                                menuComp = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Detalhes opcionais (Validade, Marca, Estado, Favorito, Reserva)
                        if (entrada.expandido) {
                            HorizontalDivider(color = CoresApp.BordaSutil)

                            ExposedDropdownMenuBox(
                                expanded = menuUnidade,
                                onExpandedChange = { menuUnidade = !menuUnidade },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = entrada.unidade.label,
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
                                                val novaQtd = Formatadores.normalizarQuantidade(
                                                    entrada.quantidade,
                                                    op
                                                )
                                                entradas = entradas.toMutableList().also {
                                                    it[index] = entrada.copy(
                                                        unidade = op,
                                                        quantidade = novaQtd
                                                    )
                                                }
                                                menuUnidade = false
                                            }
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = entrada.nome,
                                onValueChange = { novo ->
                                    entradas = entradas.toMutableList().also {
                                        it[index] = entrada.copy(nome = novo)
                                    }
                                },
                                label = { Text("Nome do produto") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = entrada.marca,
                                onValueChange = { novo ->
                                    entradas = entradas.toMutableList().also {
                                        it[index] = entrada.copy(marca = novo)
                                    }
                                },
                                label = { Text("Marca (opcional)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = entrada.validadeTexto,
                                onValueChange = { novo ->
                                    entradas = entradas.toMutableList().also {
                                        it[index] = entrada.copy(validadeTexto = novo.filter { c -> c.isDigit() }.take(8))
                                    }
                                },
                                label = { Text("Validade dd/mm/aaaa (opcional)") },
                                visualTransformation = Formatadores.mascaraDataVisual,
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth()
                            )

                            ExposedDropdownMenuBox(
                                expanded = menuEstado,
                                onExpandedChange = { menuEstado = !menuEstado },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                OutlinedTextField(
                                    value = entrada.estado.label,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Estado") },
                                    modifier = Modifier.menuAnchor().fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = menuEstado,
                                    onDismissRequest = { menuEstado = false }
                                ) {
                                    EstadoItem.entries.forEach { st ->
                                        DropdownMenuItem(
                                            text = { Text(st.label) },
                                            onClick = {
                                                entradas = entradas.toMutableList().also {
                                                    it[index] = entrada.copy(estado = st)
                                                }
                                                menuEstado = false
                                            }
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        entradas = entradas.toMutableList().also {
                                            it[index] = entrada.copy(favorito = !entrada.favorito)
                                        }
                                    },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Favorito", color = CoresApp.TextoPrincipal)
                                Switch(
                                    checked = entrada.favorito,
                                    onCheckedChange = { novo ->
                                        entradas = entradas.toMutableList().also {
                                            it[index] = entrada.copy(favorito = novo)
                                        }
                                    }
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        entradas = entradas.toMutableList().also {
                                            it[index] = entrada.copy(reservado = !entrada.reservado)
                                        }
                                    },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Item reservado?", color = CoresApp.TextoPrincipal)
                                Switch(
                                    checked = entrada.reservado,
                                    onCheckedChange = { novo ->
                                        entradas = entradas.toMutableList().also {
                                            it[index] = entrada.copy(reservado = novo)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
