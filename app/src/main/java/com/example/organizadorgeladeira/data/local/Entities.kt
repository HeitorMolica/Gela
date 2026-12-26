package com.example.organizadorgeladeira.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.organizadorgeladeira.data.model.Compartimento
import com.example.organizadorgeladeira.data.model.EstadoItem
import com.example.organizadorgeladeira.data.model.ItemCompra
import com.example.organizadorgeladeira.data.model.ItemEstoque
import com.example.organizadorgeladeira.data.model.UnidadeMedida

@Entity(tableName = "compartimentos")
data class CompartimentoEntity(
    @PrimaryKey val id: String,
    val label: String
) {
    fun toModel() = Compartimento(id = id, label = label)
}

fun Compartimento.toEntity() = CompartimentoEntity(id = id, label = label)

@Entity(tableName = "itens_estoque")
data class ItemEstoqueEntity(
    @PrimaryKey val id: Long,
    val nome: String,
    val codigoBarras: String?,
    val compartimentoId: String,
    val compartimentoLabel: String,
    val quantidade: Double,
    val unidadeName: String,
    val dataValidade: Long?,
    val dataCongelado: Long?,
    val estadoName: String,
    val reservado: Boolean,
    val motivoReserva: String?,
    val marca: String?,
    val favorito: Boolean,
    val ultimaQuantidadeCompra: Double,
    val ordem: Int,
) {
    fun toModel() = ItemEstoque(
        id = id,
        nome = nome,
        codigoBarras = codigoBarras,
        compartimento = Compartimento(compartimentoId, compartimentoLabel),
        quantidade = quantidade,
        unidade = UnidadeMedida.valueOf(unidadeName),
        dataValidade = dataValidade,
        dataCongelado = dataCongelado,
        estado = EstadoItem.valueOf(estadoName),
        reservado = reservado,
        motivoReserva = motivoReserva,
        marca = marca,
        favorito = favorito,
        ultimaQuantidadeCompra = ultimaQuantidadeCompra
    )
}

fun ItemEstoque.toEntity(ordem: Int) = ItemEstoqueEntity(
    id = id,
    nome = nome,
    codigoBarras = codigoBarras,
    compartimentoId = compartimento.id,
    compartimentoLabel = compartimento.label,
    quantidade = quantidade,
    unidadeName = unidade.name,
    dataValidade = dataValidade,
    dataCongelado = dataCongelado,
    estadoName = estado.name,
    reservado = reservado,
    motivoReserva = motivoReserva,
    marca = marca,
    favorito = favorito,
    ultimaQuantidadeCompra = ultimaQuantidadeCompra,
    ordem = ordem
)

@Entity(tableName = "itens_compra")
data class ItemCompraEntity(
    @PrimaryKey val id: Long,
    val nome: String,
    val quantidade: Double,
    val unidadeName: String,
    val marca: String?,
    val comprado: Boolean = false
) {
    fun toModel() = ItemCompra(
        id = id,
        nome = nome,
        quantidade = quantidade,
        unidade = UnidadeMedida.valueOf(unidadeName),
        marca = marca,
        comprado = comprado
    )
}

fun ItemCompra.toEntity() = ItemCompraEntity(
    id = id,
    nome = nome,
    quantidade = quantidade,
    unidadeName = unidade.name,
    marca = marca,
    comprado = comprado
)


@Entity(tableName = "historico_recentes")
data class HistoricoRecenteEntity(
    @PrimaryKey val chaveNome: String,
    val id: Long,
    val nome: String,
    val quantidade: Double,
    val unidadeName: String,
    val marca: String?,
    val timestamp: Long,
    val ultimoCompartimentoId: String? = null
) {
    fun toModel() = ItemCompra(
        id = id,
        nome = nome,
        quantidade = quantidade,
        unidade = UnidadeMedida.valueOf(unidadeName),
        marca = marca
    )
}

fun ItemCompra.toRecenteEntity(
    timestamp: Long = System.currentTimeMillis(),
    ultimoCompartimentoId: String? = null
) = HistoricoRecenteEntity(
    chaveNome = nome.trim().replace(Regex("\\s+"), " ").lowercase(),
    id = id,
    nome = nome,
    quantidade = quantidade,
    unidadeName = unidade.name,
    marca = marca,
    timestamp = timestamp,
    ultimoCompartimentoId = ultimoCompartimentoId
)

