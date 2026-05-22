package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "measurements")
data class MeasurementProfile(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileName: String, // e.g., "Myself", "Ahmad (Brother)", "Abba (Father)"
    val chest: Float = 40.0f,
    val shoulder: Float = 18.0f,
    val neck: Float = 15.5f,
    val sleeve: Float = 24.5f,
    val lengthKaftan: Float = 42.0f,
    val lengthBabbanRiga: Float = 54.0f,
    val trouserLength: Float = 40.0f,
    val fulaCapSize: Float = 22.5f,
    val specialInstructions: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "bespoke_orders")
data class BespokeOrder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerName: String,
    val styleName: String, // e.g., "Royal Babban Riga", "Classic Hausa Jalabiya"
    val fabricType: String, // e.g., "Cashmere", "Premium Atiku", "Sallah Brocade"
    val fabricColor: String, // e.g., "Emerald Green", "Royal White", "Royal Cream"
    val embroideryStyle: String, // e.g., "Sarki Custom Heavy Stitch", "Minimal Senator Trim"
    val chosenCapColor: String, // e.g., "Emerald-Gold Fula"
    val profileId: Long?, // Associated reference to measurements profile
    val scheduledDate: String, // e.g., "May 30, 2026"
    val notes: String = "",
    val status: String = "Draft", // Draft, Confirmed, Tailoring, Ready
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface FashionDao {
    @Query("SELECT * FROM measurements ORDER BY timestamp DESC")
    fun getAllMeasurements(): Flow<List<MeasurementProfile>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeasurement(profile: MeasurementProfile): Long

    @Delete
    suspend fun deleteMeasurement(profile: MeasurementProfile)

    @Query("SELECT * FROM bespoke_orders ORDER BY timestamp DESC")
    fun getAllOrders(): Flow<List<BespokeOrder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: BespokeOrder): Long

    @Query("DELETE FROM bespoke_orders WHERE id = :orderId")
    suspend fun deleteOrderById(orderId: Long)
}

@Database(entities = [MeasurementProfile::class, BespokeOrder::class], version = 1, exportSchema = false)
abstract class FashionDatabase : RoomDatabase() {
    abstract fun fashionDao(): FashionDao
}
