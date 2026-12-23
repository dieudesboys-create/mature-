package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.StockStatus
import com.example.ui.theme.PromoRed
import com.example.ui.theme.PromoSoft
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WhatsAppGreen
import com.example.ui.theme.WhatsAppSoft
import com.example.util.formatFcfa
import com.example.util.isPresetImage
import com.example.util.resolvePresetDrawable

/** Crisp WhatsApp-style speech bubble + handset glyph for unmistakable order CTAs. */
val WhatsAppGlyph: ImageVector by lazy {
    ImageVector.Builder(
        name = "WhatsAppGlyph",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(fill = SolidColor(Color.White)) {
            moveTo(12.04f, 2f)
            curveTo(6.58f, 2f, 2.13f, 6.45f, 2.13f, 11.91f)
            curveTo(2.13f, 13.66f, 2.59f, 15.36f, 3.45f, 16.86f)
            lineTo(2.05f, 22f)
            lineTo(7.3f, 20.62f)
            curveTo(8.75f, 21.41f, 10.38f, 21.83f, 12.04f, 21.83f)
            curveTo(17.5f, 21.83f, 21.95f, 17.38f, 21.95f, 11.92f)
            curveTo(21.95f, 9.27f, 20.92f, 6.78f, 19.05f, 4.91f)
            curveTo(17.18f, 3.03f, 14.69f, 2f, 12.04f, 2f)
            close()
            moveTo(12.05f, 3.67f)
            curveTo(14.25f, 3.67f, 16.31f, 4.53f, 17.87f, 6.09f)
            curveTo(19.42f, 7.65f, 20.28f, 9.72f, 20.28f, 11.92f)
            curveTo(20.28f, 16.46f, 16.58f, 20.15f, 12.04f, 20.15f)
            curveTo(10.56f, 20.15f, 9.11f, 19.76f, 7.85f, 19.0f)
            lineTo(7.55f, 18.83f)
            lineTo(4.43f, 19.65f)
            lineTo(5.26f, 16.61f)
            lineTo(5.06f, 16.29f)
            curveTo(4.24f, 14.99f, 3.81f, 13.47f, 3.81f, 11.91f)
            curveTo(3.81f, 7.37f, 7.5f, 3.67f, 12.05f, 3.67f)
            close()
            moveTo(8.53f, 7.33f)
            curveTo(8.37f, 7.33f, 8.1f, 7.39f, 7.87f, 7.64f)
            curveTo(7.65f, 7.89f, 7.01f, 8.49f, 7.01f, 9.71f)
            curveTo(7.01f, 10.93f, 7.9f, 12.11f, 8.02f, 12.27f)
            curveTo(8.14f, 12.44f, 9.77f, 14.94f, 12.25f, 16.01f)
            curveTo(12.84f, 16.27f, 13.3f, 16.42f, 13.66f, 16.53f)
            curveTo(14.25f, 16.72f, 14.79f, 16.69f, 15.22f, 16.63f)
            curveTo(15.7f, 16.56f, 16.68f, 16.03f, 16.89f, 15.45f)
            curveTo(17.1f, 14.87f, 17.1f, 14.38f, 17.04f, 14.27f)
            curveTo(16.97f, 14.17f, 16.81f, 14.11f, 16.56f, 13.98f)
            curveTo(16.31f, 13.86f, 15.09f, 13.26f, 14.87f, 13.18f)
            curveTo(14.64f, 13.1f, 14.48f, 13.06f, 14.31f, 13.3f)
            curveTo(14.15f, 13.55f, 13.67f, 14.11f, 13.53f, 14.27f)
            curveTo(13.38f, 14.44f, 13.24f, 14.46f, 12.99f, 14.33f)
            curveTo(12.74f, 14.21f, 11.94f, 13.95f, 11.0f, 13.1f)
            curveTo(10.26f, 12.44f, 9.77f, 11.63f, 9.62f, 11.38f)
            curveTo(9.48f, 11.13f, 9.6f, 11.0f, 9.73f, 10.87f)
            curveTo(9.84f, 10.76f, 9.98f, 10.58f, 10.1f, 10.44f)
            curveTo(10.23f, 10.29f, 10.27f, 10.19f, 10.35f, 10.02f)
            curveTo(10.43f, 9.86f, 10.39f, 9.71f, 10.33f, 9.59f)
            curveTo(10.27f, 9.46f, 9.77f, 8.25f, 9.57f, 7.75f)
            curveTo(9.37f, 7.27f, 9.16f, 7.34f, 9.01f, 7.33f)
            curveTo(8.87f, 7.32f, 8.7f, 7.33f, 8.53f, 7.33f)
            close()
        }
    }.build()
}

@Composable
fun ProductImage(
    imageRef: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    if (isPresetImage(imageRef)) {
        Image(
            painter = painterResource(id = resolvePresetDrawable(imageRef)),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        val context = LocalContext.current
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(imageRef)
                .crossfade(true)
                .error(R.drawable.img_prod_tote)
                .placeholder(R.drawable.img_prod_tote)
                .build(),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}

@Composable
fun WhatsAppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "whatsapp_order_button",
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = WhatsAppGreen,
            contentColor = Color.White,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        modifier = modifier
            .height(54.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = WhatsAppGlyph,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun FcfaPriceBlock(
    priceFcfa: Long,
    originalPriceFcfa: Long? = null,
    large: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        if (originalPriceFcfa != null && originalPriceFcfa > priceFcfa) {
            Text(
                text = formatFcfa(originalPriceFcfa),
                style = if (large) {
                    MaterialTheme.typography.bodyMedium
                } else {
                    MaterialTheme.typography.bodySmall
                }.copy(
                    textDecoration = TextDecoration.LineThrough,
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false
            )
        }
        Text(
            text = formatFcfa(priceFcfa),
            style = if (large) {
                MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                )
            } else {
                MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                )
            },
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
fun ProductBadgePill(
    label: String,
    modifier: Modifier = Modifier
) {
    if (label.isBlank()) return
    val isPromo = label.contains("promo", ignoreCase = true) || label.contains("%")
    val bgColor = if (isPromo) PromoRed else MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
    val fgColor = if (isPromo) Color.White else MaterialTheme.colorScheme.onSurface

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        tonalElevation = 1.dp,
        modifier = modifier
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = fgColor,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun StockStatusPill(
    statusLabel: String,
    modifier: Modifier = Modifier
) {
    val status = StockStatus.fromLabel(statusLabel)
    val (bg, fg) = when (status) {
        StockStatus.IN_STOCK -> WhatsAppSoft to SuccessGreen
        StockStatus.LOW_STOCK -> Color(0xFFFEF3DC) to WarningAmber
        StockStatus.PRE_ORDER -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        StockStatus.OUT_OF_STOCK -> PromoSoft to PromoRed
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(fg)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
fun QuantityStepper(
    quantity: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier,
    minValue: Int = 1
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            IconButton(
                onClick = onDecrease,
                enabled = quantity > minValue || minValue == 0,
                modifier = Modifier.testTag("qty_decrease_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Remove,
                    contentDescription = stringResource(R.string.cd_decrease_qty),
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = quantity.toString(),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            IconButton(
                onClick = onIncrease,
                modifier = Modifier.testTag("qty_increase_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.cd_increase_qty),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun QuickAddIconButton(
    onClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    testTag: String = "quick_add_button"
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(38.dp)
            .clip(CircleShape)
            .background(
                if (enabled) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = stringResource(R.string.cd_add_to_cart),
            tint = if (enabled) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun QuickWhatsAppIconBadge(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "header_whatsapp_button"
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(44.dp)
            .clip(CircleShape)
            .background(WhatsAppGreen)
            .border(1.5.dp, Color.White.copy(alpha = 0.2f), CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = WhatsAppGlyph,
            contentDescription = stringResource(R.string.cd_whatsapp_button),
            tint = Color.White,
            modifier = Modifier.size(22.dp)
        )
    }
}
