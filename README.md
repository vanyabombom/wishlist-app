# Список Бажань (WishList)

Android-додаток на **Kotlin + Jetpack Compose (Material 3)** для планування списку побажань до найближчих свят (**Різдво, Новий рік, День народження, День святого Валентина** та власні події) з локальним збереженням усіх даних у базі даних **SQLite**.

---

## Скріншоти додатку

> Усі скріншоти зняті з запущеного додатку на емуляторі **Pixel 7 (Android 15)**.

| Найближче свято (головний екран) | Усі побажання та свята | Новий рік (фільтр за святом) |
| :---: | :---: | :---: |
| ![Головний екран](screenshots/01_home_nearest_holiday.png) | ![Усі свята](screenshots/02_all_holidays_list.png) | ![Новий рік](screenshots/03_new_year_wishlist.png) |

| Деталі побажання | Додавання нового пункту | Створення нового свята |
| :---: | :---: | :---: |
| ![Деталі пункту](screenshots/04_wish_detail_sheet.png) | ![Додати бажання](screenshots/05_add_wish_sheet.png) | ![Додати свято](screenshots/06_add_holiday_dialog.png) |

| Меню сповіщень (через сервіс) | Сповіщення при закритому додатку |
| :---: | :---: |
| ![Налаштування сповіщень](screenshots/07_notification_settings.png) | ![Сповіщення в шторці](screenshots/08_notification_closed_app.png) |

---

## Основні можливості

- **Найближче свято та зворотний відлік:** автоматично визначається найближча подія, відображається кількість днів до свята, загальний бюджет, залишок суми та прогрес виконання побажань.
- **Кастомна верстка елементів списку (`WishItemCard`):**
  - **Зображення:** вибір реального фото з галереї (`PickVisualMedia`) або одна з 10 векторних ілюстрацій подарунків (`GiftArtwork`).
  - **Назва** та індикатор пріоритету (*«Дуже хочу»*, *«Бажано»*, *«Ідея на потім»*).
  - **Опис** подарунка та нотатка з місцем покупки.
  - **Вартість** у гривнях (`₴`) і швидке позначення виконання.
- **Додавання та редагування пунктів (`AddEditWishSheet`):** валідація обов'язкових полів (назва, коректна числова вартість), вибір свята, пріоритету та зображення.
- **Керування святами (`AddHolidayDialog`):** створення власних свят із вибором дати (`DatePickerDialog`), іконки та акцентного кольору картки.
- **Пошук, сортування та фільтрація:** пошук за назвою/описом/магазином, сортування (за пріоритетом, ціною, новизною) та фільтр *«Лише активні»*.
- **Сповіщення при закритому додатку (`WishReminderService` + `ReminderReceiver`):**
  - Запуск нагадування негайно або із затримкою (5 / 30 сек) через Foreground `Service` (`foregroundServiceType="dataSync"`).
  - Якщо додаток згорнути або закрити зі списку останніх (`onTaskRemoved`), резервний `AlarmManager` + `BroadcastReceiver` доставляє сповіщення зі списком активних бажань і залишком бюджету з SQLite.
  - Натискання на сповіщення або кнопку *«Відкрити список»* відкриває додаток одразу на відповідному святі.

---

## Локальне збереження в БД SQLite

Архітектура локального сховища реалізована на базі стандартного Android **`SQLiteOpenHelper`** без сторонніх ORM, із суворим контролем цілісності даних:

1. **Схема бази даних (`WishListContract` + `WishListDbHelper`):**
   - Таблиця **`holidays`** (`_id`, `name`, `target_date_millis`, `icon_key`, `accent_color_hex`, `is_pinned`, `created_at`).
   - Таблиця **`wishes`** (`_id`, `holiday_id`, `title`, `description`, `price`, `currency`, `image_type`, `image_value`, `priority`, `is_fulfilled`, `store_note`, `created_at`, `updated_at`).
   - Зовнішній ключ **`FOREIGN KEY (holiday_id) REFERENCES holidays(_id) ON DELETE CASCADE`** з увімкненим `setForeignKeyConstraintsEnabled(true)` у `onConfigure` та індексом `idx_wishes_holiday_id` для швидкої фільтрації.
2. **Збереження зображень (`ImageStorageHelper`):**
   - Вибрані з галереї фото стискаються та копіюються у внутрішню директорію додатку (`filesDir/wish_images/`), а в SQLite зберігається локальний шлях (`image_type = 'file'`) або ключ ілюстрації (`image_type = 'preset'`). При видаленні або заміні фото файл автоматично очищається.
3. **Реактивний доступ (`WishListRepository` + `WishListViewModel`):**
   - Усі операції читання/запису виконуються асинхронно на `Dispatchers.IO` через параметризовані SQL-запити (`ContentValues`, `?`-плейсхолдери).
   - При першому запуску в транзакції створюються початкові приклади свят і побажань (`seedDefaultData`).

---

## Структура проєкту

```text
app/src/main/java/com/example/newproj/
├── MainActivity.kt
├── data/
│   ├── db/
│   │   ├── WishListContract.kt
│   │   └── WishListDbHelper.kt
│   ├── model/
│   │   └── WishModels.kt
│   ├── repository/
│   │   └── WishListRepository.kt
│   └── storage/
│       └── ImageStorageHelper.kt
├── notification/
│   ├── ReminderReceiver.kt
│   ├── WishNotificationHelper.kt
│   └── WishReminderService.kt
├── ui/
│   ├── components/
│   │   ├── AddEditWishSheet.kt
│   │   ├── AddHolidayDialog.kt
│   │   ├── NearestHolidayBanner.kt
│   │   ├── NotificationSettingsSheet.kt
│   │   ├── WishArtworkView.kt
│   │   ├── WishDetailSheet.kt
│   │   └── WishItemCard.kt
│   ├── screens/
│   │   └── WishListScreen.kt
│   ├── theme/
│   │   ├── Color.kt
│   │   ├── Theme.kt
│   │   └── Type.kt
│   └── util/
│       └── FormatUtils.kt
└── viewmodel/
    └── WishListViewModel.kt
```

---

## Збірка та тестування

- Збірка Debug APK та запуск модульних тестів:
  ```bash
  ./gradlew testDebugUnitTest assembleDebug
  ```
- Запуск інструментальних SQLite-тестів на пристрої / емуляторі (`WishListDatabaseTest`):
  ```bash
  ./gradlew connectedDebugAndroidTest
  ```
