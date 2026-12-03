package com.example.newproj.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Watch
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.newproj.data.model.GiftArtwork
import com.example.newproj.data.model.HolidayIcon
import com.example.newproj.data.model.WishImageType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

fun HolidayIcon.toImageVector(): ImageVector = when (this) {
    HolidayIcon.NEW_YEAR -> Icons.Rounded.AcUnit
    HolidayIcon.CHRISTMAS -> Icons.Rounded.Park
    HolidayIcon.BIRTHDAY -> Icons.Rounded.Cake
    HolidayIcon.VALENTINE -> Icons.Rounded.Favorite
    HolidayIcon.TRAVEL -> Icons.Rounded.FlightTakeoff
    HolidayIcon.CUSTOM -> Icons.Rounded.Celebration
}

fun GiftArtwork.toStyle(): ArtworkStyle = when (this) {
    GiftArtwork.HEADPHONES -> ArtworkStyle(
        icon = Icons.Rounded.Headphones,
        startColor = Color(0xFF3E4E88),
        endColor = Color(0xFF6B7FD7)
    )
    GiftArtwork.SMARTWATCH -> ArtworkStyle(
        icon = Icons.Rounded.Watch,
        startColor = Color(0xFF1F6E68),
        endColor = Color(0xFF3BA89C)
    )
    GiftArtwork.GAMING -> ArtworkStyle(
        icon = Icons.Rounded.SportsEsports,
        startColor = Color(0xFF5A3791),
        endColor = Color(0xFF8B5CF6)
    )
    GiftArtwork.BOOKS -> ArtworkStyle(
        icon = Icons.Rounded.AutoStories,
        startColor = Color(0xFF8A4B2A),
        endColor = Color(0xFFD07C47)
    )
    GiftArtwork.COFFEE -> ArtworkStyle(
        icon = Icons.Rounded.LocalCafe,
        startColor = Color(0xFF6D4432),
        endColor = Color(0xFFB37A5E)
    )
    GiftArtwork.SNEAKERS -> ArtworkStyle(
        icon = Icons.AutoMirrored.Rounded.DirectionsRun,
        startColor = Color(0xFF2E5C8A),
        endColor = Color(0xFF4F93D2)
    )
    GiftArtwork.CAMERA -> ArtworkStyle(
        icon = Icons.Rounded.PhotoCamera,
        startColor = Color(0xFF3A4454),
        endColor = Color(0xFF6B7B93)
    )
    GiftArtwork.TRAVEL -> ArtworkStyle(
        icon = Icons.Rounded.FlightTakeoff,
        startColor = Color(0xFF1D6F8A),
        endColor = Color(0xFF3FB2CE)
    )
    GiftArtwork.JEWELRY -> ArtworkStyle(
        icon = Icons.Rounded.Diamond,
        startColor = Color(0xFFA83268),
        endColor = Color(0xFFE06097)
    )
    GiftArtwork.GIFT_BOX -> ArtworkStyle(
        icon = Icons.Rounded.CardGiftcard,
        startColor = Color(0xFFB83B3B),
        endColor = Color(0xFFE36B5B)
    )
}

data class ArtworkStyle(
    val icon: ImageVector,
    val startColor: Color,
    val endColor: Color
)

@Composable
fun WishImageThumbnail(
    imageType: WishImageType,
    imageValue: String,
    isFulfilled: Boolean = false,
    size: Dp = 88.dp,
    cornerRadius: Dp = 18.dp,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(cornerRadius)
    val loadedBitmap by produceState<Bitmap?>(initialValue = null, imageType, imageValue) {
        value = if (imageType == WishImageType.FILE && imageValue.isNotBlank()) {
            withContext(Dispatchers.IO) {
                val file = File(imageValue)
                if (file.exists()) BitmapFactory.decodeFile(file.absolutePath) else null
            }
        } else {
            null
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .border(1.dp, Color.Black.copy(alpha = 0.08f), shape),
        contentAlignment = Alignment.Center
    ) {
        if (loadedBitmap != null) {
            Image(
                bitmap = loadedBitmap!!.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            val artwork = GiftArtwork.fromKey(imageValue)
            val style = artwork.toStyle()
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(style.startColor, style.endColor)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.14f),
                        radius = this.size.minDimension * 0.42f,
                        center = Offset(this.size.width * 0.85f, this.size.height * 0.18f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.10f),
                        radius = this.size.minDimension * 0.25f,
                        center = Offset(this.size.width * 0.15f, this.size.height * 0.88f)
                    )
                }
                Icon(
                    imageVector = style.icon,
                    contentDescription = artwork.labelUa,
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.44f)
                )
            }
        }

        if (isFulfilled) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF1A5E42).copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Здійснено",
                        tint = Color(0xFF1A5E42),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
