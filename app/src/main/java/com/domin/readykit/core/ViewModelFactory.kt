package com.domin.readykit.core

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import com.domin.readykit.contacts.ContactViewModel
import com.domin.readykit.home.DashboardViewModel
import com.domin.readykit.kits.KitDetailsViewModel
import com.domin.readykit.kits.KitViewModel

class ViewModelFactory(private val kitId: Int = -1) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        return when {
            modelClass.isAssignableFrom(KitViewModel::class.java) -> {
                KitViewModel(App.mainModule.kitRepository) as T
            }
            modelClass.isAssignableFrom(KitDetailsViewModel::class.java) -> {
                KitDetailsViewModel(App.mainModule.itemRepository, kitId) as T
            }
            modelClass.isAssignableFrom(ContactViewModel::class.java) -> {
                ContactViewModel(App.mainModule.contactRepository) as T
            }
            modelClass.isAssignableFrom(DashboardViewModel::class.java) -> {
                DashboardViewModel(
                    App.mainModule.kitRepository,
                    App.mainModule.itemRepository,
                    App.mainModule.contactRepository
                ) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
