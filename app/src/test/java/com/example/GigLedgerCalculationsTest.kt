package com.example

import com.example.data.model.ExpenseCategory
import com.example.data.model.PayoutEntry
import com.example.data.model.VehicleType
import com.example.ui.i18n.SupportedLanguages
import com.example.ui.i18n.stringsForLanguage
import com.example.util.formatHours
import com.example.util.formatInr
import com.example.util.formatKm
import com.example.util.isSameDay
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GigLedgerCalculationsTest {

    @Test
    fun `ev and other vehicles exclude petrol category`() {
        val evCategories = ExpenseCategory.forVehicle(VehicleType.EV)
        assertFalse(evCategories.contains(ExpenseCategory.PETROL))
        assertTrue(evCategories.contains(ExpenseCategory.CHARGING))
        assertTrue(evCategories.contains(ExpenseCategory.FOOD))
        assertTrue(evCategories.contains(ExpenseCategory.REPAIRS))

        val otherCategories = ExpenseCategory.forVehicle(VehicleType.OTHER)
        assertFalse(otherCategories.contains(ExpenseCategory.PETROL))
    }

    @Test
    fun `petrol vehicle includes petrol category and hides charging`() {
        val petrolCategories = ExpenseCategory.forVehicle(VehicleType.PETROL)
        assertTrue(petrolCategories.contains(ExpenseCategory.PETROL))
        assertFalse(petrolCategories.contains(ExpenseCategory.CHARGING))
    }

    @Test
    fun `payout deductions and penalties compute accurately`() {
        val payout = PayoutEntry(
            grossAmount = 4500.0,
            deductionAmount = 200.0,
            penaltyAmount = 50.0,
            adjustmentAmount = 100.0,
            amount = 4350.0
        )
        assertEquals(4500.0, payout.effectiveGross(), 0.01)
        assertEquals(250.0, payout.totalDeductionsAndPenalties(), 0.01)
        assertEquals(4350.0, payout.amount, 0.01)
    }

    @Test
    fun `all 22 scheduled indian languages plus english are supported with rtl for urdu and sindhi`() {
        assertEquals(23, SupportedLanguages.ALL.size)
        assertTrue(SupportedLanguages.find("ur").isRtl)
        assertTrue(SupportedLanguages.find("sd").isRtl)
        assertFalse(SupportedLanguages.find("hi").isRtl)
        assertFalse(SupportedLanguages.find("en").isRtl)

        SupportedLanguages.ALL.forEach { lang ->
            val strings = stringsForLanguage(lang.code)
            assertTrue("Missing navHome for ${lang.code}", strings.navHome.isNotBlank())
            assertTrue("Missing savedMsg for ${lang.code}", strings.savedMsg.isNotBlank())
            assertTrue("Missing resetAccount for ${lang.code}", strings.resetAccount.isNotBlank())
        }
    }

    @Test
    fun `indian rupee and date helpers format accurately`() {
        assertTrue(formatInr(1250.0).contains("1,250"))
        assertEquals("45 km", formatKm(45.0))
        assertEquals("2h 30m", formatHours(2.5))
        val now = 1_700_000_000_000L
        assertTrue(isSameDay(now, now + 60_000L))
        assertFalse(isSameDay(now, now + 3 * 86_400_000L))
    }
}
