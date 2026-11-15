package uk.ac.tees.mad.f5485349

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

/** A saved favourite. Stores enough data to show the card without the original list. */
@Entity(tableName = "favourites")
data class FavouriteSpot(
    @PrimaryKey val spotId: Int,
    val name: String,
    val location: String,
    val noiseLevel: String,
    val savedAt: Long = System.currentTimeMillis(),
)

@Dao
interface FavouriteDao {
    @Query("SELECT * FROM favourites ORDER BY savedAt DESC")
    fun getAll(): Flow<List<FavouriteSpot>>

    @Query("SELECT EXISTS(SELECT 1 FROM favourites WHERE spotId = :id)")
    fun isFavourite(id: Int): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favourite: FavouriteSpot)

    @Query("DELETE FROM favourites WHERE spotId = :id")
    suspend fun deleteById(id: Int)
}

@Database(entities = [FavouriteSpot::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favouriteDao(): FavouriteDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "studyspot.db"
                ).build().also { INSTANCE = it }
            }
    }
}
