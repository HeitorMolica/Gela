package com.example.organizadorgeladeira.ui.components

import com.example.organizadorgeladeira.ui.theme.CoresApp
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.filled.AcUnit
import com.example.organizadorgeladeira.ui.theme.JetBrainsMonoFont
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Warning
import com.example.organizadorgeladeira.data.model.EstadoItem
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DriveFileMove
import androidx.compose.material.icons.filled.Delete
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.organizadorgeladeira.data.model.ItemEstoque
import com.example.organizadorgeladeira.data.model.UnidadeMedida
import com.example.organizadorgeladeira.util.Formatadores
import androidx.compose.ui.graphics.Color
import com.example.organizadorgeladeira.data.model.Compartimento


@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ItemCard(
    item: ItemEstoque,
    compartimentosComItem: List<Compartimento>,
    outrosCompartimentos: List<Compartimento>,
    onAumentar: () -> Unit,
    onDiminuir: () -> Unit,
    onAlterarPor: (Double) -> Unit,
    onTrocarUnidade: (UnidadeMedida) -> Unit,
    onTrocarEstado: (EstadoItem) -> Unit,
    onToggleFavorito: () -> Unit,
    onMoverPara: (Compartimento) -> Unit,
    onEditarItem: (ItemEstoque) -> Unit,
    onExcluir: () -> Unit,
    onSubir: (() -> Unit)? = null,
    onDescer: (() -> Unit)? = null
) {
    var mostrarMenuQtd by remember { mutableStateOf(false) }
    var mostrarMenuMover by remember { mutableStateOf(false) }
    var mostrarMenuUnidade by remember { mutableStateOf(false) }
    var mostrarMenuEstado by remember { mutableStateOf(false) }
    var mostrarDialogoEditar by remember { mutableStateOf(false) }
    var mostrarMenuOrdem by remember { mutableStateOf(false) }
    val diasVencer = Formatadores.diasParaVencer(item.dataValidade)
    val vencido = diasVencer != null && diasVencer < 0
    val prestesAVencer = diasVencer != null && diasVencer in 0..3
    val dataCongeladoTexto = Formatadores.formatarData(item.dataCongelado)
    var modoSomar by remember { mutableStateOf(true) }
    var textoCustom by remember { mutableStateOf("") }

    val zerado = item.quantidade <= 0.0
    val alertaAmarelo = zerado && compartimentosComItem.isNotEmpty()
    val corAmareloFundo = CoresApp.AmareloFundo
    val corAmareloBorda = CoresApp.AmareloAlerta
    val corAmareloTexto = CoresApp.AmareloAlerta


    val qtdTexto = Formatadores.formatarQuantidade(item.quantidade, item.unidade)
    val validadeTexto = Formatadores.formatarData(item.dataValidade)


    Box(modifier = Modifier.fillMaxWidth()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .combinedClickable(
                    onClick = {},
                    onLongClick = {
                        if (onSubir != null || onDescer != null) {
                            mostrarMenuOrdem = true
                        }
                    }
                ),
            colors = when {
                alertaAmarelo -> CardDefaults.cardColors(containerColor = corAmareloFundo)
                zerado -> CardDefaults.cardColors(containerColor = CoresApp.VermelhoFundo)
                else -> CardDefaults.cardColors(containerColor = CoresApp.CardFundo)
            },
            border = when {
                alertaAmarelo -> BorderStroke(1.dp, corAmareloBorda)
                zerado -> BorderStroke(1.dp, CoresApp.VermelhoErro)
                else -> BorderStroke(1.dp, CoresApp.BordaSutil)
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
                val iconeEstado = when {
                    vencido -> Icons.Default.ErrorOutline
                    prestesAVencer -> Icons.Default.Warning
                    item.estado == EstadoItem.CONGELADO -> Icons.Default.AcUnit
                    item.estado == EstadoItem.ABERTO -> Icons.Default.LockOpen
                    else -> Icons.Default.Inventory
                }
                val corEstado = when {
                    vencido -> CoresApp.VermelhoErro
                    prestesAVencer -> CoresApp.AmareloAlerta
                    item.estado == EstadoItem.CONGELADO -> CoresApp.CongeladoTexto
                    item.estado == EstadoItem.ABERTO -> CoresApp.AbertoTexto
                    else -> CoresApp.SucessoTexto
                }


                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box {
                        Icon(
                            imageVector = iconeEstado,
                            contentDescription = item.estado.label,
                            tint = corEstado,
                            modifier = Modifier
                                .size(20.dp)
                                .clickable { mostrarMenuEstado = true }
                        )
                        DropdownMenu(
                            expanded = mostrarMenuEstado,
                            onDismissRequest = { mostrarMenuEstado = false }
                        ) {
                            EstadoItem.entries.forEach { st ->
                                DropdownMenuItem(
                                    text = { Text(st.label) },
                                    onClick = {
                                        onTrocarEstado(st)
                                        mostrarMenuEstado = false
                                    }
                                )
                            }
                        }
                    }

                    Text(
                        text = item.nome,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (zerado || vencido) CoresApp.VermelhoErro else CoresApp.TextoPrincipal,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    Text(
                        text = if (item.favorito) "★" else "☆",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (item.favorito) CoresApp.FavoritoTexto else CoresApp.TextoSecundario,
                        modifier = Modifier.clickable { onToggleFavorito() }
                    )
                }

                Text(
                    text = if (validadeTexto != null) "Validade: $validadeTexto" else "Validade: —",
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        vencido -> CoresApp.VermelhoErro
                        prestesAVencer -> CoresApp.AmareloAlerta
                        else -> CoresApp.TextoSecundario
                    }
                )

                if (!item.marca.isNullOrBlank()) {
                    Text(
                        text = "Marca: ${item.marca}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (zerado) CoresApp.VermelhoErro else CoresApp.AzulTitulo
                    )
                }

                if (item.estado == EstadoItem.CONGELADO && dataCongeladoTexto != null) {
                    Text(
                        text = "Congelado em: $dataCongeladoTexto",
                        style = MaterialTheme.typography.bodySmall,
                        color = CoresApp.CongeladoTexto
                    )
                }
                if (vencido) {
                    Text(
                        text = "Vencido",
                        style = MaterialTheme.typography.bodySmall,
                        color = CoresApp.VermelhoErro,
                        fontWeight = FontWeight.Bold
                    )
                } else if (prestesAVencer) {
                    Text(
                        text = "Prestes a vencer (${diasVencer}d)",
                        style = MaterialTheme.typography.bodySmall,
                        color = CoresApp.AmareloAlerta,
                        fontWeight = FontWeight.Medium
                    )
                }


                if (item.reservado) {
                    val textoReserva = if (!item.motivoReserva.isNullOrBlank()) {
                        "Reservado: ${item.motivoReserva}"
                    } else {
                        "Reservado"
                    }
                    Text(
                        text = textoReserva,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (alertaAmarelo) {
                    val nomesCompartimentos = compartimentosComItem.joinToString(", ") { it.label }
                    Text(
                        text = "Disponível em: $nomesCompartimentos",
                        style = MaterialTheme.typography.bodySmall,
                        color = corAmareloTexto,
                        fontWeight = FontWeight.Medium
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (!zerado) {
                        Box {
                            IconButton(onClick = { mostrarMenuMover = true }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.DriveFileMove,
                                    contentDescription = "Mover",
                                    tint = CoresApp.AzulTitulo
                                )
                            }
                            DropdownMenu(
                                expanded = mostrarMenuMover,
                                onDismissRequest = { mostrarMenuMover = false }
                            ) {
                                outrosCompartimentos.forEach { destino ->
                                    DropdownMenuItem(
                                        text = { Text("Para ${destino.label}") },
                                        onClick = {
                                            onMoverPara(destino)
                                            mostrarMenuMover = false
                                        }
                                    )
                                }
                            }
                        }
                        IconButton(onClick = { mostrarDialogoEditar = true }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Editar",
                                tint = CoresApp.TextoSecundario
                            )
                        }

                    }

                    if (zerado) {
                        IconButton(onClick = onExcluir) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Excluir",
                                tint = if (alertaAmarelo) corAmareloTexto else CoresApp.VermelhoErro
                            )
                        }
                    }
                }

            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                BotaoQuantidade(
                    simbolo = "-",
                    onClick = onDiminuir,
                    onLongClick = {
                        modoSomar = false
                        textoCustom = ""
                        mostrarMenuQtd = true
                    }
                )

                Box {
                    TextButton(
                        onClick = { mostrarMenuUnidade = true },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                    ) {
                        Text(
                            text = qtdTexto,
                            style = MaterialTheme.typography.bodyMedium,
                            fontFamily = JetBrainsMonoFont,
                            fontWeight = FontWeight.SemiBold,
                            color = if (zerado) CoresApp.VermelhoErro else CoresApp.TextoPrincipal
                        )

                    }

                    DropdownMenu(
                        expanded = mostrarMenuUnidade,
                        onDismissRequest = { mostrarMenuUnidade = false }
                    ) {
                        item.unidade.unidadesCompativeis().forEach { destino ->
                            DropdownMenuItem(
                                text = { Text(destino.label) },
                                onClick = {
                                    onTrocarUnidade(destino)
                                    mostrarMenuUnidade = false
                                }
                            )
                        }
                    }
                }

                BotaoQuantidade(
                    simbolo = "+",
                    onClick = onAumentar,
                    onLongClick = {
                        modoSomar = true
                        textoCustom = ""
                        mostrarMenuQtd = true
                    }
                )
            }
        }
    }
        DropdownMenu(
            expanded = mostrarMenuOrdem,
            onDismissRequest = { mostrarMenuOrdem = false }
        ) {
            if (onSubir != null) {
                DropdownMenuItem(
                    text = { Text("Mover para cima ↑") },
                    onClick = {
                        onSubir()
                        mostrarMenuOrdem = false
                    }
                )
            }
            if (onDescer != null) {
                DropdownMenuItem(
                    text = { Text("Mover para baixo ↓") },
                    onClick = {
                        onDescer()
                        mostrarMenuOrdem = false
                    }
                )
            }
        }
    }

    if (mostrarMenuQtd) {
        val sinal = if (modoSomar) 1.0 else -1.0
        val prefixo = if (modoSomar) "+" else "-"
        val opcoesRapidas = when (item.unidade) {
            UnidadeMedida.QUILO, UnidadeMedida.LITRO -> listOf(0.25, 0.5, 1.0)
            UnidadeMedida.GRAMA, UnidadeMedida.ML -> listOf(10.0, 50.0, 100.0)
            UnidadeMedida.COLHER_SOPA, UnidadeMedida.XICARA -> listOf(1.0, 2.0, 4.0)
            UnidadeMedida.UNIDADE, UnidadeMedida.PACOTE -> listOf(1.0, 5.0, 10.0)
            UnidadeMedida.UNIDADE, UnidadeMedida.CAIXA -> listOf(1.0, 5.0, 10.0)
        }

        ModalBottomSheet(onDismissRequest = { mostrarMenuQtd = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "${if (modoSomar) "Adicionar" else "Remover"} • ${item.nome}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    opcoesRapidas.forEach { valor ->
                        val rotulo = if (item.unidade.ehFracionada) {
                            "$prefixo${if (valor % 1.0 == 0.0) valor.toInt() else valor} ${item.unidade.sigla}"
                        } else {
                            "$prefixo${valor.toInt()}"
                        }
                        FilledTonalButton(
                            onClick = {
                                onAlterarPor(valor * sinal)
                                mostrarMenuQtd = false
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(rotulo)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = textoCustom,
                        onValueChange = { novoTexto ->
                            textoCustom = if (item.unidade.ehFracionada) {
                                novoTexto
                            } else {
                                novoTexto.filter { it.isDigit() }
                            }
                        },
                        label = { Text("Outro valor (${item.unidade.sigla})") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = if (item.unidade.ehFracionada) {
                                KeyboardType.Decimal
                            } else {
                                KeyboardType.Number
                            }
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val numero = if (item.unidade.ehFracionada) {
                                textoCustom.replace(",", ".").toDoubleOrNull()
                                    ?.takeIf { it.isFinite() && it > 0.0 }
                            } else {
                                textoCustom.toIntOrNull()?.takeIf { it > 0 }?.toDouble()
                            }

                            if (numero != null && numero > 0.0) {
                                onAlterarPor(numero * sinal)
                                mostrarMenuQtd = false
                            }
                        }
                    ) {
                        Text("OK")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (mostrarDialogoEditar) {
        var nomeEdit by remember(item.id) { mutableStateOf(item.nome) }
        var marcaEdit by remember(item.id) { mutableStateOf(item.marca ?: "") }
        var validadeEdit by remember(item.id) { mutableStateOf(Formatadores.timestampParaDigitos(item.dataValidade)) }
        var congeladoEdit by remember(item.id) { mutableStateOf(Formatadores.timestampParaDigitos(item.dataCongelado)) }
        var qtdEdit by remember(item.id) {
            mutableStateOf(
                if (item.unidade.ehFracionada) item.quantidade.toString()
                else item.quantidade.toLong().toString()
            )
        }
        var unidadeEdit by remember(item.id) { mutableStateOf(item.unidade) }
        var estadoEdit by remember(item.id) { mutableStateOf(item.estado) }
        var menuUnidadeEdit by remember { mutableStateOf(false) }
        var menuEstadoEdit by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { mostrarDialogoEditar = false },
            title = { Text("Editar item") },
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
                                                qtdEdit = qtdEdit.filter { it.isDigit() }.ifEmpty { "0" }
                                            }
                                            menuUnidadeEdit = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                    ExposedDropdownMenuBox(
                        expanded = menuEstadoEdit,
                        onExpandedChange = { menuEstadoEdit = !menuEstadoEdit },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = estadoEdit.label,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Estado") },
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = menuEstadoEdit,
                            onDismissRequest = { menuEstadoEdit = false }
                        ) {
                            EstadoItem.entries.forEach { st ->
                                DropdownMenuItem(
                                    text = { Text(st.label) },
                                    onClick = {
                                        estadoEdit = st
                                        menuEstadoEdit = false
                                    }
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = validadeEdit,
                        onValueChange = { validadeEdit = it.filter { c -> c.isDigit() }.take(8) },
                        label = { Text("Validade dd/mm/aaaa") },
                        visualTransformation = Formatadores.mascaraDataVisual,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = congeladoEdit,
                        onValueChange = { congeladoEdit = it.filter { c -> c.isDigit() }.take(8) },
                        label = { Text("Congelado em dd/mm/aaaa") },
                        visualTransformation = Formatadores.mascaraDataVisual,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val qtdBruta = qtdEdit.replace(",", ".").toDoubleOrNull() ?: 0.0
                    val qtdValida = Formatadores.normalizarQuantidade(qtdBruta, unidadeEdit)
                    val dataCongeladoParsed = Formatadores.parseDataFlexivel(congeladoEdit)
                    val estadoFinal = if (dataCongeladoParsed != null) {
                        EstadoItem.CONGELADO
                    } else {
                        estadoEdit
                    }
                    if (nomeEdit.isNotBlank()) {
                        onEditarItem(
                            item.copy(
                                nome = nomeEdit.trim(),
                                marca = marcaEdit.trim().ifEmpty { null },
                                quantidade = qtdValida,
                                unidade = unidadeEdit,
                                estado = estadoFinal,
                                dataValidade = Formatadores.parseDataFlexivel(validadeEdit),
                                dataCongelado = dataCongeladoParsed
                            )
                        )
                        mostrarDialogoEditar = false
                    }
                }) {
                    Text("Salvar")
                }
            },

            dismissButton = {
                TextButton(onClick = { mostrarDialogoEditar = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BotaoQuantidade(
    simbolo: String,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(18.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text = simbolo, style = MaterialTheme.typography.titleMedium)
        }
    }
}
