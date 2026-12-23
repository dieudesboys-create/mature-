package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.R
import com.example.data.CartItem
import com.example.data.PaymentMethod
import com.example.data.ProductEntity
import com.example.data.ShopProfileEntity
import java.text.NumberFormat
import java.util.Locale

private val frenchFormatter: NumberFormat
    get() = NumberFormat.getIntegerInstance(Locale.FRANCE).apply {
        isGroupingUsed = true
    }

/** Formats an integer amount into Francophone FCFA style, e.g. "18 500 FCFA". */
fun formatFcfa(amount: Long): String {
    val formatted = frenchFormatter.format(amount).replace('\u202F', ' ').replace('\u00A0', ' ')
    return "$formatted FCFA"
}

/** Resolves a stored preset key to its bundled drawable resource ID. */
fun resolvePresetDrawable(imageRef: String): Int = when (imageRef) {
    "preset:tote" -> R.drawable.img_prod_tote
    "preset:shea" -> R.drawable.img_prod_shea
    "preset:wax" -> R.drawable.img_prod_wax
    "preset:hero" -> R.drawable.img_hero_boutique
    else -> R.drawable.img_prod_tote
}

fun isPresetImage(imageRef: String): Boolean = imageRef.startsWith("preset:")

/** Keeps digits only so wa.me receives a clean international phone number. */
fun sanitizeWhatsAppPhone(rawPhone: String): String = rawPhone.filter { it.isDigit() }

fun buildWhatsAppGreeting(shop: ShopProfileEntity): String =
    "Bonjour ${shop.shopName}, j'aimerais avoir plus d'informations sur vos produits disponibles."

fun buildWhatsAppProductMessage(
    shop: ShopProfileEntity,
    product: ProductEntity,
    quantity: Int
): String {
    val total = product.priceFcfa * quantity
    return buildString {
        appendLine("Bonjour ${shop.shopName},")
        appendLine("Je souhaite commander :")
        appendLine()
        appendLine("• $quantity x ${product.name}")
        appendLine("  Prix unitaire : ${formatFcfa(product.priceFcfa)}")
        appendLine("  Total article : ${formatFcfa(total)}")
        appendLine()
        append("Merci de me confirmer la disponibilité et la livraison à ${shop.city}.")
    }
}

fun buildWhatsAppCartMessage(
    shop: ShopProfileEntity,
    items: List<CartItem>,
    customerName: String,
    deliveryZone: String,
    paymentMethod: PaymentMethod,
    note: String,
    subtotalFcfa: Long,
    deliveryFeeFcfa: Long
): String {
    val grandTotal = subtotalFcfa + deliveryFeeFcfa
    return buildString {
        appendLine("Bonjour ${shop.shopName},")
        appendLine("Nouvelle commande depuis votre boutique :")
        appendLine()
        items.forEach { item ->
            appendLine("• ${item.quantity} x ${item.product.name} — ${formatFcfa(item.lineTotalFcfa)}")
        }
        appendLine()
        appendLine("Sous-total : ${formatFcfa(subtotalFcfa)}")
        appendLine(
            "Livraison : " + if (deliveryFeeFcfa == 0L) "Offerte" else formatFcfa(deliveryFeeFcfa)
        )
        appendLine("TOTAL À PAYER : ${formatFcfa(grandTotal)}")
        appendLine()
        appendLine("Paiement souhaité : ${paymentMethod.label}")
        if (customerName.isNotBlank()) {
            appendLine("Client : ${customerName.trim()}")
        }
        if (deliveryZone.isNotBlank()) {
            appendLine("Lieu de livraison : ${deliveryZone.trim()}")
        }
        if (note.isNotBlank()) {
            appendLine("Précisions : ${note.trim()}")
        }
        appendLine()
        append("Merci de confirmer ma commande.")
    }
}

fun buildCatalogShareText(shop: ShopProfileEntity, products: List<ProductEntity>): String {
    val phoneDigits = sanitizeWhatsAppPhone(shop.whatsappPhone)
    return buildString {
        appendLine("${shop.shopName} — ${shop.tagline}")
        appendLine(shop.city)
        appendLine()
        appendLine("Nos produits :")
        products.forEach { p ->
            appendLine("• ${p.name} : ${formatFcfa(p.priceFcfa)} (${p.stockStatus})")
        }
        appendLine()
        if (phoneDigits.isNotEmpty()) {
            append("Commander sur WhatsApp : https://wa.me/$phoneDigits")
        }
    }
}

fun openWhatsApp(context: Context, rawPhone: String, message: String) {
    val digits = sanitizeWhatsAppPhone(rawPhone)
    if (digits.length < 8) {
        Toast.makeText(
            context,
            "Configurez d'abord un numéro WhatsApp valide dans « Ma boutique ».",
            Toast.LENGTH_LONG
        ).show()
        return
    }
    val encoded = Uri.encode(message)
    val uri = Uri.parse("https://wa.me/$digits?text=$encoded")
    val intent = Intent(Intent.ACTION_VIEW, uri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    // Try opening WhatsApp directly if installed, then WhatsApp Business, then system browser
    val candidates = listOf("com.whatsapp", "com.whatsapp.w4b")
    for (pkg in candidates) {
        val targeted = Intent(intent).setPackage(pkg)
        if (targeted.resolveActivity(context.packageManager) != null) {
            runCatching {
                context.startActivity(targeted)
                return
            }
        }
    }

    val opened = runCatching {
        context.startActivity(intent)
    }.isSuccess

    if (!opened) {
        copyTextToClipboard(context, "Commande WhatsApp", message)
        Toast.makeText(
            context,
            "WhatsApp indisponible ici : message copié dans le presse-papiers.",
            Toast.LENGTH_LONG
        ).show()
    }
}

fun copyTextToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
}

fun shareCatalog(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    val chooser = Intent.createChooser(intent, "Partager le catalogue")
    chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(chooser) }
}
