package com.example.newproj.data.model

enum class HolidayIcon(val key: String, val labelUa: String) {
    NEW_YEAR("new_year", "Новий рік"),
    CHRISTMAS("christmas", "Різдво"),
    BIRTHDAY("birthday", "День народження"),
    VALENTINE("valentine", "День закоханих"),
    TRAVEL("travel", "Подорож"),
    CUSTOM("custom", "Особлива подія");

    companion object {
        fun fromKey(key: String): HolidayIcon =
            entries.firstOrNull { it.key == key } ?: CUSTOM
    }
}

enum class WishPriority(val level: Int, val labelUa: String) {
    HIGH(3, "Дуже хочу"),
    MEDIUM(2, "Бажано"),
    LOW(1, "Ідея на потім");

    companion object {
        fun fromLevel(level: Int): WishPriority =
            entries.firstOrNull { it.level == level } ?: MEDIUM
    }
}

enum class GiftArtwork(val key: String, val labelUa: String) {
    HEADPHONES("headphones", "Навушники"),
    SMARTWATCH("smartwatch", "Годинник"),
    GAMING("gaming", "Ігри"),
    BOOKS("books", "Книги"),
    COFFEE("coffee", "Кава і затишок"),
    SNEAKERS("sneakers", "Стиль та взуття"),
    CAMERA("camera", "Фото та відео"),
    TRAVEL("travel", "Подорож"),
    JEWELRY("jewelry", "Прикраси"),
    GIFT_BOX("gift_box", "Сюрприз");

    companion object {
        fun fromKey(key: String): GiftArtwork =
            entries.firstOrNull { it.key == key } ?: GIFT_BOX
    }
}

enum class WishImageType(val dbValue: String) {
    PRESET("preset"),
    FILE("file");

    companion object {
        fun fromDbValue(value: String): WishImageType =
            entries.firstOrNull { it.dbValue == value } ?: PRESET
    }
}

enum class WishSortOption(val labelUa: String) {
    PRIORITY_DESC("За пріоритетом"),
    PRICE_ASC("Спочатку дешевші"),
    PRICE_DESC("Спочатку дорожчі"),
    NEWEST("Спочатку нові")
}

data class Holiday(
    val id: Long = 0L,
    val name: String,
    val targetDateMillis: Long,
    val icon: HolidayIcon = HolidayIcon.CUSTOM,
    val accentColorHex: Long = 0xFFE63946L,
    val isPinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class WishItem(
    val id: Long = 0L,
    val holidayId: Long,
    val title: String,
    val description: String,
    val price: Double,
    val currency: String = "₴",
    val imageType: WishImageType = WishImageType.PRESET,
    val imageValue: String = GiftArtwork.GIFT_BOX.key,
    val priority: WishPriority = WishPriority.MEDIUM,
    val isFulfilled: Boolean = false,
    val storeNote: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class HolidayStats(
    val totalCount: Int = 0,
    val fulfilledCount: Int = 0,
    val pendingCount: Int = 0,
    val totalBudget: Double = 0.0,
    val remainingBudget: Double = 0.0
) {
    val progressFraction: Float
        get() = if (totalCount == 0) 0f else fulfilledCount.toFloat() / totalCount.toFloat()
}
