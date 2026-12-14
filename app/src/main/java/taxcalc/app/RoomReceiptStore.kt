package taxcalc.app

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import taxcalc.core.Entry
import taxcalc.core.Receipt
import taxcalc.core.ReceiptStore
import taxcalc.core.TaxGroup

@Entity(tableName = "receipts", primaryKeys = ["id"])
data class ReceiptEntity(
    val id: Long,
    val createdAt: Long,
    val updatedAt: Long,
    val rateAreaName: String,
    val standardRate: Int,
    val groceryRate: Int,
)

@Entity(tableName = "entries", primaryKeys = ["receiptId", "id"])
data class EntryEntity(
    val receiptId: Long,
    val id: Long,
    val cents: Long,
    val taxGroup: String,
    val label: String,
    val subtract: Boolean,
)

data class ReceiptWithEntries(
    @Embedded val receipt: ReceiptEntity,
    @Relation(parentColumn = "id", entityColumn = "receiptId") val entries: List<EntryEntity>,
)

@Dao
interface ReceiptDao {
    @Transaction
    @Query("SELECT * FROM receipts")
    fun loadAll(): List<ReceiptWithEntries>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun upsertReceipt(row: ReceiptEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertEntries(rows: List<EntryEntity>)

    @Query("DELETE FROM entries WHERE receiptId = :receiptId")
    fun deleteEntries(receiptId: Long)

    @Query("DELETE FROM receipts WHERE id = :id")
    fun deleteReceipt(id: Long)

    @Transaction
    fun save(receipt: ReceiptEntity, entries: List<EntryEntity>) {
        upsertReceipt(receipt)
        deleteEntries(receipt.id)
        insertEntries(entries)
    }

    @Transaction
    fun delete(id: Long) {
        deleteEntries(id)
        deleteReceipt(id)
    }
}

@Database(entities = [ReceiptEntity::class, EntryEntity::class], version = 1, exportSchema = false)
abstract class ReceiptDatabase : RoomDatabase() {
    abstract fun dao(): ReceiptDao
}

/**
 * Saves every change straight away so a receipt survives the app being closed.
 * Main-thread queries are allowed: one person's receipts are a few rows each.
 */
class RoomReceiptStore(context: Context) : ReceiptStore {
    private val dao = Room.databaseBuilder(context, ReceiptDatabase::class.java, "receipts.db")
        .allowMainThreadQueries()
        .build()
        .dao()
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    override var lastRateArea: String?
        get() = prefs.getString("lastRateArea", null)
        set(value) { prefs.edit().putString("lastRateArea", value).apply() }

    override fun loadAll(): List<Receipt> = dao.loadAll().map { r ->
        Receipt(
            r.receipt.id, r.receipt.createdAt, r.receipt.updatedAt, r.receipt.rateAreaName,
            r.receipt.standardRate, r.receipt.groceryRate,
            r.entries.sortedBy { it.id }.map { Entry(it.id, it.cents, TaxGroup.valueOf(it.taxGroup), it.label, it.subtract) },
        )
    }

    override fun save(receipt: Receipt) = dao.save(
        ReceiptEntity(receipt.id, receipt.createdAt, receipt.updatedAt, receipt.rateAreaName, receipt.standardRate, receipt.groceryRate),
        receipt.entries.map { EntryEntity(receipt.id, it.id, it.cents, it.group.name, it.label, it.subtract) },
    )

    override fun delete(id: Long) = dao.delete(id)
}
