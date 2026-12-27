package com.example.organizadorgeladeira.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import com.example.organizadorgeladeira.util.Exportador
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.organizadorgeladeira.data.local.AppDatabase
import com.example.organizadorgeladeira.data.local.toEntity
import com.example.organizadorgeladeira.data.local.toRecenteEntity
import com.example.organizadorgeladeira.data.model.Compartimento
import com.example.organizadorgeladeira.data.model.DadosMock
import com.example.organizadorgeladeira.data.model.EstadoItem
import com.example.organizadorgeladeira.data.model.ItemCompra
import com.example.organizadorgeladeira.data.model.ItemEstoque
import com.example.organizadorgeladeira.ui.theme.CoresApp
import com.example.organizadorgeladeira.util.Formatadores
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.rememberLazyListState
import kotlinx.coroutines.launch

@Composable
fun AppCozinha() {
    val context = LocalContext.current
    val dao = remember { AppDatabase.getDatabase(context).appDao() }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val compartimentosDb by dao.observarCompartimentos().collectAsState(initial = emptyList())
    val estoqueDb by dao.observarEstoque().collectAsState(initial = emptyList())
    val comprasDb by dao.observarCompras().collectAsState(initial = emptyList())
    val recentesDb by dao.observarRecentes().collectAsState(initial = emptyList())

    val compartimentos = remember(compartimentosDb) { compartimentosDb.map { it.toModel() } }
    val itensEstoque = remember(estoqueDb) { estoqueDb.map { it.toModel() } }
    val listaCompras = remember(comprasDb) { comprasDb.map { it.toModel() } }
    val historicoRecentes = remember(recentesDb) { recentesDb.map { it.toModel() } }

    var abaInferior by remember { mutableIntStateOf(0) }
    var compraParaAdicionar by remember { mutableStateOf<ItemCompra?>(null) }

    val itensRapidos = remember {
        DadosMock.itensComunsBrasil
            .distinctBy { Formatadores.normalizarNome(it.nome) }
            .sortedBy { Formatadores.normalizarNome(it.nome) }
    }

    val recentesOrdenados = remember(historicoRecentes) {
        val nomesPredeterminados = itensRapidos
            .map { Formatadores.normalizarNome(it.nome) }
            .toSet()
        historicoRecentes
            .distinctBy { Formatadores.normalizarNome(it.nome) }
            .sortedBy { Formatadores.normalizarNome(it.nome) }
    }


    val favoritosUnicos = remember(itensEstoque) {
        itensEstoque
            .filter { it.favorito }
            .distinctBy { it.nome.trim().lowercase() }
            .sortedBy { it.nome.trim().lowercase() }
            .map {
                ItemCompra(
                    id = it.id,
                    nome = it.nome,
                    quantidade = it.ultimaQuantidadeCompra,
                    unidade = it.unidade,
                    marca = it.marca
                )
            }
    }

    val abas = listOf("Estoque", "Adicionar", "Compras")
    val icones = listOf(
        Icons.Default.Inventory2,
        Icons.Default.Add,
        Icons.Default.ShoppingCart
    )

    val zeradosNoEstoque = itensEstoque.filter { it.quantidade <= 0.0 }
    val zeradosIdsNomes = zeradosNoEstoque.map { it.nome.trim().lowercase() }.toSet()

    val sugestoesDoHistorico = historicoRecentes
        .filter { rec ->
            val chave = rec.nome.trim().lowercase()
            chave !in zeradosIdsNomes &&
                    itensEstoque.none { it.nome.trim().lowercase() == chave && it.quantidade > 0.0 }
        }
        .map { rec ->
            ItemEstoque(
                id = rec.id,
                nome = rec.nome,
                compartimento = compartimentos.firstOrNull() ?: Compartimento.GELADEIRA,
                quantidade = 0.0,
                unidade = rec.unidade,
                marca = rec.marca,
                ultimaQuantidadeCompra = rec.quantidade
            )
        }

    var sugestoesDispensadas by remember { mutableStateOf(setOf<String>()) }

    val sugestoesZerados = (zeradosNoEstoque + sugestoesDoHistorico)
        .filter { item ->
            val chave = Formatadores.normalizarNome(item.nome)
            chave !in sugestoesDispensadas &&
                    listaCompras.none { Formatadores.normalizarNome(it.nome) == chave }
        }
        .distinctBy { Formatadores.normalizarNome(it.nome) }


    fun adicionarOuSomarCompra(nova: ItemCompra) {
        val chaveNova = Formatadores.normalizarNome(nova.nome)
        val existente = listaCompras.find {
            Formatadores.normalizarNome(it.nome) == chaveNova &&
                    it.unidade.categoria == nova.unidade.categoria
        }
        val resultado = if (existente != null) {
            val qtdConvertida = nova.unidade.converterPara(nova.quantidade, existente.unidade)
            val total = Formatadores.normalizarQuantidade(
                existente.quantidade + qtdConvertida,
                existente.unidade
            )
            existente.copy(
                quantidade = total,
                marca = existente.marca ?: nova.marca,
                comprado = existente.comprado
            )
        } else {
            nova.copy(nome = nova.nome.trim().replace(Regex("\\s+"), " "))
        }
        scope.launch { dao.salvarCompra(resultado.toEntity()) }
    }

    var mostrarConfirmarCompra by remember { mutableStateOf(false) }
    var itensReciboPendentes by remember { mutableStateOf<List<ItemCompra>?>(null) }


    val ultimosCompartimentosPorNome = remember(recentesDb) {
        recentesDb
            .filter { !it.ultimoCompartimentoId.isNullOrBlank() }
            .associate { Formatadores.normalizarNome(it.nome) to it.ultimoCompartimentoId!! }
    }

    fun encontrarLoteIgual(lista: List<ItemEstoque>, novo: ItemEstoque): ItemEstoque? {
        val nomeNovo = Formatadores.normalizarNome(novo.nome)
        val marcaNova = novo.marca?.trim()?.lowercase().orEmpty()
        return lista.firstOrNull { existente ->
            existente.quantidade > 0.0 &&
                    Formatadores.normalizarNome(existente.nome) == nomeNovo &&
                    existente.marca?.trim()?.lowercase().orEmpty() == marcaNova &&
                    existente.compartimento.id == novo.compartimento.id &&
                    existente.estado == novo.estado &&
                    existente.unidade == novo.unidade &&
                    existente.dataValidade == novo.dataValidade &&
                    existente.reservado == novo.reservado &&
                    existente.codigoBarras == novo.codigoBarras
        }
    }


    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = CoresApp.Superficie) {
                abas.forEachIndexed { index, titulo ->
                    NavigationBarItem(
                        selected = abaInferior == index,
                        onClick = {
                            if (index != 1 && compraParaAdicionar != null) {
                                val restaurar = compraParaAdicionar!!
                                compraParaAdicionar = null
                                adicionarOuSomarCompra(restaurar)
                            }
                            abaInferior = index
                        },
                        icon = { Icon(imageVector = icones[index], contentDescription = titulo) },
                        label = { Text(titulo) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CoresApp.AzulTitulo,
                            selectedTextColor = CoresApp.AzulTitulo,
                            unselectedIconColor = CoresApp.TextoSecundario,
                            unselectedTextColor = CoresApp.TextoSecundario,
                            indicatorColor = CoresApp.BotaoCaixa
                        )
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            when (abaInferior) {
                0 -> EstoqueScreen(
                    compartimentos = compartimentos,
                    itens = itensEstoque,
                    onAdicionarCompartimento = { nome ->
                        val novo = Compartimento(
                            id = "${nome.lowercase().replace(" ", "_")}_${System.currentTimeMillis()}",
                            label = nome
                        )
                        scope.launch { dao.salvarCompartimento(novo.toEntity()) }
                    },
                    onEditarItem = { editado ->
                        val ordem = itensEstoque.indexOfFirst { it.id == editado.id }.coerceAtLeast(0)
                        scope.launch { dao.salvarItemEstoque(editado.toEntity(ordem)) }
                    },
                    onRemoverCompartimento = { alvo ->
                        scope.launch {
                            dao.removerItensDoCompartimento(alvo.id)
                            dao.removerCompartimento(alvo.toEntity())
                        }
                    },
                    onAlterarQuantidade = { item, delta ->
                        val novaQtd = Formatadores.normalizarQuantidade(item.quantidade + delta, item.unidade)
                        val ordem = itensEstoque.indexOfFirst { it.id == item.id }.coerceAtLeast(0)
                        val atualizado = item.copy(quantidade = novaQtd)
                        scope.launch {
                            dao.salvarItemEstoque(atualizado.toEntity(ordem))
                            if (novaQtd == 0.0 && item.favorito) {
                                adicionarOuSomarCompra(
                                    ItemCompra(
                                        nome = item.nome,
                                        quantidade = item.ultimaQuantidadeCompra,
                                        unidade = item.unidade,
                                        marca = item.marca
                                    )
                                )
                            }

                        }
                    },
                    onTrocarUnidade = { item, novaUnidade ->
                        val ordem = itensEstoque.indexOfFirst { it.id == item.id }.coerceAtLeast(0)
                        val convertida = item.unidade.converterPara(item.quantidade, novaUnidade)
                        val ultimaConvertida = item.unidade.converterPara(item.ultimaQuantidadeCompra, novaUnidade)
                        val atualizado = item.copy(
                            unidade = novaUnidade,
                            quantidade = Formatadores.normalizarQuantidade(convertida, novaUnidade),
                            ultimaQuantidadeCompra = Formatadores.normalizarQuantidade(ultimaConvertida, novaUnidade)
                        )
                        scope.launch { dao.salvarItemEstoque(atualizado.toEntity(ordem)) }
                    },
                    onToggleFavorito = { item ->
                        val ordem = itensEstoque.indexOfFirst { it.id == item.id }.coerceAtLeast(0)
                        scope.launch {
                            dao.salvarItemEstoque(item.copy(favorito = !item.favorito).toEntity(ordem))
                        }
                    },
                    onMoverItem = { item, destino ->
                        val ordem = itensEstoque.indexOfFirst { it.id == item.id }.coerceAtLeast(0)
                        scope.launch {
                            dao.salvarItemEstoque(item.copy(compartimento = destino).toEntity(ordem))
                        }
                    },
                    onExcluirItem = { item ->
                        val ordem = itensEstoque.indexOfFirst { it.id == item.id }.coerceAtLeast(0)
                        val entradaRecente = ItemCompra(
                            id = item.id,
                            nome = item.nome,
                            quantidade = item.ultimaQuantidadeCompra,
                            unidade = item.unidade,
                            marca = item.marca
                        )
                        scope.launch {
                            dao.salvarRecente(
                                entradaRecente.toRecenteEntity().copy(
                                    ultimoCompartimentoId = item.compartimento.id
                                )
                            )
                            dao.removerItemEstoque(item.toEntity(ordem))
                        }
                    },

                    onTrocarEstado = { item, novoEstado ->
                        val ordem = itensEstoque.indexOfFirst { it.id == item.id }.coerceAtLeast(0)
                        val dataCong = if (novoEstado == EstadoItem.CONGELADO) {
                            item.dataCongelado ?: System.currentTimeMillis()
                        } else null
                        scope.launch {
                            dao.salvarItemEstoque(
                                item.copy(estado = novoEstado, dataCongelado = dataCong).toEntity(ordem)
                            )
                        }
                    },

                    onExportarEstoqueTexto = {
                        val texto = Exportador.formatarEstoqueTexto(compartimentos, itensEstoque)
                        Exportador.compartilharTexto(context, "Estoque da Cozinha", texto)
                    },
                    onExportarBackupJson = {
                        val json = Exportador.gerarBackupJson(compartimentos, itensEstoque, listaCompras)
                        Exportador.compartilharTexto(context, "Backup OrganizadorGeladeira (JSON)", json)
                    },

                    onMoverOrdem = { alvo, subir ->
                        val lista = itensEstoque.toMutableList()
                        val idx = lista.indexOfFirst { it.id == alvo.id }
                        if (idx != -1) {
                            val novoIdx = if (subir) idx - 1 else idx + 1
                            if (novoIdx in lista.indices) {
                                val temp = lista[idx]
                                lista[idx] = lista[novoIdx]
                                lista[novoIdx] = temp
                                val entities = lista.mapIndexed { i, it -> it.toEntity(i) }
                                scope.launch { dao.salvarTodosItensEstoque(entities) }
                            }
                        }
                    }

                )
                1 -> AdicionarScreen(
                    compartimentos = compartimentos,
                    sugestoesRapidas = itensRapidos,
                    itensRecentes = recentesOrdenados,
                    itemPreenchido = compraParaAdicionar,
                    favoritos = favoritosUnicos,
                    onSalvarItem = { novoItem ->
                        val novaOrdem = itensEstoque.size
                        val entradaRecente = ItemCompra(
                            id = novoItem.id,
                            nome = novoItem.nome,
                            quantidade = novoItem.quantidade,
                            unidade = novoItem.unidade,
                            marca = novoItem.marca
                        )
                        val zeradosMesmoNome = itensEstoque.filter {
                            it.quantidade <= 0.0 &&
                                    it.nome.equals(novoItem.nome, ignoreCase = true)
                        }
                        scope.launch {
                            zeradosMesmoNome.forEachIndexed { i, zerado ->
                                dao.removerItemEstoque(zerado.toEntity(i))
                            }
                            val loteIgual = encontrarLoteIgual(itensEstoque, novoItem)
                            if (loteIgual != null) {
                                val ordemLote = itensEstoque.indexOfFirst { it.id == loteIgual.id }.coerceAtLeast(0)
                                val qtdSomada = Formatadores.normalizarQuantidade(
                                    loteIgual.quantidade + novoItem.quantidade,
                                    loteIgual.unidade
                                )
                                dao.salvarItemEstoque(
                                    loteIgual.copy(
                                        quantidade = qtdSomada,
                                        ultimaQuantidadeCompra = novoItem.quantidade,
                                        favorito = loteIgual.favorito || novoItem.favorito
                                    ).toEntity(ordemLote)
                                )
                            } else {
                                dao.salvarItemEstoque(novoItem.toEntity(novaOrdem))
                            }

                            dao.salvarRecente(
                                entradaRecente.toRecenteEntity().copy(
                                    ultimoCompartimentoId = novoItem.compartimento.id
                                )
                            )
                        }
                        compraParaAdicionar = null
                        abaInferior = 0
                    },

                    onAdicionarNaListaCompras = { item ->
                        adicionarOuSomarCompra(item.copy(id = System.currentTimeMillis()))
                    },

                    onRemoverRecente = { rec ->
                        scope.launch {
                            dao.removerRecentePorId(rec.id)
                        }
                    },


                    onBuscarPorCodigoBarras = { codigo ->
                        itensEstoque.lastOrNull { it.codigoBarras == codigo }
                    }

                    )
                2 -> ComprasScreen(
                    listaCompras = listaCompras,
                    sugestoesZerados = sugestoesZerados,
                    onDispensarSugestao = { item ->
                        val chave = Formatadores.normalizarNome(item.nome)
                        sugestoesDispensadas = sugestoesDispensadas + chave
                    },
                    onAdicionarCompra = { novaCompra ->
                        adicionarOuSomarCompra(novaCompra)
                        scope.launch {
                            itensEstoque
                                .filter { item ->
                                    item.quantidade <= 0.0 &&
                                            !item.favorito &&
                                            item.nome.equals(novaCompra.nome, ignoreCase = true)
                                }
                                .forEachIndexed { i, item ->
                                    dao.removerItemEstoque(item.toEntity(i))
                                }
                        }
                    },
                    onReciboLido = { itens ->
                        itensReciboPendentes = itens
                        mostrarConfirmarCompra = true
                    },

                    onEditarCompra = { editada ->
                        scope.launch { dao.salvarCompra(editada.toEntity()) }
                    },
                    onRemoverCompra = { item ->
                        scope.launch { dao.removerCompra(item.toEntity()) }
                    },
                    onAlternarComprado = { item ->
                        scope.launch {
                            dao.salvarCompra(item.copy(comprado = !item.comprado).toEntity())
                        }
                    },
                    onConfirmarCompra = {
                        mostrarConfirmarCompra = true
                    }

                    )
            }
        }
    }
    if (mostrarConfirmarCompra) {
        val veioDoRecibo = itensReciboPendentes != null
        val itensParaConfirmar = itensReciboPendentes ?: listaCompras.filter { it.comprado }

        ConfirmarCompraScreen(
            itensComprados = itensParaConfirmar,
            compartimentos = compartimentos,
            ultimosCompartimentosPorNome = ultimosCompartimentosPorNome,
            onVoltar = {
                mostrarConfirmarCompra = false
                itensReciboPendentes = null
            },
            onSalvarTudo = { novosItens, comprasOriginais ->
                scope.launch {
                    val estoqueAtual = itensEstoque.toMutableList()
                    novosItens.forEach { novoItem ->
                        val loteIgual = encontrarLoteIgual(estoqueAtual, novoItem)
                        if (loteIgual != null) {
                            val idxLote = estoqueAtual.indexOfFirst { it.id == loteIgual.id }
                            val qtdSomada = Formatadores.normalizarQuantidade(
                                loteIgual.quantidade + novoItem.quantidade,
                                loteIgual.unidade
                            )
                            val atualizado = loteIgual.copy(
                                quantidade = qtdSomada,
                                ultimaQuantidadeCompra = novoItem.quantidade,
                                favorito = loteIgual.favorito || novoItem.favorito
                            )
                            estoqueAtual[idxLote] = atualizado
                            dao.salvarItemEstoque(atualizado.toEntity(idxLote))
                        } else {
                            estoqueAtual.add(novoItem)
                            dao.salvarItemEstoque(novoItem.toEntity(estoqueAtual.lastIndex))
                        }
                    }

                    comprasOriginais.forEachIndexed { idx, compra ->
                        val compDestino = novosItens.getOrNull(idx)?.compartimento
                        dao.salvarRecente(
                            compra.toRecenteEntity(
                                ultimoCompartimentoId = compDestino?.id
                            )
                        )
                        if (!veioDoRecibo) {
                            dao.removerCompra(compra.toEntity())
                        }
                    }
                }
                mostrarConfirmarCompra = false
                itensReciboPendentes = null
                abaInferior = 0
            }
        )
    }




}
