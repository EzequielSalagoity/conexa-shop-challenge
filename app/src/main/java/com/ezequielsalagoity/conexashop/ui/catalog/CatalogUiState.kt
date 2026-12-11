package com.ezequielsalagoity.conexashop.ui.catalog

import com.ezequielsalagoity.conexashop.domain.model.DataError
import com.ezequielsalagoity.conexashop.domain.model.ProductSort
import java.math.BigDecimal

/**
 * Estado inmutable de la pantalla de catálogo.
 * El texto del buscador no está acá: vive como estado de Compose en el ViewModel para que el TextField
 * se actualice de forma sincrónica (ver CatalogViewModel.query).
 */
sealed interface CatalogUiState {
    data object Loading : CatalogUiState

    /**
     * [products] ya viene filtrado y ordenado. [hasActiveFilters] distingue "no hay resultados para tu búsqueda"
     * de "el catálogo está vacío". [sort] null es el orden de la API (Destacados).
     * [refreshError] no es null cuando no se pudo actualizar desde la API y se muestra el catálogo guardado.
     */
    data class Success(
        val products: List<ProductItemUi>,
        val categories: List<String>,
        val selectedCategory: String?,
        val sort: ProductSort?,
        val hasActiveFilters: Boolean,
        val refreshError: DataError? = null
    ) : CatalogUiState

    data class Error(val error: DataError) : CatalogUiState
}

/**
 * Producto listo para mostrar: el precio ya está convertido a ARS; la UI solo lo formatea.
 * [quantityInCart] en 0 significa que no está en el carrito.
 */
data class ProductItemUi(
    val id: Int,
    val title: String,
    val imageUrl: String,
    val priceArs: BigDecimal,
    val quantityInCart: Int = 0
)
