package com.example.newproj.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.newproj.data.model.Holiday
import com.example.newproj.data.model.WishItem
import com.example.newproj.data.model.WishSortOption
import com.example.newproj.notification.WishReminderService
import com.example.newproj.ui.components.AddEditWishSheet
import com.example.newproj.ui.components.AddHolidayDialog
import com.example.newproj.ui.components.NearestHolidayBanner
import com.example.newproj.ui.components.NotificationSettingsSheet
import com.example.newproj.ui.components.WishDetailSheet
import com.example.newproj.ui.components.WishItemCard
import com.example.newproj.ui.components.toImageVector
import com.example.newproj.ui.util.FormatUtils
import com.example.newproj.viewmodel.WishListViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WishListScreen(viewModel: WishListViewModel) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var showSearchBar by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var showAddHolidayDialog by remember { mutableStateOf(false) }
    var showManageHolidaysDialog by remember { mutableStateOf(false) }
    var showNotificationSheet by remember { mutableStateOf(false) }

    var showAddEditWishSheet by remember { mutableStateOf(false) }
    var editingWish by remember { mutableStateOf<WishItem?>(null) }
    var detailWish by remember { mutableStateOf<WishItem?>(null) }

    LaunchedEffect(state.snackbarMessage) {
        val message = state.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearSnackbar()
    }

    val holidayMap = remember(state.holidays) {
        state.holidays.associateBy { it.id }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    Column {
                        Text(
                            text = "Список Бажань",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "Локальна БД SQLite · ${state.totalWishesCount} бажань",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showNotificationSheet = true }) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = "Сповіщення"
                        )
                    }

                    IconButton(onClick = {
                        showSearchBar = !showSearchBar
                        if (!showSearchBar && state.searchQuery.isNotEmpty()) {
                            viewModel.updateSearchQuery("")
                        }
                    }) {
                        Icon(
                            imageVector = if (showSearchBar) Icons.Rounded.Close else Icons.Rounded.Search,
                            contentDescription = "Пошук"
                        )
                    }

                    Box {
                        IconButton(onClick = { showSortMenu = true }) {
                            Icon(Icons.AutoMirrored.Rounded.Sort, contentDescription = "Сортування")
                        }
                        DropdownMenu(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false }
                        ) {
                            WishSortOption.entries.forEach { option ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = option.labelUa,
                                            fontWeight = if (state.sortOption == option) {
                                                FontWeight.Bold
                                            } else {
                                                FontWeight.Normal
                                            }
                                        )
                                    },
                                    onClick = {
                                        viewModel.updateSortOption(option)
                                        showSortMenu = false
                                    }
                                )
                            }
                        }
                    }

                    Box {
                        IconButton(onClick = { showMoreMenu = true }) {
                            Icon(Icons.Rounded.MoreVert, contentDescription = "Меню")
                        }
                        DropdownMenu(
                            expanded = showMoreMenu,
                            onDismissRequest = { showMoreMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Додати свято") },
                                onClick = {
                                    showMoreMenu = false
                                    showAddHolidayDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Керувати святами") },
                                onClick = {
                                    showMoreMenu = false
                                    showManageHolidaysDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Відновити демо-дані") },
                                onClick = {
                                    showMoreMenu = false
                                    viewModel.resetDemoData()
                                }
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (state.holidays.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = {
                        editingWish = null
                        showAddEditWishSheet = true
                    },
                    icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                    text = { Text("Додати бажання") },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(18.dp)
                )
            }
        }
    ) { innerPadding ->
        if (state.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 4.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "search_bar") {
                AnimatedVisibility(visible = showSearchBar) {
                    OutlinedTextField(
                        value = state.searchQuery,
                        onValueChange = viewModel::updateSearchQuery,
                        placeholder = { Text("Пошук за назвою, описом або магазином...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (state.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Очистити")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item(key = "holiday_chips") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item(key = "all_holidays") {
                        FilterChip(
                            selected = state.selectedHolidayId == null,
                            onClick = { viewModel.selectHoliday(null) },
                            label = { Text("Усі (${state.totalWishesCount})") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Celebration,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }

                    items(state.holidays, key = { it.id }) { holiday ->
                        val isNearest = state.nearestHoliday?.id == holiday.id
                        val shortDays = FormatUtils.formatDaysShort(holiday.targetDateMillis)
                        FilterChip(
                            selected = state.selectedHolidayId == holiday.id,
                            onClick = { viewModel.selectHoliday(holiday.id) },
                            label = {
                                Text(
                                    if (isNearest) "${holiday.name} · $shortDays"
                                    else holiday.name
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = holiday.icon.toImageVector(),
                                    contentDescription = null,
                                    tint = Color(holiday.accentColorHex),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }

                    item(key = "add_holiday_chip") {
                        AssistChip(
                            onClick = { showAddHolidayDialog = true },
                            label = { Text("Свято") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }
                }
            }

            item(key = "hero_banner") {
                NearestHolidayBanner(
                    activeHoliday = state.activeHoliday,
                    nearestHoliday = state.nearestHoliday,
                    stats = state.stats
                )
            }

            item(key = "list_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Побажання (${state.wishes.size})",
                        style = MaterialTheme.typography.titleLarge
                    )
                    FilterChip(
                        selected = state.onlyPending,
                        onClick = viewModel::toggleOnlyPending,
                        label = { Text("Лише активні") }
                    )
                }
            }

            if (state.wishes.isEmpty()) {
                item(key = "empty_state") {
                    EmptyWishListState(
                        hasHolidays = state.holidays.isNotEmpty(),
                        isFiltered = state.searchQuery.isNotBlank() || state.onlyPending,
                        onAddWish = {
                            editingWish = null
                            showAddEditWishSheet = true
                        },
                        onAddHoliday = { showAddHolidayDialog = true }
                    )
                }
            } else {
                items(state.wishes, key = { it.id }) { wish ->
                    WishItemCard(
                        wish = wish,
                        holiday = holidayMap[wish.holidayId],
                        showHolidayTag = state.selectedHolidayId == null,
                        onCardClick = { detailWish = wish },
                        onToggleFulfilled = { viewModel.toggleWishFulfilled(wish) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }

    if (showAddEditWishSheet) {
        AddEditWishSheet(
            holidays = state.holidays,
            defaultHolidayId = state.selectedHolidayId ?: state.nearestHoliday?.id,
            editingWish = editingWish,
            onDismiss = {
                showAddEditWishSheet = false
                editingWish = null
            },
            onSave = { holidayId, title, description, price, priority, storeNote, artwork, pickedUri, keepFile ->
                viewModel.saveWish(
                    editingWish = editingWish,
                    holidayId = holidayId,
                    title = title,
                    description = description,
                    price = price,
                    priority = priority,
                    storeNote = storeNote,
                    selectedArtwork = artwork,
                    pickedImageUri = pickedUri,
                    keepExistingFilePath = keepFile
                )
                showAddEditWishSheet = false
                editingWish = null
            }
        )
    }

    detailWish?.let { selected ->
        val currentWish = state.wishes.firstOrNull { it.id == selected.id } ?: selected
        WishDetailSheet(
            wish = currentWish,
            holiday = holidayMap[currentWish.holidayId],
            onDismiss = { detailWish = null },
            onToggleFulfilled = { viewModel.toggleWishFulfilled(currentWish) },
            onEdit = {
                detailWish = null
                editingWish = currentWish
                showAddEditWishSheet = true
            },
            onDelete = {
                detailWish = null
                viewModel.deleteWish(currentWish)
            }
        )
    }

    if (showAddHolidayDialog) {
        AddHolidayDialog(
            onDismiss = { showAddHolidayDialog = false },
            onCreate = { name, dateMillis, icon, colorHex ->
                viewModel.addHoliday(name, dateMillis, icon, colorHex)
                showAddHolidayDialog = false
            }
        )
    }

    if (showManageHolidaysDialog) {
        ManageHolidaysDialog(
            holidays = state.holidays,
            onDismiss = { showManageHolidaysDialog = false },
            onDeleteHoliday = viewModel::deleteHoliday,
            onAddHoliday = {
                showManageHolidaysDialog = false
                showAddHolidayDialog = true
            }
        )
    }

    if (showNotificationSheet) {
        val targetHoliday = state.activeHoliday ?: state.nearestHoliday
        NotificationSettingsSheet(
            targetHoliday = targetHoliday,
            stats = state.stats,
            onDismiss = { showNotificationSheet = false },
            onTriggerNow = { holidayId ->
                showNotificationSheet = false
                WishReminderService.triggerNow(context, holidayId)
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Сповіщення надіслано через WishReminderService")
                }
            },
            onScheduleDelay = { delaySeconds, holidayId ->
                showNotificationSheet = false
                WishReminderService.scheduleAfterDelay(context, delaySeconds, holidayId)
                coroutineScope.launch {
                    snackbarHostState.showSnackbar(
                        "Сервіс запущено! Закрийте додаток — сповіщення прийде через $delaySeconds сек"
                    )
                }
            }
        )
    }
}

@Composable
private fun EmptyWishListState(
    hasHolidays: Boolean,
    isFiltered: Boolean,
    onAddWish: () -> Unit,
    onAddHoliday: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CardGiftcard,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp)
            )
            Text(
                text = when {
                    !hasHolidays -> "Ще немає жодного свята"
                    isFiltered -> "За вашим фільтром нічого не знайдено"
                    else -> "Список бажань для цього свята порожній"
                },
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Text(
                text = when {
                    !hasHolidays -> "Створіть найближче свято, щоб планувати подарунки."
                    isFiltered -> "Спробуйте змінити запит пошуку або показати всі бажання."
                    else -> "Додайте перше побажання з фото, описом і вартістю — усе збережеться в SQLite."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            if (!hasHolidays) {
                Button(onClick = onAddHoliday) {
                    Text("Створити свято")
                }
            } else if (!isFiltered) {
                Button(onClick = onAddWish) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Додати бажання")
                }
            }
        }
    }
}

@Composable
private fun ManageHolidaysDialog(
    holidays: List<Holiday>,
    onDismiss: () -> Unit,
    onDeleteHoliday: (Holiday) -> Unit,
    onAddHoliday: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Свята в базі даних") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (holidays.isEmpty()) {
                    Text("Список свят порожній.")
                } else {
                    holidays.forEach { holiday ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = holiday.icon.toImageVector(),
                                        contentDescription = null,
                                        tint = Color(holiday.accentColorHex),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column {
                                        Text(
                                            text = holiday.name,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                        Text(
                                            text = FormatUtils.formatDate(holiday.targetDateMillis),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(onClick = { onDeleteHoliday(holiday) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Видалити свято",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onAddHoliday) {
                Text("Додати свято")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Закрити")
            }
        }
    )
}
