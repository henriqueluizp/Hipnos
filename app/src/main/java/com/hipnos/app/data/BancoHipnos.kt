package com.hipnos.app.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/** A data é a chave: o banco não deixa existir duas noites no mesmo dia. */
@Entity(tableName = "noites")
data class NoiteEntidade(
    @PrimaryKey val data: String,
    val dormiuMinuto: Int,
    val acordouMinuto: Int,
)

@Dao
interface NoiteDao {
    @Query("SELECT * FROM noites ORDER BY data DESC")
    fun todas(): Flow<List<NoiteEntidade>>

    @Query("SELECT * FROM noites WHERE data = :data")
    suspend fun daData(data: String): NoiteEntidade?

    @Upsert
    suspend fun salvar(noite: NoiteEntidade)
}

@Database(entities = [NoiteEntidade::class], version = 1, exportSchema = false)
abstract class BancoHipnos : RoomDatabase() {
    abstract fun noiteDao(): NoiteDao

    companion object {
        @Volatile
        private var instancia: BancoHipnos? = null

        fun obter(context: Context): BancoHipnos = instancia ?: synchronized(this) {
            instancia ?: Room.databaseBuilder(context.applicationContext, BancoHipnos::class.java, "hipnos.db")
                .build()
                .also { instancia = it }
        }
    }
}
