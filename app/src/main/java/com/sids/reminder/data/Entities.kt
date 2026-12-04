package com.sids.reminder.data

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
import kotlinx.coroutines.flow.Flow

/**
 * One routine entry.
 * startMin / endMin are minutes after midnight (0..1439). endMin = -1 means "no end time".
 * If endMin <= startMin the item ends on the next day (e.g. 22:00 -> 00:30).
 * daysMask: bit 0 = Monday ... bit 6 = Sunday.
 */
@Entity(tableName = "routine")
data class RoutineItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val messageBn: String = "",
    val startMin: Int,
    val endMin: Int = -1,
    val daysMask: Int = 127,
    val reminderOn: Boolean = true,
    val active: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

/** A task occurrence that the user marked complete. date = the day the task STARTED (yyyy-MM-dd). */
@Entity(tableName = "completion", primaryKeys = ["routineId", "date"])
data class Completion(
    val routineId: Long,
    val date: String,
    val completedAt: Long
)

@Dao
interface RoutineDao {
    @Query("SELECT * FROM routine ORDER BY startMin, id")
    fun observeAll(): Flow<List<RoutineItem>>

    @Query("SELECT * FROM routine ORDER BY startMin, id")
    fun getAll(): List<RoutineItem>

    @Query("SELECT * FROM routine WHERE id = :id")
    fun get(id: Long): RoutineItem?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsert(item: RoutineItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsertAll(items: List<RoutineItem>)

    @Query("DELETE FROM routine WHERE id = :id")
    fun delete(id: Long)

    @Query("DELETE FROM routine WHERE id NOT IN (:keep)")
    fun deleteNotIn(keep: List<Long>)

    @Query("SELECT COUNT(*) FROM routine")
    fun count(): Int
}

@Dao
interface CompletionDao {
    @Query("SELECT * FROM completion WHERE date >= :from")
    fun observeSince(from: String): Flow<List<Completion>>

    @Query("SELECT * FROM completion WHERE routineId = :id AND date = :date LIMIT 1")
    fun find(id: Long, date: String): Completion?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(completion: Completion)

    @Query("DELETE FROM completion WHERE routineId = :id AND date = :date")
    fun remove(id: Long, date: String)

    @Query("DELETE FROM completion WHERE routineId = :id")
    fun removeAllFor(id: Long)

    @Query("DELETE FROM completion WHERE routineId NOT IN (SELECT id FROM routine)")
    fun removeOrphans()

    @Query("SELECT COUNT(*) FROM completion WHERE routineId IN (SELECT id FROM routine)")
    fun observeTotal(): Flow<Int>
}

@Database(entities = [RoutineItem::class, Completion::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun routineDao(): RoutineDao
    abstract fun completionDao(): CompletionDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sids_reminder.db"
                ).build().also { instance = it }
            }
    }
}
