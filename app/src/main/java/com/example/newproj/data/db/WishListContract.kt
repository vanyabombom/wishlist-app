package com.example.newproj.data.db

import android.provider.BaseColumns

/**
 * SQLite schema contract for the WishList application.
 * Two normalized tables connected via a cascading foreign key:
 * - holidays: upcoming events / celebrations
 * - wishes: individual wish items belonging to a holiday
 */
object WishListContract {
    const val DATABASE_NAME = "wishlist.db"
    const val DATABASE_VERSION = 1

    object HolidayTable : BaseColumns {
        const val TABLE_NAME = "holidays"
        const val COL_NAME = "name"
        const val COL_TARGET_DATE_MILLIS = "target_date_millis"
        const val COL_ICON_KEY = "icon_key"
        const val COL_ACCENT_COLOR_HEX = "accent_color_hex"
        const val COL_IS_PINNED = "is_pinned"
        const val COL_CREATED_AT = "created_at"
    }

    object WishTable : BaseColumns {
        const val TABLE_NAME = "wishes"
        const val COL_HOLIDAY_ID = "holiday_id"
        const val COL_TITLE = "title"
        const val COL_DESCRIPTION = "description"
        const val COL_PRICE = "price"
        const val COL_CURRENCY = "currency"
        const val COL_IMAGE_TYPE = "image_type"
        const val COL_IMAGE_VALUE = "image_value"
        const val COL_PRIORITY = "priority"
        const val COL_IS_FULFILLED = "is_fulfilled"
        const val COL_STORE_NOTE = "store_note"
        const val COL_CREATED_AT = "created_at"
        const val COL_UPDATED_AT = "updated_at"
        const val IDX_HOLIDAY_ID = "idx_wishes_holiday_id"
    }
}
