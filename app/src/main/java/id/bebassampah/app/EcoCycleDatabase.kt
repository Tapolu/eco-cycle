package id.bebassampah.app

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "waste_entries")
data class WasteEntry(
    val category: String,
    val weight: String,
    val location: String,
    val ownerId: String,
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
)

@Entity(tableName = "pickups")
data class Pickup(
    val place: String,
    val address: String,
    val date: String,
    val time: String,
    val waste: String,
    val status: String,
    val ownerId: String,
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
)

@Dao
interface WasteEntryDao {
    @Query("SELECT * FROM waste_entries WHERE ownerId = :ownerId ORDER BY id DESC")
    fun observeAll(ownerId: String): Flow<List<WasteEntry>>

    @Query("SELECT COUNT(*) FROM waste_entries WHERE ownerId = :ownerId")
    suspend fun count(ownerId: String): Int

    @Insert
    suspend fun insert(entry: WasteEntry)

    @Update
    suspend fun update(entry: WasteEntry)

    @Delete
    suspend fun delete(entry: WasteEntry)
}

@Dao
interface PickupDao {
    @Query("SELECT * FROM pickups WHERE ownerId = :ownerId ORDER BY id")
    fun observeAll(ownerId: String): Flow<List<Pickup>>

    @Query("SELECT COUNT(*) FROM pickups WHERE ownerId = :ownerId")
    suspend fun count(ownerId: String): Int

    @Insert
    suspend fun insertAll(items: List<Pickup>)

    @Insert
    suspend fun insert(item: Pickup)

    @Update
    suspend fun update(item: Pickup)

    @Delete
    suspend fun delete(item: Pickup)
}

@Database(entities = [WasteEntry::class, Pickup::class], version = 1, exportSchema = false)
abstract class EcoCycleDatabase : RoomDatabase() {
    abstract fun wasteEntryDao(): WasteEntryDao
    abstract fun pickupDao(): PickupDao

    companion object {
        @Volatile private var instance: EcoCycleDatabase? = null

        fun getInstance(context: Context): EcoCycleDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                EcoCycleDatabase::class.java,
                "eco_cycle.db",
            ).build().also { instance = it }
        }
    }
}
