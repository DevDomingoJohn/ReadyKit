package com.domin.readykit.kits

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.domin.readykit.core.KitRepository
import com.domin.readykit.core.database.KitsEntity
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

data class KitUiState(
    val kitId: Int,
    val name: String,
    val icon: String,
    val packedCount: Int,
    val totalCount: Int,
    val progress: Float   // 0f..1f
)

class KitViewModel(private val repository: KitRepository) : ViewModel() {
    val kitsUiState: LiveData<List<KitUiState>> = repository.getAllKitsWithItems()
        .map { list ->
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
        }
        .asLiveData()

    fun addKit(name: String, icon: String) {
        viewModelScope.launch {
            repository.insert(KitsEntity(name = name, icon = icon))
        }
    }

    fun deleteKit(kitId: Int) {
        viewModelScope.launch {
            repository.deleteKitById(kitId)
        }
    }

    fun renameKit(kitId: Int, newName: String) {
        viewModelScope.launch {
            repository.renameKit(kitId, newName)
        }
    }
}
