package com.ezequielsalagoity.conexashop.ui.catalog

import com.ezequielsalagoity.conexashop.domain.model.DataError
import java.math.BigDecimal

/** Estado inmutable de la pantalla de catálogo. */
sealed interface CatalogUiState {
    data object Loading : CatalogUiState

    /** Una lista vacía se muestra como estado vacío. */
    data class Success(val products: List<ProductItemUi>) : CatalogUiState

    data class Error(val error: DataError) : CatalogUiState
}

/** Producto listo para mostrar: el precio ya está convertido a ARS; la UI solo lo formatea. */
data class ProductItemUi(val id: Int, val title: String, val imageUrl: String, val priceArs: BigDecimal)
