package com.ezequielsalagoity.conexashop.ui.catalog

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.SavedStateHandleSaveableApi
import androidx.lifecycle.viewmodel.compose.saveable
import com.ezequielsalagoity.conexashop.domain.model.DataResult
import com.ezequielsalagoity.conexashop.domain.model.Product
import com.ezequielsalagoity.conexashop.domain.model.ProductSort
import com.ezequielsalagoity.conexashop.domain.usecase.FilterProductsUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.GetCategoriesUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.GetProductsUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.PriceConverter
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class CatalogViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val getProducts: GetProductsUseCase,
    private val getCategories: GetCategoriesUseCase,
    private val filterProducts: FilterProductsUseCase,
    private val convertPrice: PriceConverter
) : ViewModel() {

    /**
     * Texto del buscador como estado de Compose (y no un StateFlow): el TextField lo lee y lo escribe de forma
     * sincrónica, así no se pierden letras ni salta el cursor. saveable lo guarda en el SavedStateHandle.
     */
    @OptIn(SavedStateHandleSaveableApi::class)
    var query by savedStateHandle.saveable { mutableStateOf("") }
        private set

    // Categoría y orden sobreviven a la rotación y a que Android mate el proceso.
    private val selectedCategory = savedStateHandle.getStateFlow<String?>(KEY_CATEGORY, null)
    private val selectedSort = savedStateHandle.getStateFlow<String?>(KEY_SORT, null)

    // Cada valor dispara una carga. Buffer de 1 para que tryEmit no se pierda si no hay carga en curso.
    private val loadRequests = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    /** null mientras carga; si no, el resultado de la API. */
    @OptIn(ExperimentalCoroutinesApi::class)
    private val catalog: Flow<DataResult<List<Product>>?> = loadRequests
        .onStart { emit(Unit) }
        .flatMapLatest {
            flow {
                emit(null)
                emit(getProducts())
            }
        }

    /**
     * La primera carga arranca cuando la UI se suscribe (onStart), no en un init.
     * flatMapLatest cancela una carga en curso si llega un reintento.
     * WhileSubscribed(5s) mantiene el estado durante una rotación sin volver a cargar.
     */
    val uiState: StateFlow<CatalogUiState> = combine(
        catalog,
        snapshotFlow { query },
        selectedCategory,
        selectedSort
    ) { result, query, category, sort ->
        when (result) {
            null -> CatalogUiState.Loading
            is DataResult.Error -> CatalogUiState.Error(result.error)
            is DataResult.Success -> buildSuccess(result.data, query, category, sort?.let(ProductSort::valueOf))
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = CatalogUiState.Loading
    )

    fun onRetry() {
        loadRequests.tryEmit(Unit)
    }

    fun onQueryChange(value: String) {
        query = value
    }

    /** null vuelve a "Todas". */
    fun onCategorySelect(category: String?) {
        savedStateHandle[KEY_CATEGORY] = category
    }

    /** null vuelve al orden de la API (Destacados). */
    fun onSortSelect(sort: ProductSort?) {
        savedStateHandle[KEY_SORT] = sort?.name
    }

    private fun buildSuccess(
        products: List<Product>,
        query: String,
        category: String?,
        sort: ProductSort?
    ): CatalogUiState.Success = CatalogUiState.Success(
        products = filterProducts(products, category, query, sort).map { product ->
            ProductItemUi(
                id = product.id,
                title = product.title,
                imageUrl = product.imageUrl,
                priceArs = convertPrice(product.priceUsd)
            )
        },
        categories = getCategories(products),
        selectedCategory = category,
        sort = sort,
        hasActiveFilters = category != null || query.isNotBlank()
    )

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val KEY_CATEGORY = "category"
        const val KEY_SORT = "sort"
    }
}
