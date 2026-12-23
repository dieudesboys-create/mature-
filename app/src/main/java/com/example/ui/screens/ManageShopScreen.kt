package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DefaultCatalog
import com.example.data.ProductEntity
import com.example.data.ShopProfileEntity
import com.example.ui.BoutiqueUiState
import com.example.ui.components.ProductImage
import com.example.ui.components.StockStatusPill
import com.example.ui.components.WhatsAppButton
import com.example.util.buildCatalogShareText
import com.example.util.buildWhatsAppGreeting
import com.example.util.formatFcfa
import com.example.util.openWhatsApp
import com.example.util.shareCatalog

@Composable
fun ManageShopScreen(
    uiState: BoutiqueUiState,
    onSaveShopProfile: (ShopProfileEntity) -> Unit,
    onSaveProduct: (ProductEntity, Boolean) -> Unit,
    onDeleteProduct: (ProductEntity) -> Unit,
    onToggleStock: (ProductEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val shop = uiState.shopProfile

    var shopName by remember { mutableStateOf(shop.shopName) }
    var tagline by remember { mutableStateOf(shop.tagline) }
    var whatsappPhone by remember { mutableStateOf(shop.whatsappPhone) }
    var city by remember { mutableStateOf(shop.city) }
    var hours by remember { mutableStateOf(shop.hours) }
    var deliveryFeeText by remember { mutableStateOf(shop.deliveryFeeFcfa.toString()) }
    var freeFromText by remember { mutableStateOf(shop.freeDeliveryFromFcfa.toString()) }

    LaunchedEffect(shop) {
        shopName = shop.shopName
        tagline = shop.tagline
        whatsappPhone = shop.whatsappPhone
        city = shop.city
        hours = shop.hours
        deliveryFeeText = shop.deliveryFeeFcfa.toString()
        freeFromText = shop.freeDeliveryFromFcfa.toString()
    }

    var editorOpen by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var productToDelete by remember { mutableStateOf<ProductEntity?>(null) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.background,
        unfocusedContainerColor = MaterialTheme.colorScheme.background,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
    )

    Box(
        contentAlignment = Alignment.TopCenter,
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ma boutique",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Personnalisez vos infos, prix FCFA & WhatsApp",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            val text = buildCatalogShareText(shop, uiState.allProducts)
                            shareCatalog(context, text)
                        },
                        modifier = Modifier.testTag("share_catalog_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = stringResource(R.string.cd_share_catalog),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Quick Stats Strip
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    MiniStatCard(
                        label = "Produits",
                        value = uiState.allProducts.size.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    MiniStatCard(
                        label = "En promo",
                        value = uiState.allProducts.count {
                            it.originalPriceFcfa != null && it.originalPriceFcfa > it.priceFcfa
                        }.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    MiniStatCard(
                        label = "Livraison",
                        value = if (shop.deliveryFeeFcfa == 0L) "Gratuite" else formatFcfa(shop.deliveryFeeFcfa),
                        modifier = Modifier.weight(1.3f)
                    )
                }
            }

            // Business Identity & WhatsApp Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Storefront,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Identité & WhatsApp",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        OutlinedTextField(
                            value = shopName,
                            onValueChange = { shopName = it },
                            label = { Text("Nom de la boutique") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("shop_name_input")
                        )

                        OutlinedTextField(
                            value = tagline,
                            onValueChange = { tagline = it },
                            label = { Text("Slogan court") },
                            maxLines = 2,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = whatsappPhone,
                            onValueChange = { whatsappPhone = it },
                            label = { Text("Numéro WhatsApp (avec indicatif)") },
                            placeholder = { Text("+2250700000000") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("shop_whatsapp_input")
                        )

                        Text(
                            text = "Indicatifs rapides :",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(DefaultCatalog.countryCodes) { (code, country) ->
                                val selected = whatsappPhone.startsWith(code)
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        val rest = whatsappPhone.replace(Regex("^\\+\\d{3}"), "")
                                        whatsappPhone = "$code$rest"
                                    },
                                    label = { Text("$code $country") },
                                    shape = RoundedCornerShape(50),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = city,
                                onValueChange = { city = it },
                                label = { Text("Ville / Pays") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = hours,
                                onValueChange = { hours = it },
                                label = { Text("Horaires") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = deliveryFeeText,
                                onValueChange = { deliveryFeeText = it.filter { c -> c.isDigit() } },
                                label = { Text("Livraison (FCFA)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = freeFromText,
                                onValueChange = { freeFromText = it.filter { c -> c.isDigit() } },
                                label = { Text("Offerte dès (FCFA)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = fieldColors,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Button(
                            onClick = {
                                onSaveShopProfile(
                                    shop.copy(
                                        shopName = shopName.trim().ifBlank { "Boutique Kora" },
                                        tagline = tagline.trim(),
                                        whatsappPhone = whatsappPhone.trim(),
                                        city = city.trim(),
                                        hours = hours.trim(),
                                        deliveryFeeFcfa = deliveryFeeText.toLongOrNull() ?: 0L,
                                        freeDeliveryFromFcfa = freeFromText.toLongOrNull() ?: 0L
                                    )
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_shop_profile_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Enregistrer la boutique")
                        }

                        WhatsAppButton(
                            text = "Tester le bouton WhatsApp",
                            onClick = {
                                val tempProfile = shop.copy(
                                    shopName = shopName.trim().ifBlank { shop.shopName },
                                    whatsappPhone = whatsappPhone.trim()
                                )
                                openWhatsApp(
                                    context,
                                    tempProfile.whatsappPhone,
                                    buildWhatsAppGreeting(tempProfile)
                                )
                            },
                            testTag = "test_whatsapp_button",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Product Management Header
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp)
                ) {
                    Text(
                        text = "Mes produits (${uiState.allProducts.size})",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Button(
                        onClick = {
                            editingProduct = null
                            editorOpen = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("add_product_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ajouter")
                    }
                }
            }

            items(items = uiState.allProducts, key = { it.id }) { product ->
                ManageProductRow(
                    product = product,
                    onEdit = {
                        editingProduct = product
                        editorOpen = true
                    },
                    onDelete = { productToDelete = product },
                    onToggleStock = { onToggleStock(product) }
                )
            }

            // Share Catalog Footer Button
            item {
                OutlinedButton(
                    onClick = {
                        val text = buildCatalogShareText(shop, uiState.allProducts)
                        shareCatalog(context, text)
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("footer_share_catalog_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Partager la liste des prix sur WhatsApp / SMS")
                }
            }
        }
    }

    if (editorOpen) {
        ProductEditorSheet(
            existingProduct = editingProduct,
            onDismiss = { editorOpen = false },
            onSave = onSaveProduct
        )
    }

    productToDelete?.let { pending ->
        AlertDialog(
            onDismissRequest = { productToDelete = null },
            title = { Text("Supprimer ce produit ?") },
            text = { Text("« ${pending.name} » sera retiré de votre catalogue.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteProduct(pending)
                        productToDelete = null
                    }
                ) {
                    Text("Supprimer", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { productToDelete = null }) {
                    Text("Annuler")
                }
            }
        )
    }
}

@Composable
private fun MiniStatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum"
                ),
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ManageProductRow(
    product: ProductEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleStock: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp)
        ) {
            ProductImage(
                imageRef = product.imageRef,
                contentDescription = product.name,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${formatFcfa(product.priceFcfa)} • ${product.category}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onToggleStock)
                ) {
                    StockStatusPill(statusLabel = product.stockStatus)
                }
            }
            IconButton(
                onClick = onEdit,
                modifier = Modifier.testTag("edit_product_${product.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = stringResource(R.string.cd_edit_product),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_product_${product.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = stringResource(R.string.cd_delete_product),
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
