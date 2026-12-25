package com.familygrid.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.withTransaction

@Database(
    entities = [
        FamilyMemberEntity::class,
        MeasurementEntity::class,
        BrandEntity::class,
        BrandSizeEntity::class,
        PurchaseEntity::class,
        SizeNoteEntity::class,
        FavoriteBrandEntity::class,
        WishlistItemEntity::class,
        MeasurementReminderEntity::class
    ],
    version = 10,
    exportSchema = false
)
abstract class FamilygridDatabase : RoomDatabase() {
    abstract fun familyMemberDao(): FamilyMemberDao
    abstract fun measurementDao(): MeasurementDao
    abstract fun brandDao(): BrandDao
    abstract fun brandSizeDao(): BrandSizeDao
    abstract fun purchaseDao(): PurchaseDao
    abstract fun sizeNoteDao(): SizeNoteDao
    abstract fun favoriteBrandDao(): FavoriteBrandDao
    abstract fun wishlistItemDao(): WishlistItemDao
    abstract fun measurementReminderDao(): MeasurementReminderDao

    /**
     * Atomically deletes a family member along with all related measurements,
     * brand sizes, and notes.
     */
    suspend fun deleteMemberSafely(member: FamilyMemberEntity) {
        withTransaction {
            measurementDao().deleteAllForMember(member.id)
            familyMemberDao().delete(member)
        }
    }

    /**
     * Atomically deletes a brand and its linked brand-size records while
     * preserving purchase history (detaching brandId while keeping brandName).
     */
    suspend fun deleteBrandSafely(brand: BrandEntity) {
        withTransaction {
            purchaseDao().detachBrand(brand.id)
            brandSizeDao().deleteAllForBrand(brand.id)
            brandDao().delete(brand)
        }
    }

    /**
     * Removes all local Room user data during permanent account deletion.
     */
    fun clearAllUserData() {
        clearAllTables()
    }

    companion object {
        @Volatile
        private var INSTANCE: FamilygridDatabase? = null

        fun getInstance(context: Context): FamilygridDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FamilygridDatabase::class.java,
                    "familygrid.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
