package com.example.newproj.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.newproj.data.model.Holiday
import com.example.newproj.data.model.WishItem
import com.example.newproj.data.model.WishPriority
import com.example.newproj.ui.util.FormatUtils

/**
 * Custom layout for each WishList item displaying:
 * - Image (gallery photo or illustrated gift preset)
 * - Title & priority badge
 * - Description
 * - Price badge, holiday tag (optional), store note, and fulfilled toggle
 */
@Composable
fun WishItemCard(
    wish: WishItem,
    holiday: Holiday?,
    showHolidayTag: Boolean,
    onCardClick: () -> Unit,
    onToggleFulfilled: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentAlpha = if (wish.isFulfilled) 0.72f else 1f
    val priorityColors = when (wish.priority) {
        WishPriority.HIGH -> Color(0xFFD94F4F) to Color(0xFFFFE7E7)
        WishPriority.MEDIUM -> Color(0xFFB87B14) to Color(0xFFFFF2D6)
        WishPriority.LOW -> Color(0xFF3E6B89) to Color(0xFFE4F1FA)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onCardClick),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (wish.isFulfilled) {
                MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        shadowElevation = if (wish.isFulfilled) 0.dp else 2.dp
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .alpha(contentAlpha),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            WishImageThumbnail(
                imageType = wish.imageType,
                imageValue = wish.imageValue,
                isFulfilled = wish.isFulfilled,
                size = 92.dp,
                cornerRadius = 18.dp
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = wish.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            textDecoration = if (wish.isFulfilled) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    IconButton(
                        onClick = onToggleFulfilled,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = if (wish.isFulfilled) {
                                Icons.Rounded.CheckCircle
                            } else {
                                Icons.Rounded.RadioButtonUnchecked
                            },
                            contentDescription = if (wish.isFulfilled) "Здійснено" else "Позначити здійсненим",
                            tint = if (wish.isFulfilled) {
                                MaterialTheme.colorScheme.secondary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }

                if (wish.description.isNotBlank()) {
                    Text(
                        text = wish.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = FormatUtils.formatPrice(wish.price, wish.currency),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }

                    Surface(
                        color = priorityColors.second,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = wish.priority.labelUa,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = priorityColors.first,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }

                if (showHolidayTag || wish.storeNote.isNotBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (showHolidayTag && holiday != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = holiday.icon.toImageVector(),
                                    contentDescription = null,
                                    tint = Color(holiday.accentColorHex),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = holiday.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (wish.storeNote.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Storefront,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = wish.storeNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
