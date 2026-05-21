package com.domin.readykit.core

import com.domin.readykit.core.database.ContactDao
import com.domin.readykit.core.database.ContactsEntity
import com.domin.readykit.core.database.ItemDao
import com.domin.readykit.core.database.ItemsEntity
import com.domin.readykit.core.database.KitDao
import com.domin.readykit.core.database.KitWithItems
import com.domin.readykit.core.database.KitsEntity
import kotlinx.coroutines.flow.Flow

class KitRepository(private val kitDao: KitDao) {
    fun getAllKits(): Flow<List<KitsEntity>> = kitDao.getAllKits()
    fun getAllKitsWithItems(): Flow<List<KitWithItems>> = kitDao.getAllKitsWithItems()
    suspend fun insert(kit: KitsEntity) = kitDao.insert(kit)
    suspend fun update(kit: KitsEntity) = kitDao.update(kit)
    suspend fun delete(kit: KitsEntity) = kitDao.delete(kit)
    suspend fun deleteKitById(id: Int) = kitDao.deleteKitById(id)
    suspend fun renameKit(id: Int, newName: String) = kitDao.renameKit(id, newName)
}

class ItemRepository(private val itemDao: ItemDao) {
    fun getItemsByKitId(kitId: Int): Flow<List<ItemsEntity>> = itemDao.getItemsByKitId(kitId)
    fun getItemsWithKitInfoExpiringBefore(thresholdDate: Long) = itemDao.getItemsWithKitInfoExpiringBefore(thresholdDate)
    suspend fun insert(item: ItemsEntity) = itemDao.insert(item)
    suspend fun update(item: ItemsEntity) = itemDao.update(item)
    suspend fun delete(item: ItemsEntity) = itemDao.delete(item)
    suspend fun updateIsPacked(id: Int, isPacked: Boolean) = itemDao.updateIsPacked(id, isPacked)
    fun getExpiredItemsCount(thresholdDate: Long): Flow<Int> = itemDao.getExpiredItemsCount(thresholdDate)
    fun getExpiredItems(thresholdDate: Long): Flow<List<ItemsEntity>> = itemDao.getExpiredItems(thresholdDate)
}

class ContactRepository(private val contactDao: ContactDao) {
    fun getAllContacts(): Flow<List<ContactsEntity>> = contactDao.getAllContacts()
    suspend fun insert(contact: ContactsEntity) = contactDao.insert(contact)
    suspend fun update(contact: ContactsEntity) = contactDao.update(contact)
    suspend fun delete(contact: ContactsEntity) = contactDao.delete(contact)
}
