package com.example.organizadorgeladeira.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Compartimentos
    @Query("SELECT * FROM compartimentos")
    fun observarCompartimentos(): Flow<List<CompartimentoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun salvarCompartimento(compartimento: CompartimentoEntity)

    @Delete
    suspend fun removerCompartimento(compartimento: CompartimentoEntity)

    @Query("DELETE FROM itens_estoque WHERE compartimentoId = :compartimentoId")
    suspend fun removerItensDoCompartimento(compartimentoId: String)

    // Estoque
    @Query("SELECT * FROM itens_estoque ORDER BY ordem ASC, id ASC")
    fun observarEstoque(): Flow<List<ItemEstoqueEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun salvarItemEstoque(item: ItemEstoqueEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun salvarTodosItensEstoque(itens: List<ItemEstoqueEntity>)

    @Delete
    suspend fun removerItemEstoque(item: ItemEstoqueEntity)

    // Compras
    @Query("SELECT * FROM itens_compra ORDER BY id ASC")
    fun observarCompras(): Flow<List<ItemCompraEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun salvarCompra(compra: ItemCompraEntity)

    @Delete
    suspend fun removerCompra(compra: ItemCompraEntity)

    // Histórico recente (últimos 30)
    @Query("SELECT * FROM historico_recentes ORDER BY timestamp DESC LIMIT 30")
    fun observarRecentes(): Flow<List<HistoricoRecenteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun salvarRecente(recente: HistoricoRecenteEntity)

    @Query("DELETE FROM historico_recentes WHERE chaveNome = :chaveNome")
    suspend fun removerRecentePorChave(chaveNome: String)

    @Query("DELETE FROM historico_recentes WHERE id = :id")
    suspend fun removerRecentePorId(id: Long)

    @Query("SELECT * FROM itens_estoque")
    suspend fun listarEstoqueUmaVez(): List<ItemEstoqueEntity>

}
