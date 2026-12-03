package com.example.newproj

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.newproj.data.db.WishListDbHelper
import com.example.newproj.data.model.GiftArtwork
import com.example.newproj.data.model.Holiday
import com.example.newproj.data.model.HolidayIcon
import com.example.newproj.data.model.WishItem
import com.example.newproj.data.model.WishPriority
import com.example.newproj.data.model.WishSortOption
import com.example.newproj.data.repository.WishListRepository
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WishListDatabaseTest {

    private lateinit var context: Context
    private lateinit var dbHelper: WishListDbHelper
    private lateinit var repository: WishListRepository
    private val testDbName = "test_wishlist.db"

    @Before
    fun setUp() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        context.deleteDatabase(testDbName)
        dbHelper = WishListDbHelper(context, testDbName)
        repository = WishListRepository(dbHelper)
    }

    @After
    fun tearDown() {
        dbHelper.close()
        context.deleteDatabase(testDbName)
    }

    @Test
    fun initialDatabase_seedsHolidaysAndWishes() {
        val holidays = repository.getAllHolidays()
        val wishes = repository.getWishes()

        assertTrue(holidays.size >= 4)
        assertTrue(wishes.size >= 8)
    }

    @Test
    fun insertUpdateToggleAndDeleteWish_persistsInSqlite() {
        val holidayId = repository.insertHoliday(
            Holiday(
                name = "Тестове свято",
                targetDateMillis = System.currentTimeMillis() + 86_400_000L * 10,
                icon = HolidayIcon.CUSTOM
            )
        )
        assertTrue(holidayId > 0)

        val wishId = repository.insertWish(
            WishItem(
                holidayId = holidayId,
                title = "Механічна клавіатура",
                description = "TKL, тихі перемикачі",
                price = 3600.0,
                imageValue = GiftArtwork.GAMING.key,
                priority = WishPriority.HIGH,
                storeNote = "Rozetka"
            )
        )
        assertTrue(wishId > 0)

        var holidayWishes = repository.getWishes(holidayId = holidayId)
        assertEquals(1, holidayWishes.size)
        assertEquals("Механічна клавіатура", holidayWishes.first().title)

        repository.updateWish(holidayWishes.first().copy(price = 3400.0))
        repository.setWishFulfilled(wishId, true)

        holidayWishes = repository.getWishes(holidayId = holidayId)
        assertEquals(3400.0, holidayWishes.first().price, 0.01)
        assertTrue(holidayWishes.first().isFulfilled)

        val stats = repository.getStats(holidayId)
        assertEquals(1, stats.totalCount)
        assertEquals(1, stats.fulfilledCount)
        assertEquals(0.0, stats.remainingBudget, 0.01)

        repository.deleteWish(wishId)
        assertTrue(repository.getWishes(holidayId = holidayId).isEmpty())
    }

    @Test
    fun deleteHoliday_cascadesToRelatedWishes() {
        val holidayId = repository.insertHoliday(
            Holiday(
                name = "Каскадне свято",
                targetDateMillis = System.currentTimeMillis() + 86_400_000L * 5,
                icon = HolidayIcon.BIRTHDAY
            )
        )
        repository.insertWish(
            WishItem(
                holidayId = holidayId,
                title = "Книга",
                description = "Фантастика",
                price = 450.0
            )
        )
        assertEquals(1, repository.getWishes(holidayId = holidayId, sortOption = WishSortOption.NEWEST).size)

        repository.deleteHoliday(holidayId)
        assertEquals(0, repository.getWishes(holidayId = holidayId).size)
    }
}
