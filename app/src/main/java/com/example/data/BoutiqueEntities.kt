package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val description: String,
    val priceFcfa: Long,
    val originalPriceFcfa: Long? = null,
    val imageRef: String, // "preset:tote", "preset:shea", "preset:wax", "preset:hero", or a URI string
    val badge: String = "",
    val stockStatus: String = StockStatus.IN_STOCK.label,
    val isFeatured: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "shop_profile")
data class ShopProfileEntity(
    @PrimaryKey val id: Int = 1,
    val shopName: String = "Boutique Kora",
    val tagline: String = "Créations artisanales, mode & soins naturels livrés chez vous",
    val whatsappPhone: String = "+2250700000000",
    val city: String = "Abidjan, Côte d'Ivoire",
    val hours: String = "Lun – Sam • 08h30 à 20h00",
    val deliveryFeeFcfa: Long = 1500,
    val freeDeliveryFromFcfa: Long = 35000,
    val welcomeNote: String = "Livraison express • Paiement à la livraison ou Mobile Money"
)

data class CartItem(
    val product: ProductEntity,
    val quantity: Int
) {
    val lineTotalFcfa: Long get() = product.priceFcfa * quantity
}

enum class StockStatus(val label: String) {
    IN_STOCK("En stock"),
    LOW_STOCK("Stock limité"),
    PRE_ORDER("Sur commande"),
    OUT_OF_STOCK("Épuisé");

    companion object {
        fun fromLabel(label: String): StockStatus =
            entries.firstOrNull { it.label.equals(label, ignoreCase = true) } ?: IN_STOCK
    }
}

enum class PaymentMethod(val label: String) {
    CASH_ON_DELIVERY("À la livraison"),
    MOBILE_MONEY("Mobile Money"),
    WAVE("Wave")
}

object DefaultCatalog {
    val categories = listOf("Tout", "Accessoires", "Beauté", "Mode", "Maison")
    val editableCategories = listOf("Accessoires", "Beauté", "Mode", "Maison")
    val countryCodes = listOf(
        "+225" to "Côte d'Ivoire",
        "+221" to "Sénégal",
        "+237" to "Cameroun",
        "+229" to "Bénin",
        "+228" to "Togo",
        "+241" to "Gabon",
        "+226" to "Burkina Faso",
        "+223" to "Mali"
    )
    val presetImageOptions = listOf(
        "preset:tote" to "Sac raphia",
        "preset:shea" to "Soins naturels",
        "preset:wax" to "Tissus wax",
        "preset:hero" to "Vitrine artisanale"
    )

    fun seedShopProfile() = ShopProfileEntity()

    fun seedProducts(): List<ProductEntity> = listOf(
        ProductEntity(
            name = "Cabas Kora en Raphia & Cuir",
            category = "Accessoires",
            description = "Sac cabas tressé à la main avec anses renforcées en cuir cognac et doublure en coton naturel. Idéal pour la ville comme pour le week-end.",
            priceFcfa = 18500,
            originalPriceFcfa = 22000,
            imageRef = "preset:tote",
            badge = "Populaire",
            stockStatus = StockStatus.IN_STOCK.label,
            isFeatured = true
        ),
        ProductEntity(
            name = "Duo Karité Fouetté & Huile Baobab",
            category = "Beauté",
            description = "Beurre de karité pur non raffiné fouetté à froid (200 ml) accompagné d'un sérum d'huile précieuse de baobab bio (50 ml) pour peau et cheveux.",
            priceFcfa = 12500,
            originalPriceFcfa = null,
            imageRef = "preset:shea",
            badge = "Bio",
            stockStatus = StockStatus.IN_STOCK.label,
            isFeatured = true
        ),
        ProductEntity(
            name = "Coffret Tissus Wax Soleil",
            category = "Mode",
            description = "Assortiment de 3 coupes de coton wax premium aux teintes terracotta, ocre doré et indigo. Motifs géométriques modernes, grand teint.",
            priceFcfa = 24000,
            originalPriceFcfa = 28500,
            imageRef = "preset:wax",
            badge = "Promo",
            stockStatus = StockStatus.LOW_STOCK.label,
            isFeatured = true
        ),
        ProductEntity(
            name = "Étole Artisanale Indigo & Ocre",
            category = "Mode",
            description = "Grande étole légère en coton tissé finement, bordée de motifs géométriques d'inspiration ouest-africaine. Finitions main.",
            priceFcfa = 9500,
            originalPriceFcfa = null,
            imageRef = "preset:wax",
            badge = "Nouveau",
            stockStatus = StockStatus.IN_STOCK.label
        ),
        ProductEntity(
            name = "Huile Précieuse de Baobab 100%",
            category = "Beauté",
            description = "Pressée à première pression à froid, notre huile de baobab nourrit intensément la peau et redonne brillance aux pointes sèches.",
            priceFcfa = 7500,
            originalPriceFcfa = null,
            imageRef = "preset:shea",
            badge = "",
            stockStatus = StockStatus.IN_STOCK.label
        ),
        ProductEntity(
            name = "Coffret Déco Table & Vase Céramique",
            category = "Maison",
            description = "Ensemble harmonieux composé d'un vase en céramique mate et de textiles de table naturels en lin et coton imprimé pour sublimer votre intérieur.",
            priceFcfa = 29000,
            originalPriceFcfa = 33000,
            imageRef = "preset:hero",
            badge = "Édition limitée",
            stockStatus = StockStatus.PRE_ORDER.label
        )
    )
}
