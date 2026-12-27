package com.example.organizadorgeladeira.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.icons.filled.QrCodeScanner
import com.example.organizadorgeladeira.ui.components.LeitorCodigoBarrasDialog
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.organizadorgeladeira.data.model.Compartimento
import com.example.organizadorgeladeira.data.model.EstadoItem
import com.example.organizadorgeladeira.data.model.ItemCompra
import com.example.organizadorgeladeira.data.model.ItemEstoque
import com.example.organizadorgeladeira.data.model.UnidadeMedida
import com.example.organizadorgeladeira.ui.theme.CoresApp
import com.example.organizadorgeladeira.util.Formatadores
import androidx.compose.material.icons.filled.Close

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdicionarScreen(
    compartimentos: List<Compartimento>,
    sugestoesRapidas: List<ItemCompra>,
    itensRecentes: List<ItemCompra>,
    itemPreenchido: ItemCompra? = null,
    onSalvarItem: (ItemEstoque) -> Unit,
    onBuscarPorCodigoBarras: (String) -> ItemEstoque? = { null },
    favoritos: List<ItemCompra>,
    onAdicionarNaListaCompras: (ItemCompra) -> Unit,
    onRemoverRecente: (ItemCompra) -> Unit = {}
    ) {
    var nome by remember { mutableStateOf("") }
    var marca by remember { mutableStateOf("") }
    var codigoBarras by remember { mutableStateOf("") }
    var validadeTexto by remember { mutableStateOf("") }
    var quantidadeTexto by remember { mutableStateOf("1") }
    var compartimento by remember(compartimentos) {
        mutableStateOf(compartimentos.firstOrNull() ?: Compartimento.GELADEIRA)
    }
    var dataCongeladoTexto by remember { mutableStateOf("") }

    var unidade by remember { mutableStateOf(UnidadeMedida.UNIDADE) }
    var estado by remember { mutableStateOf(EstadoItem.FECHADO) }
    var favorito by remember { mutableStateOf(false) }
    var reservado by remember { mutableStateOf(false) }
    var motivoReserva by remember { mutableStateOf("") }
    var mostrarAvancado by remember { mutableStateOf(false) }
    var mostrarScanner by remember { mutableStateOf(false) }
    var avisoCodigoNovo by remember { mutableStateOf(false) }
    var mostrarSugestoes by remember { mutableStateOf(false) }
    var mostrarRecentes by remember { mutableStateOf(false) }
    var mostrarFavoritos by remember { mutableStateOf(false) }
    var menuCompartimento by remember { mutableStateOf(false) }
    var menuUnidade by remember { mutableStateOf(false) }
    var menuEstado by remember { mutableStateOf(false) }

    LaunchedEffect(itemPreenchido) {
        if (itemPreenchido != null) {
            nome = itemPreenchido.nome
            marca = itemPreenchido.marca ?: ""
            unidade = itemPreenchido.unidade
            quantidadeTexto = if (itemPreenchido.unidade.ehFracionada) {
                itemPreenchido.quantidade.toString()
            } else {
                itemPreenchido.quantidade.toLong().toString()
            }
            if (!itemPreenchido.marca.isNullOrBlank()) {
                mostrarAvancado = true
            }
        }
    }

    val nomePreenchido = nome.isNotBlank()
    val qtdBrutaAtual = quantidadeTexto.replace(",", ".").toDoubleOrNull() ?: 0.0
    val qtdValidaAtual = Formatadores.normalizarQuantidade(qtdBrutaAtual, unidade)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Adicionar item", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            value = nome,
            onValueChange = { nome = it },
            label = { Text("Nome do produto") },
            singleLine = true,
            trailingIcon = {
                IconButton(onClick = { mostrarScanner = true }) {
                    Icon(
                        imageVector = Icons.Default.QrCodeScanner,
                        contentDescription = "Escanear código de barras",
                        tint = CoresApp.AzulTitulo
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        if (avisoCodigoNovo && codigoBarras.isNotBlank()) {
            Text(
                text = "Código $codigoBarras ainda não cadastrado. Preencha o nome uma vez para vinculá-lo.",
                style = MaterialTheme.typography.bodySmall,
                color = CoresApp.AzulTitulo
            )
        }



        if (nomePreenchido) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = quantidadeTexto,
                    onValueChange = { novo ->
                        quantidadeTexto = if (unidade.ehFracionada) novo else novo.filter { it.isDigit() }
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
                                        quantidadeTexto = quantidadeTexto.filter { it.isDigit() }.ifEmpty { "1" }
                                    }
                                    menuUnidade = false
                                }
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExposedDropdownMenuBox(
                    expanded = menuCompartimento,
                    onExpandedChange = { menuCompartimento = !menuCompartimento },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = compartimento.label,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Compartimento") },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = menuCompartimento,
                        onDismissRequest = { menuCompartimento = false }
                    ) {
                        compartimentos.forEach { op ->
                            DropdownMenuItem(
                                text = { Text(op.label) },
                                onClick = {
                                    compartimento = op
                                    menuCompartimento = false
                                }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = menuEstado,
                    onExpandedChange = { menuEstado = !menuEstado },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = estado.label,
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
                                    estado = st
                                    menuEstado = false
                                }
                            )
                        }
                    }
                }
            }

            Text(
                text = if (mostrarAvancado) "Avançado ▲" else "Avançado ▼",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { mostrarAvancado = !mostrarAvancado }
                    .padding(vertical = 4.dp)
            )

            if (mostrarAvancado) {
                OutlinedTextField(
                    value = marca,
                    onValueChange = { marca = it },
                    label = { Text("Marca (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = validadeTexto,
                    onValueChange = { novo ->
                        validadeTexto = novo.filter { it.isDigit() }.take(8)
                    },
                    label = { Text("Validade dd/mm/aaaa (opcional)") },
                    visualTransformation = Formatadores.mascaraDataVisual,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = codigoBarras,
                    onValueChange = { codigoBarras = it },
                    label = { Text("Código de barras (opcional)") },
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = { mostrarScanner = true }) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = "Escanear código de barras",
                                tint = CoresApp.AzulTitulo
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Congelado?", style = MaterialTheme.typography.bodyLarge)
                    Switch(
                        checked = estado == EstadoItem.CONGELADO,
                        onCheckedChange = { marcado ->
                            estado = if (marcado) EstadoItem.CONGELADO else EstadoItem.FECHADO
                            if (!marcado) dataCongeladoTexto = ""
                        }
                    )
                }

                if (estado == EstadoItem.CONGELADO) {
                    OutlinedTextField(
                        value = dataCongeladoTexto,
                        onValueChange = { novo ->
                            dataCongeladoTexto = novo.filter { it.isDigit() }.take(8)
                        },
                        label = { Text("Data de congelamento dd/mm/aaaa (opcional)") },
                        visualTransformation = Formatadores.mascaraDataVisual,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }


            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Favorito", style = MaterialTheme.typography.bodyLarge)
                Switch(checked = favorito, onCheckedChange = { favorito = it })
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = "Item reservado?", style = MaterialTheme.typography.bodyLarge)
                Switch(checked = reservado, onCheckedChange = { reservado = it })
            }

            if (reservado) {
                OutlinedTextField(
                    value = motivoReserva,
                    onValueChange = { motivoReserva = it },
                    label = { Text("Motivo / para quem (opcional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Button(
                onClick = {
                    if (nome.isNotBlank() && qtdValidaAtual > 0.0) {
                        val dataCongelado = if (estado == EstadoItem.CONGELADO) {
                            System.currentTimeMillis()
                        } else null

                        onSalvarItem(
                            ItemEstoque(
                                id = System.currentTimeMillis(),
                                nome = nome.trim(),
                                marca = marca.trim().ifEmpty { null },
                                codigoBarras = codigoBarras.trim().ifEmpty { null },
                                dataValidade = Formatadores.parseDataFlexivel(validadeTexto),
                                dataCongelado = dataCongelado,
                                estado = estado,
                                compartimento = compartimento,
                                quantidade = qtdValidaAtual,
                                unidade = unidade,
                                favorito = favorito,
                                ultimaQuantidadeCompra = qtdValidaAtual,
                                reservado = reservado,
                                motivoReserva = motivoReserva.trim().ifEmpty { null }
                            )
                        )
                        nome = ""
                        marca = ""
                        validadeTexto = ""
                        codigoBarras = ""
                        avisoCodigoNovo = false
                        quantidadeTexto = "1"
                        estado = EstadoItem.FECHADO
                        favorito = false
                        reservado = false
                        motivoReserva = ""
                        mostrarAvancado = false
                    }
                },
                enabled = qtdValidaAtual > 0.0,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Salvar")
            }
        }
        if (favoritos.isNotEmpty()) {
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Text(
                text = if (mostrarFavoritos) "Favoritos (${favoritos.size}) ▲" else "Favoritos (${favoritos.size}) ▼",
                style = MaterialTheme.typography.titleSmall,
                color = CoresApp.AzulTitulo,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { mostrarFavoritos = !mostrarFavoritos }
                    .padding(vertical = 4.dp)
            )

            if (mostrarFavoritos) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    favoritos.forEach { fav ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = CoresApp.CardFundo)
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
                                        text = "★ ${fav.nome}",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                        color = CoresApp.TextoPrincipal
                                    )
                                    Text(
                                        text = Formatadores.formatarQuantidade(fav.quantidade, fav.unidade),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CoresApp.TextoSecundario
                                    )
                                }
                                Row {
                                    IconButton(
                                        onClick = {
                                            nome = fav.nome
                                            marca = fav.marca ?: ""
                                            unidade = fav.unidade
                                            quantidadeTexto = if (fav.unidade.ehFracionada) {
                                                fav.quantidade.toString()
                                            } else {
                                                fav.quantidade.toLong().toString()
                                            }
                                            favorito = true
                                            if (!fav.marca.isNullOrBlank()) mostrarAvancado = true
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = "Preencher favorito",
                                            tint = CoresApp.AzulTitulo
                                        )
                                    }
                                    IconButton(
                                        onClick = { onAdicionarNaListaCompras(fav) }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ShoppingCart,
                                            contentDescription = "Enviar favorito para compras",
                                            tint = CoresApp.TextoSecundario
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

        }

        if (mostrarScanner) {
            LeitorCodigoBarrasDialog(
                onCodigoLido = { codigo ->
                    codigoBarras = codigo
                    mostrarScanner = false

                    val encontrado = onBuscarPorCodigoBarras(codigo)
                    if (encontrado != null) {
                        nome = encontrado.nome
                        marca = encontrado.marca ?: ""
                        unidade = encontrado.unidade
                        compartimento = encontrado.compartimento
                        favorito = encontrado.favorito
                        avisoCodigoNovo = false
                    } else {
                        avisoCodigoNovo = true
                        mostrarAvancado = true
                    }
                },
                onFechar = { mostrarScanner = false }
            )
        }


        if (itensRecentes.isNotEmpty()) {
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Text(
                text = if (mostrarRecentes) "Adicionados recentemente (${itensRecentes.size}) ▲"
                else "Adicionados recentemente (${itensRecentes.size}) ▼",
                style = MaterialTheme.typography.titleSmall,
                color = CoresApp.AzulTitulo,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { mostrarRecentes = !mostrarRecentes }
                    .padding(vertical = 4.dp)
            )

            if (mostrarRecentes) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    itensRecentes.forEach { rec ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = CoresApp.CardFundo)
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
                                        text = rec.nome,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium,
                                        color = CoresApp.TextoPrincipal
                                    )
                                    Text(
                                        text = Formatadores.formatarQuantidade(rec.quantidade, rec.unidade),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CoresApp.TextoSecundario
                                    )
                                }
                                Row {
                                    IconButton(
                                        onClick = { onRemoverRecente(rec) }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Remover recente",
                                            tint = CoresApp.TextoSecundario
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            nome = rec.nome
                                            marca = rec.marca ?: ""
                                            unidade = rec.unidade
                                            quantidadeTexto = if (rec.unidade.ehFracionada) {
                                                rec.quantidade.toString()
                                            } else {
                                                rec.quantidade.toLong().toString()
                                            }
                                            if (!rec.marca.isNullOrBlank()) {
                                                mostrarAvancado = true
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = "Preencher recente",
                                            tint = CoresApp.AzulTitulo
                                        )
                                    }
                                    IconButton(
                                        onClick = { onAdicionarNaListaCompras(rec) }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ShoppingCart,
                                            contentDescription = "Enviar recente para compras",
                                            tint = CoresApp.TextoSecundario
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        Text(
            text = if (mostrarSugestoes) "Itens rápidos (${sugestoesRapidas.size}) ▲" else "Itens rápidos (${sugestoesRapidas.size}) ▼",
            style = MaterialTheme.typography.titleSmall,
            color = CoresApp.AzulTitulo,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { mostrarSugestoes = !mostrarSugestoes }
                .padding(vertical = 4.dp)
        )

        if (mostrarSugestoes) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                sugestoesRapidas.forEach { sug ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = CoresApp.CardFundo)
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
                                    text = sug.nome,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = CoresApp.TextoPrincipal
                                )
                                Text(
                                    text = Formatadores.formatarQuantidade(sug.quantidade, sug.unidade),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CoresApp.TextoSecundario
                                )
                            }
                            Row {
                                IconButton(
                                    onClick = {
                                        nome = sug.nome
                                        marca = sug.marca ?: ""
                                        unidade = sug.unidade
                                        quantidadeTexto = if (sug.unidade.ehFracionada) {
                                            sug.quantidade.toString()
                                        } else {
                                            sug.quantidade.toLong().toString()
                                        }
                                        if (!sug.marca.isNullOrBlank()) {
                                            mostrarAvancado = true
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Preencher no topo",
                                        tint = CoresApp.AzulTitulo
                                    )
                                }

                                IconButton(
                                    onClick = { onAdicionarNaListaCompras(sug) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ShoppingCart,
                                        contentDescription = "Enviar para compras",
                                        tint = CoresApp.TextoSecundario
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
