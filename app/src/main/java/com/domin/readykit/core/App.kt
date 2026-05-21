package com.domin.readykit.core

import android.app.Application
import android.content.Context
import com.domin.readykit.core.database.KitsEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class App : Application() {
    companion object {
        lateinit var mainModule: MainModule
    }

    override fun onCreate() {
        super.onCreate()
        mainModule = MainModuleImpl(this)

        val prefs = getSharedPreferences("ready_kit_prefs", Context.MODE_PRIVATE)
        if (prefs.getBoolean("first_run", true)) {
            CoroutineScope(Dispatchers.IO).launch {
                mainModule.kitRepository.insert(KitsEntity(name = "Go Bag", icon = "Backpack"))
                mainModule.kitRepository.insert(KitsEntity(name = "Home Supplies", icon = "Home"))
                mainModule.kitRepository.insert(KitsEntity(name = "Car Kit", icon = "Car"))
                prefs.edit().putBoolean("first_run", false).apply()
            }
        }
    }
}
