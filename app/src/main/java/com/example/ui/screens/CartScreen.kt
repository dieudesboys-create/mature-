package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CartItem
import com.example.data.PaymentMethod
import com.example.ui.BoutiqueUiState
import com.example.ui.CheckoutDraft
import com.example.ui.components.ProductImage
import com.example.ui.components.QuantityStepper
import com.example.ui.components.WhatsAppButton
import com.example.ui.theme.SuccessGreen
import com.example.util.buildWhatsAppCartMessage
import com.example.util.copyTextToClipboard
import com.example.util.formatFcfa
import com.example.util.openWhatsApp

@Composable
fun CartScreen(
    uiState: BoutiqueUiState,
    onUpdateQuantity: (Long, Int) -> Unit,
    onRemoveItem: (Long) -> Unit,
    onClearCart: () -> Unit,
    onUpdateDraft: ((CheckoutDraft) -> CheckoutDraft) -> Unit,
    onBrowseCatalog: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val items = uiState.cartItems
    val shop = uiState.shopProfile
    val draft = uiState.checkoutDraft

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (items.isEmpty()) {
            EmptyCartState(onBrowseCatalog = onBrowseCatalog)
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp,
                        bottom = 24.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text(
                                    text = "Votre panier",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "${uiState.totalCartCount} ${if (uiState.totalCartCount > 1) "articles" else "article"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(
                                onClick = onClearCart,
                                modifier = Modifier.testTag("clear_cart_button")
                            ) {
                                Text("Vider", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }

                    // Free delivery progress hint
                    if (shop.freeDeliveryFromFcfa > 0) {
                        item {
                            val remaining = (shop.freeDeliveryFromFcfa - uiState.cartSubtotalFcfa).coerceAtLeast(0L)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (remaining == 0L) {
                                    MaterialTheme.colorScheme.tertiaryContainer
                                } else {
                                    MaterialTheme.colorScheme.secondaryContainer
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (remaining == 0L) {
                                        "Félicitations ! La livraison est offerte sur cette commande."
                                    } else {
                                        "Ajoutez ${formatFcfa(remaining)} pour profiter de la livraison offerte."
                                    },
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = if (remaining == 0L) {
                                        SuccessGreen
                                    } else {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    },
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }

                    items(items = items, key = { it.product.id }) { cartItem ->
                        CartLineItemCard(
                            item = cartItem,
                            onDecrease = { onUpdateQuantity(cartItem.product.id, cartItem.quantity - 1) },
                            onIncrease = { onUpdateQuantity(cartItem.product.id, cartItem.quantity + 1) },
                            onRemove = { onRemoveItem(cartItem.product.id) }
                        )
                    }

                    // Checkout Details Form
                    item {
                        CheckoutInfoCard(
                            draft = draft,
                            onUpdateDraft = onUpdateDraft
                        )
                    }

                    // Summary Card
                    item {
                        OrderSummaryCard(
                            subtotalFcfa = uiState.cartSubtotalFcfa,
                            deliveryFeeFcfa = uiState.deliveryFeeFcfa,
                            grandTotalFcfa = uiState.grandTotalFcfa,
                            onCopyOrder = {
                                val text = buildWhatsAppCartMessage(
                                    shop = shop,
                                    items = items,
                                    customerName = draft.customerName,
                                    deliveryZone = draft.deliveryZone,
                                    paymentMethod = draft.paymentMethod,
                                    note = draft.note,
                                    subtotalFcfa = uiState.cartSubtotalFcfa,
                                    deliveryFeeFcfa = uiState.deliveryFeeFcfa
                                )
                                copyTextToClipboard(context, "Commande ${shop.shopName}", text)
                                onShowMessage("Récapitulatif copié dans le presse-papiers")
                            }
                        )
                    }
                }

                // Sticky Bottom WhatsApp Checkout Bar
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp,
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        WhatsAppButton(
                            text = "Commander • ${formatFcfa(uiState.grandTotalFcfa)}",
                            onClick = {
                                val message = buildWhatsAppCartMessage(
                                    shop = shop,
                                    items = items,
                                    customerName = draft.customerName,
                                    deliveryZone = draft.deliveryZone,
                                    paymentMethod = draft.paymentMethod,
                                    note = draft.note,
                                    subtotalFcfa = uiState.cartSubtotalFcfa,
                                    deliveryFeeFcfa = uiState.deliveryFeeFcfa
                                )
                                openWhatsApp(context, shop.whatsappPhone, message)
                            },
                            testTag = "cart_whatsapp_checkout_button",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CartLineItemCard(
    item: CartItem,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cart_item_${item.product.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            ProductImage(
                imageRef = item.product.imageRef,
                contentDescription = item.product.name,
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = item.product.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier.testTag("remove_cart_item_${item.product.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_remove_item),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Text(
                    text = "${formatFcfa(item.product.priceFcfa)} / unité",
                    style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    QuantityStepper(
                        quantity = item.quantity,
                        minValue = 0,
                        onDecrease = onDecrease,
                        onIncrease = onIncrease
                    )
                    Text(
                        text = formatFcfa(item.lineTotalFcfa),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun CheckoutInfoCard(
    draft: CheckoutDraft,
    onUpdateDraft: ((CheckoutDraft) -> CheckoutDraft) -> Unit
) {
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.background,
        unfocusedContainerColor = MaterialTheme.colorScheme.background,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Informations de livraison",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            OutlinedTextField(
                value = draft.customerName,
                onValueChange = { value -> onUpdateDraft { it.copy(customerName = value) } },
                label = { Text("Votre nom") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("checkout_name_input")
            )
            OutlinedTextField(
                value = draft.deliveryZone,
                onValueChange = { value -> onUpdateDraft { it.copy(deliveryZone = value) } },
                label = { Text("Quartier / Ville de livraison") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("checkout_address_input")
            )
            Text(
                text = "Mode de paiement",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PaymentMethod.entries) { method ->
                    val selected = draft.paymentMethod == method
                    FilterChip(
                        selected = selected,
                        onClick = { onUpdateDraft { it.copy(paymentMethod = method) } },
                        label = { Text(method.label) },
                        shape = RoundedCornerShape(50),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("payment_chip_${method.name}")
                    )
                }
            }
            OutlinedTextField(
                value = draft.note,
                onValueChange = { value -> onUpdateDraft { it.copy(note = value) } },
                label = { Text("Note ou taille / couleur (optionnel)") },
                maxLines = 2,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("checkout_note_input")
            )
        }
    }
}

@Composable
private fun OrderSummaryCard(
    subtotalFcfa: Long,
    deliveryFeeFcfa: Long,
    grandTotalFcfa: Long,
    onCopyOrder: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Récapitulatif",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            SummaryLine(label = "Sous-total", value = formatFcfa(subtotalFcfa))
            SummaryLine(
                label = "Livraison",
                value = if (deliveryFeeFcfa == 0L) "Offerte" else formatFcfa(deliveryFeeFcfa),
                valueColor = if (deliveryFeeFcfa == 0L) SuccessGreen else MaterialTheme.colorScheme.onSurface
            )
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.padding(vertical = 4.dp)
            )
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Total à payer",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = formatFcfa(grandTotalFcfa),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedButton(
                onClick = onCopyOrder,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("copy_order_summary_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentCopy,
                    contentDescription = stringResource(R.string.cd_copy_order),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Copier le message de commande")
            }
        }
    }
}

@Composable
private fun SummaryLine(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum"
            ),
            color = valueColor
        )
    }
}

@Composable
private fun EmptyCartState(onBrowseCatalog: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(88.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.ShoppingBag,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.empty_cart_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.empty_cart_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 300.dp)
        )
        Spacer(modifier = Modifier.height(22.dp))
        Button(
            onClick = onBrowseCatalog,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .height(50.dp)
                .testTag("empty_cart_browse_button")
        ) {
            Text(
                text = stringResource(R.string.discover_products),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}
