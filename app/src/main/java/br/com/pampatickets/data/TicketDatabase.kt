package br.com.pampatickets.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "ingressos")
data class IngressoEntity(
    @PrimaryKey val id: String,
    val qrCodeHash: String,
    val status: String,
    val pdfUrl: String?,
    val certificadoUrl: String?,
    val emitidoEm: String,
    val eventoNome: String,
    val eventoDataInicio: String,
    val eventoLocal: String,
    val loteNome: String,
    val pedidoId: String?,
    val reembolsoSolicitado: Boolean,
)

@Dao
interface IngressoDao {
    @Query("SELECT * FROM ingressos")
    fun observe(): Flow<List<IngressoEntity>>

    @Query("SELECT * FROM ingressos WHERE id = :id")
    suspend fun get(id: String): IngressoEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(items: List<IngressoEntity>)

    @Query("DELETE FROM ingressos")
    suspend fun clear()

    @Transaction
    suspend fun replaceAll(items: List<IngressoEntity>) {
        clear()
        insert(items)
    }
}

@Database(entities = [IngressoEntity::class], version = 1, exportSchema = false)
abstract class PampaDatabase : RoomDatabase() {
    abstract fun ingressoDao(): IngressoDao

    companion object {
        fun create(context: Context): PampaDatabase =
            Room.databaseBuilder(context, PampaDatabase::class.java, "pampa.db").build()
    }
}

fun IngressoResponse.toEntity() = IngressoEntity(
    id = id,
    qrCodeHash = qrCodeHash,
    status = status.name,
    pdfUrl = pdfUrl,
    certificadoUrl = certificadoUrl,
    emitidoEm = emitidoEm,
    eventoNome = eventoNome,
    eventoDataInicio = eventoDataInicio,
    eventoLocal = eventoLocal,
    loteNome = loteNome,
    pedidoId = pedidoId,
    reembolsoSolicitado = reembolsoSolicitado,
)

fun IngressoEntity.toResponse() = IngressoResponse(
    id = id,
    qrCodeHash = qrCodeHash,
    status = StatusIngresso.valueOf(status),
    pdfUrl = pdfUrl,
    certificadoUrl = certificadoUrl,
    emitidoEm = emitidoEm,
    eventoNome = eventoNome,
    eventoDataInicio = eventoDataInicio,
    eventoLocal = eventoLocal,
    loteNome = loteNome,
    pedidoId = pedidoId,
    reembolsoSolicitado = reembolsoSolicitado,
)
