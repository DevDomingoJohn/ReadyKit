package com.domin.readykit.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import androidx.room.Embedded
import androidx.room.Relation

@Entity(tableName = "kits")
data class KitsEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val icon: String = "Backpack",
    val createdDate: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "items",
    foreignKeys = [
        ForeignKey(
            entity = KitsEntity::class,
            parentColumns = ["id"],
            childColumns = ["kitId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class ItemsEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val kitId: Int,
    val name: String,
    val quantity: Int = 1,
    val isPacked: Boolean = false,
    val expiryDate: Long? = null,
    val notes: String? = null
)

@Entity(tableName = "contacts")
data class ContactsEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val phoneNumber: String,
    val relationship: String? = null,
    val icon: String = "Person",
    val isImportant: Boolean = false
)

data class KitWithItems(
    @Embedded val kit: KitsEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "kitId"
    )
    val items: List<ItemsEntity>
)


@Database(
    entities = [KitsEntity::class, ItemsEntity::class, ContactsEntity::class],
    version = 3
)
abstract class Database : RoomDatabase() {
    abstract val kitDao: KitDao
    abstract val itemDao: ItemDao
    abstract val contactDao: ContactDao
}
