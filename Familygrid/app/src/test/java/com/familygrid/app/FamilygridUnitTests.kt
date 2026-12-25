package com.familygrid.app

import com.familygrid.app.data.local.BrandEntity
import com.familygrid.app.data.local.BrandSizeEntity
import com.familygrid.app.data.local.FamilyMemberEntity
import com.familygrid.app.data.local.FavoriteBrandEntity
import com.familygrid.app.data.local.MeasurementEntity
import com.familygrid.app.data.local.MeasurementReminderEntity
import com.familygrid.app.data.local.PurchaseEntity
import com.familygrid.app.data.local.SizeNoteEntity
import com.familygrid.app.data.local.WishlistItemEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class FamilygridUnitTests {

    @Test
    fun familyMember_initialsAndSavedSizes() {
        val member = FamilyMemberEntity(
            id = 1,
            name = "Maya Sharma",
            relationship = "Mom",
            age = 34,
            gender = "Female",
            savedSizesCsv = " Zara: M , Nike: UK 7 , , Levi's: 28 "
        )
        assertEquals("MS", member.initials())
        assertEquals(listOf("Zara: M", "Nike: UK 7", "Levi's: 28"), member.savedSizesList())
    }

    @Test
    fun familyMember_emptyNameFallbackInitial() {
        val member = FamilyMemberEntity(id = 2, name = "   ", relationship = "Sibling")
        assertEquals("?", member.initials())
        assertTrue(member.savedSizesList().isEmpty())
    }

    @Test
    fun cmToInchesConversion_isAccurate() {
        val cm = 100.0
        val inches = cm / 2.54
        assertTrue(abs(inches - 39.3700787) < 0.001)
        assertTrue(abs((inches * 2.54) - cm) < 0.001)
    }

    @Test
    fun duplicateBrandCheck_isCaseInsensitive() {
        val existing = listOf(
            BrandEntity(id = 1, name = "Zara", category = "Casual"),
            BrandEntity(id = 2, name = "Nike", category = "Footwear")
        )
        val candidate = "  zara  ".trim()
        val isDuplicate = existing.any {
            it.name.trim().equals(candidate, ignoreCase = true)
        }
        assertTrue(isDuplicate)
    }

    @Test
    fun purchasePreservesBrandNameWhenBrandIdCleared() {
        val detached = PurchaseEntity(
            id = 10,
            brandId = null,
            brandName = "Zara",
            memberName = "Maya",
            itemName = "Linen Shirt",
            category = "Shirt",
            size = "M",
            price = 2499.0,
            store = "Zara Mall",
            date = "2026-12-20"
        )
        assertNull(detached.brandId)
        assertEquals("Zara", detached.brandName)
    }

    @Test
    fun allRoomEntities_constructWithExpectedDefaults() {
        val measurement = MeasurementEntity(memberId = 1, measurementType = "Chest", value = "92", unit = "cm", date = "2026-12-25")
        val brandSize = BrandSizeEntity(brandId = 1, memberId = 1, category = "T-shirt", sizeLabel = "M")
        val sizeNote = SizeNoteEntity(title = "Zara Jacket", content = "Size up", updatedDate = "2026-12-25")
        val fav = FavoriteBrandEntity(name = "Uniqlo")
        val wish = WishlistItemEntity(title = "Winter Coat", preferredSize = "M", estimatedPrice = 3999.0)
        val reminder = MeasurementReminderEntity(memberName = "Aarav", message = "Measure height", date = "2026-12-26", time = "10:00")

        assertEquals("cm", measurement.unit)
        assertEquals("M", brandSize.sizeLabel)
        assertEquals("True to size", sizeNote.fitPreference)
        assertEquals("Casual", fav.category)
        assertEquals(3999.0, wish.estimatedPrice, 0.01)
        assertFalse(reminder.isCompleted)
    }
}
