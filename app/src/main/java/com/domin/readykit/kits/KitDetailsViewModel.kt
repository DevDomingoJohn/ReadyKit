package com.domin.readykit.kits

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.map
import com.domin.readykit.core.ItemRepository
import com.domin.readykit.core.database.ItemsEntity
import kotlinx.coroutines.launch

data class PackingProgress(
    val packedCount: Int,
    val totalCount: Int,
    val progress: Float
)

class KitDetailsViewModel(
    private val repository: ItemRepository,
    private val kitId: Int
) : ViewModel() {
    val items: LiveData<List<ItemsEntity>> = repository.getItemsByKitId(kitId).asLiveData()

    val progress: LiveData<PackingProgress> = items.map { list ->
        val total = list.size
        val packed = list.count { it.isPacked }
        PackingProgress(
            packedCount = packed,
            totalCount = total,
            progress = if (total > 0) packed.toFloat() / total else 0f
        )
    }

    fun addItem(name: String, quantity: Int, expiryDate: Long? = null, notes: String? = null) {
        viewModelScope.launch {
            repository.insert(
                ItemsEntity(
                    kitId = kitId,
                    name = name,
                    quantity = quantity,
                    expiryDate = expiryDate,
                    notes = notes
                )
            )
        }
    }

    fun togglePacked(id: Int, isPacked: Boolean) {
        viewModelScope.launch {
            repository.updateIsPacked(id, isPacked)
        }
    }

    fun updateItem(item: ItemsEntity) {
        viewModelScope.launch {
            repository.update(item)
        }
    }

    fun deleteItem(item: ItemsEntity) {
        viewModelScope.launch {
            repository.delete(item)
        }
    }
}
