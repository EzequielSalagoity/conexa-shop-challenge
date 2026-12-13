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
import com.ezequielsalagoity.conexashop.domain.model.DataError
import com.ezequielsalagoity.conexashop.domain.model.DataResult
import com.ezequielsalagoity.conexashop.domain.model.Product
import com.ezequielsalagoity.conexashop.domain.model.ProductSort
import com.ezequielsalagoity.conexashop.domain.usecase.AddToCartUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.DecreaseCartItemUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.FilterProductsUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.GetCategoriesUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.ObserveCartCountUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.ObserveCartUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.ObserveProductsUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.PriceConverter
import com.ezequielsalagoity.conexashop.domain.usecase.RefreshProductsUseCase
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
import kotlinx.coroutines.launch

/**
 * Catálogo offline-first: muestra lo guardado en Room y la API solo lo actualiza.
 * Sin datos guardados espera a la API y, si falla, muestra el error a pantalla completa;
 * con datos guardados los muestra siempre y avisa del error sin taparlos.
 * El primer refresh arranca cuando la UI se suscribe y un reintento cancela el que está en curso.
 * El texto del buscador es estado de Compose (no StateFlow) para que el TextField no pierda letras.
 * Búsqueda, categoría y orden se guardan en el SavedStateHandle y sobreviven a la muerte del proceso.
 */
@HiltViewModel
class CatalogViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    observeProducts: ObserveProductsUseCase,
    private val refreshProducts: RefreshProductsUseCase,
    private val getCategories: GetCategoriesUseCase,
    private val filterProducts: FilterProductsUseCase,
    private val convertPrice: PriceConverter,
    private val observeCart: ObserveCartUseCase,
    observeCartCount: ObserveCartCountUseCase,
    private val addToCart: AddToCartUseCase,
    private val decreaseCartItem: DecreaseCartItemUseCase
) : ViewModel() {

    @OptIn(SavedStateHandleSaveableApi::class)
    var query by savedStateHandle.saveable { mutableStateOf("") }
        private set

    private val selectedCategory = savedStateHandle.getStateFlow<String?>(KEY_CATEGORY, null)
    private val selectedSort = savedStateHandle.getStateFlow<String?>(KEY_SORT, null)

    private val refreshRequests = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val refreshStatus: Flow<RefreshStatus> = refreshRequests
        .onStart { emit(Unit) }
        .flatMapLatest {
            flow {
                emit(RefreshStatus.Loading)
                val status = when (val result = refreshProducts()) {
                    is DataResult.Success -> RefreshStatus.Done
                    is DataResult.Error -> RefreshStatus.Failed(result.error)
                }
                emit(status)
            }
        }

    private val products: StateFlow<List<Product>?> = observeProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    val uiState: StateFlow<CatalogUiState> = combine(
        combine(products, refreshStatus, ::Pair),
        snapshotFlow { query },
        selectedCategory,
        selectedSort,
        observeCart()
    ) { (cached, status), query, category, sort, cart ->
        when {
            cached == null -> CatalogUiState.Loading

            cached.isEmpty() && status is RefreshStatus.Loading -> CatalogUiState.Loading

            cached.isEmpty() && status is RefreshStatus.Failed -> CatalogUiState.Error(status.error)

            else -> buildSuccess(
                products = cached,
                query = query,
                category = category,
                sort = sort?.let(ProductSort::valueOf),
                quantities = cart.associate { it.productId to it.quantity },
                refreshError = (status as? RefreshStatus.Failed)?.error
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = CatalogUiState.Loading
    )

    val cartCount: StateFlow<Int> = observeCartCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), 0)

    fun onRetry() {
        refreshRequests.tryEmit(Unit)
    }

    fun onQueryChange(value: String) {
        query = value
    }

    fun onCategorySelect(category: String?) {
        savedStateHandle[KEY_CATEGORY] = category
    }

    fun onSortSelect(sort: ProductSort?) {
        savedStateHandle[KEY_SORT] = sort?.name
    }

    fun onAddToCart(productId: Int) {
        val product = products.value?.find { it.id == productId } ?: return
        viewModelScope.launch { addToCart(product) }
    }

    fun onDecreaseInCart(productId: Int) {
        viewModelScope.launch { decreaseCartItem(productId) }
    }

    private fun buildSuccess(
        products: List<Product>,
        query: String,
        category: String?,
        sort: ProductSort?,
        quantities: Map<Int, Int>,
        refreshError: DataError?
    ): CatalogUiState.Success = CatalogUiState.Success(
        products = filterProducts(products, category, query, sort).map { product ->
            ProductItemUi(
                id = product.id,
                title = product.title,
                imageUrl = product.imageUrl,
                priceArs = convertPrice(product.priceUsd),
                quantityInCart = quantities[product.id] ?: 0
            )
        },
        categories = getCategories(products),
        selectedCategory = category,
        sort = sort,
        hasActiveFilters = category != null || query.isNotBlank(),
        refreshError = refreshError
    )

    private sealed interface RefreshStatus {
        data object Loading : RefreshStatus

        data object Done : RefreshStatus

        data class Failed(val error: DataError) : RefreshStatus
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val KEY_CATEGORY = "category"
        const val KEY_SORT = "sort"
    }
}
