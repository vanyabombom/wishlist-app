package com.example.newproj.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import android.graphics.BitmapFactory
import androidx.compose.runtime.produceState
import com.example.newproj.data.model.GiftArtwork
import com.example.newproj.data.model.Holiday
import com.example.newproj.data.model.WishImageType
import com.example.newproj.data.model.WishItem
import com.example.newproj.data.model.WishPriority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditWishSheet(
    holidays: List<Holiday>,
    defaultHolidayId: Long?,
    editingWish: WishItem?,
    onDismiss: () -> Unit,
    onSave: (
        holidayId: Long,
        title: String,
        description: String,
        price: Double,
        priority: WishPriority,
        storeNote: String,
        artwork: GiftArtwork,
        pickedImageUri: Uri?,
        keepExistingFilePath: String?
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current

    var selectedHolidayId by remember(editingWish, defaultHolidayId) {
        mutableStateOf(
            editingWish?.holidayId
                ?: defaultHolidayId
                ?: holidays.firstOrNull()?.id
                ?: 0L
        )
    }
    var title by remember(editingWish) { mutableStateOf(editingWish?.title ?: "") }
    var description by remember(editingWish) { mutableStateOf(editingWish?.description ?: "") }
    var priceText by remember(editingWish) {
        mutableStateOf(
            if (editingWish != null) {
                if (editingWish.price % 1.0 == 0.0) editingWish.price.toLong().toString()
                else editingWish.price.toString()
            } else {
                ""
            }
        )
    }
    var storeNote by remember(editingWish) { mutableStateOf(editingWish?.storeNote ?: "") }
    var priority by remember(editingWish) {
        mutableStateOf(editingWish?.priority ?: WishPriority.MEDIUM)
    }
    var selectedArtwork by remember(editingWish) {
        mutableStateOf(
            if (editingWish?.imageType == WishImageType.PRESET) {
                GiftArtwork.fromKey(editingWish.imageValue)
            } else {
                GiftArtwork.GIFT_BOX
            }
        )
    }
    var pickedImageUri by remember(editingWish) { mutableStateOf<Uri?>(null) }
    var existingFilePath by remember(editingWish) {
        mutableStateOf(
            if (editingWish?.imageType == WishImageType.FILE) editingWish.imageValue else null
        )
    }

    var titleError by remember { mutableStateOf<String?>(null) }
    var priceError by remember { mutableStateOf<String?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pickedImageUri = uri
            existingFilePath = null
        }
    }

    val pickedPreviewBitmap by produceState<android.graphics.Bitmap?>(initialValue = null, pickedImageUri) {
        value = pickedImageUri?.let { uri ->
            withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream)
                    }
                }.getOrNull()
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (editingWish == null) "Нове бажання" else "Редагувати бажання",
                    style = MaterialTheme.typography.headlineSmall
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Закрити")
                }
            }

            // Holiday selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Свято",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    holidays.forEach { holiday ->
                        FilterChip(
                            selected = holiday.id == selectedHolidayId,
                            onClick = { selectedHolidayId = holiday.id },
                            label = { Text(holiday.name) },
                            leadingIcon = {
                                Icon(
                                    imageVector = holiday.icon.toImageVector(),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        )
                    }
                }
            }

            // Image picker + Preset artwork gallery
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Зображення",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (pickedPreviewBitmap != null) {
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
                        ) {
                            Image(
                                bitmap = pickedPreviewBitmap!!.asImageBitmap(),
                                contentDescription = "Обране фото",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    } else if (!existingFilePath.isNullOrBlank()) {
                        WishImageThumbnail(
                            imageType = WishImageType.FILE,
                            imageValue = existingFilePath!!,
                            size = 76.dp,
                            cornerRadius = 16.dp
                        )
                    } else {
                        WishImageThumbnail(
                            imageType = WishImageType.PRESET,
                            imageValue = selectedArtwork.key,
                            size = 76.dp,
                            cornerRadius = 16.dp
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = {
                                imagePickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AddPhotoAlternate,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Обрати фото з галереї")
                        }
                        if (pickedImageUri != null || !existingFilePath.isNullOrBlank()) {
                            Text(
                                text = "Скинути фото до іконки",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.clickable {
                                    pickedImageUri = null
                                    existingFilePath = null
                                }
                            )
                        }
                    }
                }

                Text(
                    text = "Або оберіть ілюстрацію:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GiftArtwork.entries.forEach { artwork ->
                        val style = artwork.toStyle()
                        val isSelected = pickedImageUri == null &&
                            existingFilePath == null &&
                            selectedArtwork == artwork
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Brush.linearGradient(listOf(style.startColor, style.endColor)))
                                .then(
                                    if (isSelected) {
                                        Modifier.border(
                                            2.5.dp,
                                            MaterialTheme.colorScheme.onSurface,
                                            RoundedCornerShape(14.dp)
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable {
                                    pickedImageUri = null
                                    existingFilePath = null
                                    selectedArtwork = artwork
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = style.icon,
                                contentDescription = artwork.labelUa,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    titleError = null
                },
                label = { Text("Назва бажання *") },
                placeholder = { Text("Наприклад: Механічна клавіатура") },
                isError = titleError != null,
                supportingText = titleError?.let { msg -> { Text(msg) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Опис") },
                placeholder = { Text("Модель, колір, розмір або чому це важливо") },
                minLines = 2,
                maxLines = 4,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = {
                        priceText = it
                        priceError = null
                    },
                    label = { Text("Вартість *") },
                    placeholder = { Text("2500") },
                    suffix = { Text("₴") },
                    isError = priceError != null,
                    supportingText = priceError?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = storeNote,
                    onValueChange = { storeNote = it },
                    label = { Text("Де купити") },
                    placeholder = { Text("Rozetka, сайт...") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier.weight(1f)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Пріоритет",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WishPriority.entries.forEach { item ->
                        FilterChip(
                            selected = priority == item,
                            onClick = { priority = item },
                            label = { Text(item.labelUa) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    val trimmedTitle = title.trim()
                    val parsedPrice = priceText.trim().replace(',', '.').toDoubleOrNull()
                    var valid = true
                    if (trimmedTitle.isEmpty()) {
                        titleError = "Введіть назву бажання"
                        valid = false
                    }
                    if (parsedPrice == null || parsedPrice < 0.0) {
                        priceError = "Вкажіть коректну вартість"
                        valid = false
                    }
                    if (valid && parsedPrice != null && selectedHolidayId != 0L) {
                        onSave(
                            selectedHolidayId,
                            trimmedTitle,
                            description.trim(),
                            parsedPrice,
                            priority,
                            storeNote.trim(),
                            selectedArtwork,
                            pickedImageUri,
                            existingFilePath
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = if (editingWish == null) "Додати до списку" else "Зберегти зміни",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}
