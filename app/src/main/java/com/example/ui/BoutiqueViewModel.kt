package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BoutiqueRepository
import com.example.data.CartItem
import com.example.data.DefaultCatalog
import com.example.data.PaymentMethod
import com.example.data.ProductEntity
import com.example.data.ShopProfileEntity
import com.example.data.StockStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab {
    SHOP,
    CART,
    MANAGE
}

data class CheckoutDraft(
    val customerName: String = "",
    val deliveryZone: String = "",
    val paymentMethod: PaymentMethod = PaymentMethod.CASH_ON_DELIVERY,
    val note: String = ""
)

data class BoutiqueUiState(
    val isLoading: Boolean = true,
    val activeTab: AppTab = AppTab.SHOP,
    val shopProfile: ShopProfileEntity = DefaultCatalog.seedShopProfile(),
    val allProducts: List<ProductEntity> = emptyList(),
    val selectedCategory: String = "Tout",
    val searchQuery: String = "",
    val cartQuantities: Map<Long, Int> = emptyMap(),
    val checkoutDraft: CheckoutDraft = CheckoutDraft(),
    val selectedProduct: ProductEntity? = null,
    val snackbarMessage: String? = null
) {
    val filteredProducts: List<ProductEntity>
        get() = allProducts.filter { product ->
            val matchesCategory = selectedCategory == "Tout" ||
                product.category.equals(selectedCategory, ignoreCase = true)
            val query = searchQuery.trim()
            val matchesQuery = query.isEmpty() ||
                product.name.contains(query, ignoreCase = true) ||
                product.description.contains(query, ignoreCase = true) ||
                product.category.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }

    val cartItems: List<CartItem>
        get() = cartQuantities.mapNotNull { (productId, qty) ->
            if (qty <= 0) return@mapNotNull null
            val product = allProducts.firstOrNull { it.id == productId } ?: return@mapNotNull null
            CartItem(product = product, quantity = qty)
        }

    val totalCartCount: Int
        get() = cartItems.sumOf { it.quantity }

    val cartSubtotalFcfa: Long
        get() = cartItems.sumOf { it.lineTotalFcfa }

    val deliveryFeeFcfa: Long
        get() = when {
            cartItems.isEmpty() -> 0L
            shopProfile.freeDeliveryFromFcfa > 0 &&
                cartSubtotalFcfa >= shopProfile.freeDeliveryFromFcfa -> 0L
            else -> shopProfile.deliveryFeeFcfa
        }

    val grandTotalFcfa: Long
        get() = cartSubtotalFcfa + deliveryFeeFcfa
}

private data class LocalControlsState(
    val activeTab: AppTab = AppTab.SHOP,
    val selectedCategory: String = "Tout",
    val searchQuery: String = "",
    val cartQuantities: Map<Long, Int> = emptyMap(),
    val checkoutDraft: CheckoutDraft = CheckoutDraft(),
    val selectedProductId: Long? = null,
    val snackbarMessage: String? = null
)

class BoutiqueViewModel(
    private val repository: BoutiqueRepository
) : ViewModel() {

    private val localState = MutableStateFlow(LocalControlsState())
    private val seeded = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            seeded.value = true
        }
    }

    val uiState: StateFlow<BoutiqueUiState> = combine(
        repository.shopProfile,
        repository.products,
        localState,
        seeded
    ) { profile, products, local, isSeeded ->
        // Remove stale cart entries if a product was deleted
        val validIds = products.map { it.id }.toSet()
        val cleanedCart = local.cartQuantities.filterKeys { it in validIds }
        BoutiqueUiState(
            isLoading = !isSeeded && products.isEmpty(),
            activeTab = local.activeTab,
            shopProfile = profile,
            allProducts = products,
            selectedCategory = local.selectedCategory,
            searchQuery = local.searchQuery,
            cartQuantities = cleanedCart,
            checkoutDraft = local.checkoutDraft,
            selectedProduct = local.selectedProductId?.let { id ->
                products.firstOrNull { it.id == id }
            },
            snackbarMessage = local.snackbarMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BoutiqueUiState()
    )

    fun selectTab(tab: AppTab) {
        localState.update { it.copy(activeTab = tab) }
    }

    fun selectCategory(category: String) {
        localState.update { it.copy(selectedCategory = category) }
    }

    fun updateSearchQuery(query: String) {
        localState.update { it.copy(searchQuery = query) }
    }

    fun openProductDetail(product: ProductEntity) {
        localState.update { it.copy(selectedProductId = product.id) }
    }

    fun dismissProductDetail() {
        localState.update { it.copy(selectedProductId = null) }
    }

    fun addToCart(product: ProductEntity, quantityToAdd: Int = 1) {
        if (product.stockStatus == StockStatus.OUT_OF_STOCK.label) {
            showMessage("« ${product.name} » est actuellement épuisé.")
            return
        }
        localState.update { state ->
            val current = state.cartQuantities[product.id] ?: 0
            val updated = state.cartQuantities.toMutableMap().apply {
                put(product.id, (current + quantityToAdd).coerceAtMost(99))
            }
            state.copy(
                cartQuantities = updated,
                snackbarMessage = if (quantityToAdd > 1) {
                    "$quantityToAdd × ${product.name} ajoutés au panier"
                } else {
                    "« ${product.name} » ajouté au panier"
                }
            )
        }
    }

    fun updateCartQuantity(productId: Long, newQuantity: Int) {
        localState.update { state ->
            val updated = state.cartQuantities.toMutableMap()
            if (newQuantity <= 0) {
                updated.remove(productId)
            } else {
                updated[productId] = newQuantity.coerceAtMost(99)
            }
            state.copy(cartQuantities = updated)
        }
    }

    fun removeFromCart(productId: Long) {
        localState.update { state ->
            val updated = state.cartQuantities.toMutableMap().apply { remove(productId) }
            state.copy(cartQuantities = updated)
        }
    }

    fun clearCart() {
        localState.update { it.copy(cartQuantities = emptyMap(), snackbarMessage = "Panier vidé") }
    }

    fun updateCheckoutDraft(transform: (CheckoutDraft) -> CheckoutDraft) {
        localState.update { it.copy(checkoutDraft = transform(it.checkoutDraft)) }
    }

    fun saveProduct(product: ProductEntity, isNew: Boolean) {
        viewModelScope.launch {
            if (isNew) {
                repository.addProduct(product)
                showMessage("Produit « ${product.name} » ajouté")
            } else {
                repository.updateProduct(product)
                showMessage("Produit mis à jour")
            }
        }
    }

    fun deleteProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.deleteProduct(product.id)
            showMessage("« ${product.name} » supprimé")
        }
    }

    fun toggleStockStatus(product: ProductEntity) {
        val nextStatus = when (StockStatus.fromLabel(product.stockStatus)) {
            StockStatus.IN_STOCK -> StockStatus.LOW_STOCK
            StockStatus.LOW_STOCK -> StockStatus.PRE_ORDER
            StockStatus.PRE_ORDER -> StockStatus.OUT_OF_STOCK
            StockStatus.OUT_OF_STOCK -> StockStatus.IN_STOCK
        }
        viewModelScope.launch {
            repository.updateProduct(product.copy(stockStatus = nextStatus.label))
            showMessage("Statut : ${nextStatus.label}")
        }
    }

    fun saveShopProfile(profile: ShopProfileEntity) {
        viewModelScope.launch {
            repository.saveShopProfile(profile)
            showMessage("Informations de la boutique enregistrées")
        }
    }

    fun showMessage(message: String) {
        localState.update { it.copy(snackbarMessage = message) }
    }

    fun consumeSnackbar() {
        localState.update { it.copy(snackbarMessage = null) }
    }

    class Factory(private val repository: BoutiqueRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BoutiqueViewModel(repository) as T
        }
    }
}
