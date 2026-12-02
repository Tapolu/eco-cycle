package id.bebassampah.app

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.Index
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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

@Entity(tableName = "local_accounts", indices = [Index(value = ["email"], unique = true)])
data class LocalAccount(
    @PrimaryKey val id: String,
    val email: String,
    val salt: String,
    val passwordHash: String,
    val createdAt: Long,
)

data class AccountBackup(
    val account: LocalAccount,
    val entries: List<WasteEntry>,
    val pickups: List<Pickup>,
    val profile: Map<String, String>,
)

data class BackupRestoreResult(
    val account: LocalAccount,
    val profile: Map<String, String>,
    val entries: List<WasteEntry>,
    val pickups: List<Pickup>,
)

@Dao
interface LocalAccountDao {
    @Query("SELECT * FROM local_accounts WHERE email = :email LIMIT 1")
    suspend fun findByEmail(email: String): LocalAccount?

    @Query("SELECT * FROM local_accounts WHERE id = :id LIMIT 1")
    suspend fun findById(id: String): LocalAccount?

    @Query("SELECT COUNT(*) FROM local_accounts")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(account: LocalAccount)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(account: LocalAccount)
}

@Dao
interface WasteEntryDao {
    @Query("SELECT * FROM waste_entries WHERE ownerId = :ownerId ORDER BY id DESC")
    fun observeAll(ownerId: String): Flow<List<WasteEntry>>

    @Query("SELECT COUNT(*) FROM waste_entries WHERE ownerId = :ownerId")
    suspend fun count(ownerId: String): Int

    @Query("SELECT * FROM waste_entries WHERE ownerId = :ownerId ORDER BY id")
    suspend fun getAll(ownerId: String): List<WasteEntry>

    @Query("SELECT DISTINCT ownerId FROM waste_entries UNION SELECT DISTINCT ownerId FROM pickups")
    suspend fun findAllOwners(): List<String>

    @Query("UPDATE waste_entries SET ownerId = :newOwnerId WHERE ownerId = :oldOwnerId")
    suspend fun moveToOwner(oldOwnerId: String, newOwnerId: String)

    @Query("DELETE FROM waste_entries WHERE ownerId = :ownerId")
    suspend fun deleteForOwner(ownerId: String)

    @Insert
    suspend fun insert(entry: WasteEntry)

    @Insert
    suspend fun insertAll(entries: List<WasteEntry>)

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

    @Query("SELECT * FROM pickups WHERE ownerId = :ownerId ORDER BY id")
    suspend fun getAll(ownerId: String): List<Pickup>

    @Query("UPDATE pickups SET ownerId = :newOwnerId WHERE ownerId = :oldOwnerId")
    suspend fun moveToOwner(oldOwnerId: String, newOwnerId: String)

    @Query("DELETE FROM pickups WHERE ownerId = :ownerId")
    suspend fun deleteForOwner(ownerId: String)

    @Insert
    suspend fun insertAll(items: List<Pickup>)

    @Insert
    suspend fun insert(item: Pickup)

    @Update
    suspend fun update(item: Pickup)

    @Delete
    suspend fun delete(item: Pickup)
}

@Database(entities = [WasteEntry::class, Pickup::class, LocalAccount::class], version = 2, exportSchema = false)
abstract class EcoCycleDatabase : RoomDatabase() {
    abstract fun wasteEntryDao(): WasteEntryDao
    abstract fun pickupDao(): PickupDao
    abstract fun localAccountDao(): LocalAccountDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS `local_accounts` (`id` TEXT NOT NULL, `email` TEXT NOT NULL, `salt` TEXT NOT NULL, `passwordHash` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))")
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_local_accounts_email` ON `local_accounts` (`email`)")
            }
        }

        @Volatile private var instance: EcoCycleDatabase? = null

        fun getInstance(context: Context): EcoCycleDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                EcoCycleDatabase::class.java,
                "eco_cycle.db",
            ).addMigrations(MIGRATION_1_2).build().also { instance = it }
        }
    }
}
