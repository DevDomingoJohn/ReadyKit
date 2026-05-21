package com.domin.readykit.core.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface KitDao {
    @Query("SELECT * FROM kits ORDER BY createdDate DESC")
    fun getAllKits(): Flow<List<KitsEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(kit: KitsEntity)

    @Update
    suspend fun update(kit: KitsEntity)

    @Delete
    suspend fun delete(kit: KitsEntity)

    @Query("DELETE FROM kits WHERE id = :kitId")
    suspend fun deleteKitById(kitId: Int)

    @Query("UPDATE kits SET name = :newName WHERE id = :kitId")
    suspend fun renameKit(kitId: Int, newName: String)

    @Transaction
    @Query("SELECT * FROM kits")
    fun getAllKitsWithItems(): Flow<List<KitWithItems>>
}

data class ItemWithKitName(
    val itemId: Int,
    val itemName: String,
    val kitId: Int,
    val kitName: String,
    val expiryDate: Long?
)

@Dao
interface ItemDao {
    @Query("SELECT * FROM items WHERE kitId = :kitId")
    fun getItemsByKitId(kitId: Int): Flow<List<ItemsEntity>>

    @Query("""
        SELECT items.id as itemId, items.name as itemName, kits.id as kitId, kits.name as kitName, items.expiryDate 
        FROM items 
        INNER JOIN kits ON items.kitId = kits.id 
        WHERE items.expiryDate IS NOT NULL AND items.expiryDate < :thresholdDate
        ORDER BY items.expiryDate ASC
    """)
    fun getItemsWithKitInfoExpiringBefore(thresholdDate: Long): Flow<List<ItemWithKitName>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: ItemsEntity)

    @Update
    suspend fun update(item: ItemsEntity)

    @Delete
    suspend fun delete(item: ItemsEntity)

    @Query("UPDATE items SET isPacked = :isPacked WHERE id = :id")
    suspend fun updateIsPacked(id: Int, isPacked: Boolean)

    @Query("SELECT COUNT(*) FROM items WHERE expiryDate IS NOT NULL AND expiryDate < :thresholdDate")
    fun getExpiredItemsCount(thresholdDate: Long): Flow<Int>

    @Query("SELECT * FROM items WHERE expiryDate IS NOT NULL AND expiryDate < :thresholdDate")
    fun getExpiredItems(thresholdDate: Long): Flow<List<ItemsEntity>>
}

@Dao
interface ContactDao {
    @Query("SELECT * FROM contacts ORDER BY isImportant DESC, name ASC")
    fun getAllContacts(): Flow<List<ContactsEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(contact: ContactsEntity)

    @Update
    suspend fun update(contact: ContactsEntity)

    @Delete
    suspend fun delete(contact: ContactsEntity)
}
