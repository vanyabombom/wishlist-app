package com.example.newproj.data.repository

import android.content.ContentValues
import android.database.Cursor
import android.provider.BaseColumns
import com.example.newproj.data.db.WishListContract.HolidayTable
import com.example.newproj.data.db.WishListContract.WishTable
import com.example.newproj.data.db.WishListDbHelper
import com.example.newproj.data.model.Holiday
import com.example.newproj.data.model.HolidayIcon
import com.example.newproj.data.model.HolidayStats
import com.example.newproj.data.model.WishImageType
import com.example.newproj.data.model.WishItem
import com.example.newproj.data.model.WishPriority
import com.example.newproj.data.model.WishSortOption

/**
 * Repository encapsulating all local SQLite CRUD operations for holidays and wishes.
 */
class WishListRepository(private val dbHelper: WishListDbHelper) {

    fun getAllHolidays(): List<Holiday> {
        val db = dbHelper.readableDatabase
        val holidays = mutableListOf<Holiday>()
        db.query(
            HolidayTable.TABLE_NAME,
            null,
            null,
            null,
            null,
            null,
            "${HolidayTable.COL_TARGET_DATE_MILLIS} ASC, ${BaseColumns._ID} ASC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                holidays.add(cursor.toHoliday())
            }
        }
        return holidays
    }

    fun insertHoliday(holiday: Holiday): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(HolidayTable.COL_NAME, holiday.name.trim())
            put(HolidayTable.COL_TARGET_DATE_MILLIS, holiday.targetDateMillis)
            put(HolidayTable.COL_ICON_KEY, holiday.icon.key)
            put(HolidayTable.COL_ACCENT_COLOR_HEX, holiday.accentColorHex)
            put(HolidayTable.COL_IS_PINNED, if (holiday.isPinned) 1 else 0)
            put(HolidayTable.COL_CREATED_AT, holiday.createdAt)
        }
        return db.insert(HolidayTable.TABLE_NAME, null, values)
    }

    fun deleteHoliday(holidayId: Long): Int {
        val db = dbHelper.writableDatabase
        return db.delete(
            HolidayTable.TABLE_NAME,
            "${BaseColumns._ID} = ?",
            arrayOf(holidayId.toString())
        )
    }

    fun getWishes(
        holidayId: Long? = null,
        searchQuery: String = "",
        sortOption: WishSortOption = WishSortOption.PRIORITY_DESC,
        onlyPending: Boolean = false
    ): List<WishItem> {
        val db = dbHelper.readableDatabase
        val selectionParts = mutableListOf<String>()
        val selectionArgs = mutableListOf<String>()

        if (holidayId != null) {
            selectionParts.add("${WishTable.COL_HOLIDAY_ID} = ?")
            selectionArgs.add(holidayId.toString())
        }

        val trimmedQuery = searchQuery.trim()
        if (trimmedQuery.isNotEmpty()) {
            selectionParts.add(
                "(${WishTable.COL_TITLE} LIKE ? OR ${WishTable.COL_DESCRIPTION} LIKE ? OR ${WishTable.COL_STORE_NOTE} LIKE ?)"
            )
            val pattern = "%$trimmedQuery%"
            selectionArgs.add(pattern)
            selectionArgs.add(pattern)
            selectionArgs.add(pattern)
        }

        if (onlyPending) {
            selectionParts.add("${WishTable.COL_IS_FULFILLED} = 0")
        }

        val selection = if (selectionParts.isEmpty()) null else selectionParts.joinToString(" AND ")
        val orderBy = when (sortOption) {
            WishSortOption.PRIORITY_DESC ->
                "${WishTable.COL_IS_FULFILLED} ASC, ${WishTable.COL_PRIORITY} DESC, ${WishTable.COL_CREATED_AT} DESC"
            WishSortOption.PRICE_ASC ->
                "${WishTable.COL_IS_FULFILLED} ASC, ${WishTable.COL_PRICE} ASC"
            WishSortOption.PRICE_DESC ->
                "${WishTable.COL_IS_FULFILLED} ASC, ${WishTable.COL_PRICE} DESC"
            WishSortOption.NEWEST ->
                "${WishTable.COL_IS_FULFILLED} ASC, ${WishTable.COL_CREATED_AT} DESC"
        }

        val items = mutableListOf<WishItem>()
        db.query(
            WishTable.TABLE_NAME,
            null,
            selection,
            if (selectionArgs.isEmpty()) null else selectionArgs.toTypedArray(),
            null,
            null,
            orderBy
        ).use { cursor ->
            while (cursor.moveToNext()) {
                items.add(cursor.toWishItem())
            }
        }
        return items
    }

    fun insertWish(wish: WishItem): Long {
        val db = dbHelper.writableDatabase
        val now = System.currentTimeMillis()
        val values = wish.toContentValues(createdAt = now, updatedAt = now)
        return db.insert(WishTable.TABLE_NAME, null, values)
    }

    fun updateWish(wish: WishItem): Int {
        val db = dbHelper.writableDatabase
        val now = System.currentTimeMillis()
        val values = wish.toContentValues(createdAt = wish.createdAt, updatedAt = now)
        return db.update(
            WishTable.TABLE_NAME,
            values,
            "${BaseColumns._ID} = ?",
            arrayOf(wish.id.toString())
        )
    }

    fun setWishFulfilled(wishId: Long, fulfilled: Boolean): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(WishTable.COL_IS_FULFILLED, if (fulfilled) 1 else 0)
            put(WishTable.COL_UPDATED_AT, System.currentTimeMillis())
        }
        return db.update(
            WishTable.TABLE_NAME,
            values,
            "${BaseColumns._ID} = ?",
            arrayOf(wishId.toString())
        )
    }

    fun deleteWish(wishId: Long): Int {
        val db = dbHelper.writableDatabase
        return db.delete(
            WishTable.TABLE_NAME,
            "${BaseColumns._ID} = ?",
            arrayOf(wishId.toString())
        )
    }

    fun getStats(holidayId: Long? = null): HolidayStats {
        val db = dbHelper.readableDatabase
        val whereClause = if (holidayId != null) "WHERE ${WishTable.COL_HOLIDAY_ID} = ?" else ""
        val args = if (holidayId != null) arrayOf(holidayId.toString()) else null

        val sql = """
            SELECT
                COUNT(*) AS total_count,
                COALESCE(SUM(CASE WHEN ${WishTable.COL_IS_FULFILLED} = 1 THEN 1 ELSE 0 END), 0) AS fulfilled_count,
                COALESCE(SUM(${WishTable.COL_PRICE}), 0.0) AS total_budget,
                COALESCE(SUM(CASE WHEN ${WishTable.COL_IS_FULFILLED} = 0 THEN ${WishTable.COL_PRICE} ELSE 0.0 END), 0.0) AS remaining_budget
            FROM ${WishTable.TABLE_NAME}
            $whereClause
        """.trimIndent()

        db.rawQuery(sql, args).use { cursor ->
            if (cursor.moveToFirst()) {
                val total = cursor.getInt(cursor.getColumnIndexOrThrow("total_count"))
                val fulfilled = cursor.getInt(cursor.getColumnIndexOrThrow("fulfilled_count"))
                val totalBudget = cursor.getDouble(cursor.getColumnIndexOrThrow("total_budget"))
                val remainingBudget = cursor.getDouble(cursor.getColumnIndexOrThrow("remaining_budget"))
                return HolidayStats(
                    totalCount = total,
                    fulfilledCount = fulfilled,
                    pendingCount = (total - fulfilled).coerceAtLeast(0),
                    totalBudget = totalBudget,
                    remainingBudget = remainingBudget
                )
            }
        }
        return HolidayStats()
    }

    fun resetToSampleData() {
        val db = dbHelper.writableDatabase
        db.beginTransaction()
        try {
            db.delete(WishTable.TABLE_NAME, null, null)
            db.delete(HolidayTable.TABLE_NAME, null, null)
            dbHelper.seedDefaultData(db)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun WishItem.toContentValues(createdAt: Long, updatedAt: Long): ContentValues =
        ContentValues().apply {
            put(WishTable.COL_HOLIDAY_ID, holidayId)
            put(WishTable.COL_TITLE, title.trim())
            put(WishTable.COL_DESCRIPTION, description.trim())
            put(WishTable.COL_PRICE, price)
            put(WishTable.COL_CURRENCY, currency)
            put(WishTable.COL_IMAGE_TYPE, imageType.dbValue)
            put(WishTable.COL_IMAGE_VALUE, imageValue)
            put(WishTable.COL_PRIORITY, priority.level)
            put(WishTable.COL_IS_FULFILLED, if (isFulfilled) 1 else 0)
            put(WishTable.COL_STORE_NOTE, storeNote.trim())
            put(WishTable.COL_CREATED_AT, createdAt)
            put(WishTable.COL_UPDATED_AT, updatedAt)
        }

    private fun Cursor.toHoliday(): Holiday = Holiday(
        id = getLong(getColumnIndexOrThrow(BaseColumns._ID)),
        name = getString(getColumnIndexOrThrow(HolidayTable.COL_NAME)),
        targetDateMillis = getLong(getColumnIndexOrThrow(HolidayTable.COL_TARGET_DATE_MILLIS)),
        icon = HolidayIcon.fromKey(getString(getColumnIndexOrThrow(HolidayTable.COL_ICON_KEY))),
        accentColorHex = getLong(getColumnIndexOrThrow(HolidayTable.COL_ACCENT_COLOR_HEX)),
        isPinned = getInt(getColumnIndexOrThrow(HolidayTable.COL_IS_PINNED)) == 1,
        createdAt = getLong(getColumnIndexOrThrow(HolidayTable.COL_CREATED_AT))
    )

    private fun Cursor.toWishItem(): WishItem = WishItem(
        id = getLong(getColumnIndexOrThrow(BaseColumns._ID)),
        holidayId = getLong(getColumnIndexOrThrow(WishTable.COL_HOLIDAY_ID)),
        title = getString(getColumnIndexOrThrow(WishTable.COL_TITLE)),
        description = getString(getColumnIndexOrThrow(WishTable.COL_DESCRIPTION)),
        price = getDouble(getColumnIndexOrThrow(WishTable.COL_PRICE)),
        currency = getString(getColumnIndexOrThrow(WishTable.COL_CURRENCY)),
        imageType = WishImageType.fromDbValue(getString(getColumnIndexOrThrow(WishTable.COL_IMAGE_TYPE))),
        imageValue = getString(getColumnIndexOrThrow(WishTable.COL_IMAGE_VALUE)),
        priority = WishPriority.fromLevel(getInt(getColumnIndexOrThrow(WishTable.COL_PRIORITY))),
        isFulfilled = getInt(getColumnIndexOrThrow(WishTable.COL_IS_FULFILLED)) == 1,
        storeNote = getString(getColumnIndexOrThrow(WishTable.COL_STORE_NOTE)),
        createdAt = getLong(getColumnIndexOrThrow(WishTable.COL_CREATED_AT)),
        updatedAt = getLong(getColumnIndexOrThrow(WishTable.COL_UPDATED_AT))
    )
}
