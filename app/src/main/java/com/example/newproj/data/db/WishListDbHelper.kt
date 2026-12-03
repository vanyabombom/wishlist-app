package com.example.newproj.data.db

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.provider.BaseColumns
import com.example.newproj.data.db.WishListContract.HolidayTable
import com.example.newproj.data.db.WishListContract.WishTable
import com.example.newproj.data.model.GiftArtwork
import com.example.newproj.data.model.HolidayIcon
import com.example.newproj.data.model.WishImageType
import com.example.newproj.data.model.WishPriority
import java.util.Calendar

/**
 * Local SQLite database helper managing holidays and wish items.
 * Enables foreign-key cascading deletes and seeds initial sample data on first creation.
 */
class WishListDbHelper(
    context: Context,
    dbName: String? = WishListContract.DATABASE_NAME
) : SQLiteOpenHelper(context, dbName, null, WishListContract.DATABASE_VERSION) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE ${HolidayTable.TABLE_NAME} (
                ${BaseColumns._ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${HolidayTable.COL_NAME} TEXT NOT NULL,
                ${HolidayTable.COL_TARGET_DATE_MILLIS} INTEGER NOT NULL,
                ${HolidayTable.COL_ICON_KEY} TEXT NOT NULL,
                ${HolidayTable.COL_ACCENT_COLOR_HEX} INTEGER NOT NULL,
                ${HolidayTable.COL_IS_PINNED} INTEGER NOT NULL DEFAULT 0,
                ${HolidayTable.COL_CREATED_AT} INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE ${WishTable.TABLE_NAME} (
                ${BaseColumns._ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${WishTable.COL_HOLIDAY_ID} INTEGER NOT NULL,
                ${WishTable.COL_TITLE} TEXT NOT NULL,
                ${WishTable.COL_DESCRIPTION} TEXT NOT NULL DEFAULT '',
                ${WishTable.COL_PRICE} REAL NOT NULL DEFAULT 0.0,
                ${WishTable.COL_CURRENCY} TEXT NOT NULL DEFAULT '₴',
                ${WishTable.COL_IMAGE_TYPE} TEXT NOT NULL DEFAULT 'preset',
                ${WishTable.COL_IMAGE_VALUE} TEXT NOT NULL DEFAULT 'gift_box',
                ${WishTable.COL_PRIORITY} INTEGER NOT NULL DEFAULT 2,
                ${WishTable.COL_IS_FULFILLED} INTEGER NOT NULL DEFAULT 0,
                ${WishTable.COL_STORE_NOTE} TEXT NOT NULL DEFAULT '',
                ${WishTable.COL_CREATED_AT} INTEGER NOT NULL,
                ${WishTable.COL_UPDATED_AT} INTEGER NOT NULL,
                FOREIGN KEY (${WishTable.COL_HOLIDAY_ID})
                    REFERENCES ${HolidayTable.TABLE_NAME}(${BaseColumns._ID})
                    ON DELETE CASCADE
            )
            """.trimIndent()
        )

        db.execSQL(
            "CREATE INDEX ${WishTable.IDX_HOLIDAY_ID} ON ${WishTable.TABLE_NAME}(${WishTable.COL_HOLIDAY_ID})"
        )

        seedDefaultData(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS ${WishTable.TABLE_NAME}")
        db.execSQL("DROP TABLE IF EXISTS ${HolidayTable.TABLE_NAME}")
        onCreate(db)
    }

    fun seedDefaultData(db: SQLiteDatabase) {
        val now = System.currentTimeMillis()
        db.beginTransaction()
        try {
            val newYearId = insertHolidayRow(
                db = db,
                name = "Новий рік",
                targetDateMillis = upcomingDateMillis(Calendar.JANUARY, 1),
                icon = HolidayIcon.NEW_YEAR,
                accentColor = 0xFFD94F4FL,
                isPinned = true,
                createdAt = now
            )

            val christmasId = insertHolidayRow(
                db = db,
                name = "Різдво",
                targetDateMillis = upcomingDateMillis(Calendar.DECEMBER, 25),
                icon = HolidayIcon.CHRISTMAS,
                accentColor = 0xFF2B7A5BL,
                isPinned = false,
                createdAt = now
            )

            val birthdayId = insertHolidayRow(
                db = db,
                name = "День народження",
                targetDateMillis = daysFromNowMillis(54),
                icon = HolidayIcon.BIRTHDAY,
                accentColor = 0xFF7B4FD6L,
                isPinned = false,
                createdAt = now
            )

            val valentineId = insertHolidayRow(
                db = db,
                name = "День святого Валентина",
                targetDateMillis = upcomingDateMillis(Calendar.FEBRUARY, 14),
                icon = HolidayIcon.VALENTINE,
                accentColor = 0xFFD64579L,
                isPinned = false,
                createdAt = now
            )

            val seedWishes = listOf(
                SeedWish(
                    holidayId = christmasId,
                    title = "Sony WH-1000XM5",
                    description = "Бездротові навушники з активним шумозаглушенням для навчання, музики та подорожей.",
                    price = 13999.0,
                    artwork = GiftArtwork.HEADPHONES,
                    priority = WishPriority.HIGH,
                    isFulfilled = false,
                    storeNote = "Rozetka / Apple Room"
                ),
                SeedWish(
                    holidayId = christmasId,
                    title = "Кавоварка гейзерна Bialetti Moka",
                    description = "Класична алюмінієва кавоварка на 4 чашки з ароматною арабікою у подарунковому наборі.",
                    price = 1850.0,
                    artwork = GiftArtwork.COFFEE,
                    priority = WishPriority.MEDIUM,
                    isFulfilled = true,
                    storeNote = "Kasta / Gemini Roasters"
                ),
                SeedWish(
                    holidayId = christmasId,
                    title = "Колекційне видання «Дюна»",
                    description = "Тверда палітурка з ілюстраціями та суперобкладинкою українською мовою.",
                    price = 920.0,
                    artwork = GiftArtwork.BOOKS,
                    priority = WishPriority.LOW,
                    isFulfilled = false,
                    storeNote = "Видавництво КСД"
                ),
                SeedWish(
                    holidayId = newYearId,
                    title = "Смарт-годинник Garmin Venu 3",
                    description = "Контроль сну, тренувань та автономність до 14 днів без підзарядки.",
                    price = 18490.0,
                    artwork = GiftArtwork.SMARTWATCH,
                    priority = WishPriority.HIGH,
                    isFulfilled = false,
                    storeNote = "Allo / Comfy"
                ),
                SeedWish(
                    holidayId = newYearId,
                    title = "Геймпад DualSense Midnight Black",
                    description = "Додатковий бездротовий контролер для кооперативних вечорів на свята.",
                    price = 3199.0,
                    artwork = GiftArtwork.GAMING,
                    priority = WishPriority.MEDIUM,
                    isFulfilled = false,
                    storeNote = "Moyo"
                ),
                SeedWish(
                    holidayId = newYearId,
                    title = "Термокружка Fellow Carter",
                    description = "Матова чорна термокружка з керамічним покриттям всередині, 355 мл.",
                    price = 1490.0,
                    artwork = GiftArtwork.COFFEE,
                    priority = WishPriority.LOW,
                    isFulfilled = true,
                    storeNote = "Coffeeok"
                ),
                SeedWish(
                    holidayId = birthdayId,
                    title = "Фотоапарат миттєвого друку Instax Mini 12",
                    description = "Камера для збереження теплих моментів із друзями та набір фотокарток.",
                    price = 4299.0,
                    artwork = GiftArtwork.CAMERA,
                    priority = WishPriority.HIGH,
                    isFulfilled = false,
                    storeNote = "Citrus"
                ),
                SeedWish(
                    holidayId = birthdayId,
                    title = "Кросівки New Balance 574",
                    description = "Зручна повсякденна пара у бежево-сірому кольорі, розмір 42.",
                    price = 4890.0,
                    artwork = GiftArtwork.SNEAKERS,
                    priority = WishPriority.MEDIUM,
                    isFulfilled = false,
                    storeNote = "Intertop"
                ),
                SeedWish(
                    holidayId = valentineId,
                    title = "Вікенд у Карпатах",
                    description = "Поїздка на два дні в затишний будиночок з краєвидом на гори та чаном.",
                    price = 7500.0,
                    artwork = GiftArtwork.TRAVEL,
                    priority = WishPriority.HIGH,
                    isFulfilled = false,
                    storeNote = "Яремче / Буковель"
                )
            )

            seedWishes.forEachIndexed { index, item ->
                val cv = ContentValues().apply {
                    put(WishTable.COL_HOLIDAY_ID, item.holidayId)
                    put(WishTable.COL_TITLE, item.title)
                    put(WishTable.COL_DESCRIPTION, item.description)
                    put(WishTable.COL_PRICE, item.price)
                    put(WishTable.COL_CURRENCY, "₴")
                    put(WishTable.COL_IMAGE_TYPE, WishImageType.PRESET.dbValue)
                    put(WishTable.COL_IMAGE_VALUE, item.artwork.key)
                    put(WishTable.COL_PRIORITY, item.priority.level)
                    put(WishTable.COL_IS_FULFILLED, if (item.isFulfilled) 1 else 0)
                    put(WishTable.COL_STORE_NOTE, item.storeNote)
                    put(WishTable.COL_CREATED_AT, now + index * 1000L)
                    put(WishTable.COL_UPDATED_AT, now + index * 1000L)
                }
                db.insert(WishTable.TABLE_NAME, null, cv)
            }

            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun insertHolidayRow(
        db: SQLiteDatabase,
        name: String,
        targetDateMillis: Long,
        icon: HolidayIcon,
        accentColor: Long,
        isPinned: Boolean,
        createdAt: Long
    ): Long {
        val cv = ContentValues().apply {
            put(HolidayTable.COL_NAME, name)
            put(HolidayTable.COL_TARGET_DATE_MILLIS, targetDateMillis)
            put(HolidayTable.COL_ICON_KEY, icon.key)
            put(HolidayTable.COL_ACCENT_COLOR_HEX, accentColor)
            put(HolidayTable.COL_IS_PINNED, if (isPinned) 1 else 0)
            put(HolidayTable.COL_CREATED_AT, createdAt)
        }
        return db.insert(HolidayTable.TABLE_NAME, null, cv)
    }

    private fun upcomingDateMillis(month: Int, dayOfMonth: Int): Long {
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val target = Calendar.getInstance().apply {
            set(Calendar.YEAR, today.get(Calendar.YEAR))
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, dayOfMonth)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (target.before(today)) {
            target.add(Calendar.YEAR, 1)
        }
        return target.timeInMillis
    }

    private fun daysFromNowMillis(days: Int): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, days)
        }
        return cal.timeInMillis
    }

    private data class SeedWish(
        val holidayId: Long,
        val title: String,
        val description: String,
        val price: Double,
        val artwork: GiftArtwork,
        val priority: WishPriority,
        val isFulfilled: Boolean,
        val storeNote: String
    )
}
