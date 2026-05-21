package com.domin.readykit.core

import android.content.Context
import androidx.room.Room
import com.domin.readykit.core.database.Database

interface MainModule {
    val kitRepository: KitRepository
    val itemRepository: ItemRepository
    val contactRepository: ContactRepository
}

class MainModuleImpl(
    private val appContext: Context
): MainModule {
    private val db: Database by lazy {
        Room.databaseBuilder(
            appContext,
            Database::class.java,
            "ready_kit.db"
        ).fallbackToDestructiveMigration()
            .build()
    }

    override val kitRepository: KitRepository by lazy {
        KitRepository(db.kitDao)
    }

    override val itemRepository: ItemRepository by lazy {
        ItemRepository(db.itemDao)
    }

    override val contactRepository: ContactRepository by lazy {
        ContactRepository(db.contactDao)
    }
}
