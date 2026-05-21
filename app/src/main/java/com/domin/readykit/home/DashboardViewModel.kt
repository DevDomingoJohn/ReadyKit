package com.domin.readykit.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.map
import com.domin.readykit.core.ContactRepository
import com.domin.readykit.core.ItemRepository
import com.domin.readykit.core.KitRepository
import com.domin.readykit.core.database.ContactsEntity
import com.domin.readykit.core.database.ItemWithKitName
import com.domin.readykit.kits.KitUiState
import kotlinx.coroutines.flow.map

class DashboardViewModel(
    private val kitRepository: KitRepository,
    private val itemRepository: ItemRepository,
    private val contactRepository: ContactRepository
) : ViewModel() {

    val kits: LiveData<List<KitUiState>> = kitRepository.getAllKitsWithItems().map { list ->
        list.map { kitWithItems ->
            val total = kitWithItems.items.size
            val packed = kitWithItems.items.count { it.isPacked }
            KitUiState(
                kitId = kitWithItems.kit.id,
                name = kitWithItems.kit.name,
                icon = kitWithItems.kit.icon,
                packedCount = packed,
                totalCount = total,
                progress = if (total > 0) packed.toFloat() / total else 0f
            )
        }
    }.asLiveData()

    val contacts: LiveData<List<ContactsEntity>> = contactRepository.getAllContacts().map { list ->
        list.filter { it.isImportant }
    }.asLiveData()

    val readiness: LiveData<Float> = kits.map { kitsList ->
        val totalItems = kitsList.sumOf { it.totalCount }
        val packedItems = kitsList.sumOf { it.packedCount }
        if (totalItems == 0) 0f
        else packedItems.toFloat() / totalItems
    }

    private val now = System.currentTimeMillis()
    private val tenDaysMillis = 10L * 24 * 60 * 60 * 1000

    val expiredItems: LiveData<List<ItemWithKitName>> = itemRepository
        .getItemsWithKitInfoExpiringBefore(now)
        .asLiveData()

    val soonToExpireItems: LiveData<List<ItemWithKitName>> = itemRepository
        .getItemsWithKitInfoExpiringBefore(now + tenDaysMillis)
        .map { items ->
            items.filter { it.expiryDate != null && it.expiryDate >= now }
        }
        .asLiveData()
}
