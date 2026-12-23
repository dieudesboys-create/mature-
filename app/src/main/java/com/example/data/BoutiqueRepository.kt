package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

class BoutiqueRepository(
    private val productDao: ProductDao,
    private val shopProfileDao: ShopProfileDao
) {
    val products: Flow<List<ProductEntity>> = productDao.observeAllProducts()

    val shopProfile: Flow<ShopProfileEntity> = shopProfileDao.observeShopProfile()
        .map { it ?: DefaultCatalog.seedShopProfile() }

    suspend fun ensureSeeded() {
        val currentProfile = shopProfileDao.observeShopProfile().firstOrNull()
        if (currentProfile == null) {
            shopProfileDao.saveShopProfile(DefaultCatalog.seedShopProfile())
        }
        if (productDao.getProductCount() == 0) {
            productDao.insertProducts(DefaultCatalog.seedProducts())
        }
    }

    suspend fun addProduct(product: ProductEntity): Long = productDao.insertProduct(product)

    suspend fun updateProduct(product: ProductEntity) = productDao.updateProduct(product)

    suspend fun deleteProduct(productId: Long) = productDao.deleteProductById(productId)

    suspend fun saveShopProfile(profile: ShopProfileEntity) =
        shopProfileDao.saveShopProfile(profile.copy(id = 1))
}
