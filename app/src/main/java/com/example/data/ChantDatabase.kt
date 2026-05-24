package com.example.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "chant_scores")
data class ChantScore(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val mode: String, // e.g., "Modo I (Dórico)", "Modo VIII (Hipomixolidio)", etc.
    val clefType: String = "C", // "C" (Do) or "F" (Fa)
    val clefLine: Int = 3,      // 1 to 4 from bottom
    val neumesSerialized: String // Semicolon-serialized string of Neumes
)

@Dao
interface ChantDao {
    @Query("SELECT * FROM chant_scores ORDER BY id DESC")
    fun getAllChants(): Flow<List<ChantScore>>

    @Query("SELECT * FROM chant_scores WHERE id = :id")
    suspend fun getChantById(id: Long): ChantScore?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChant(chant: ChantScore): Long

    @Update
    suspend fun updateChant(chant: ChantScore)

    @Delete
    suspend fun deleteChant(chant: ChantScore)
}

@Database(entities = [ChantScore::class], version = 1, exportSchema = false)
abstract class ChantDatabase : RoomDatabase() {
    abstract fun chantDao(): ChantDao
}

class ChantRepository(private val chantDao: ChantDao) {
    val allChants: Flow<List<ChantScore>> = chantDao.getAllChants()

    suspend fun getChantById(id: Long): ChantScore? {
        return chantDao.getChantById(id)
    }

    suspend fun insertChant(chant: ChantScore): Long {
        return chantDao.insertChant(chant)
    }

    suspend fun updateChant(chant: ChantScore) {
        chantDao.updateChant(chant)
    }

    suspend fun deleteChant(chant: ChantScore) {
        chantDao.deleteChant(chant)
    }
}
