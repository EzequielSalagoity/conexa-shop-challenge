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

    // Cada valor dispara un refresh. Buffer de 1 para que tryEmit no se pierda si no hay uno en curso.
    private val refreshRequests = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    /**
     * Estado del último pedido a la API. El primero arranca cuando la UI se suscribe (onStart), no en un init;
     * flatMapLatest cancela uno en curso si llega un reintento.
     */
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

    /**
     * Catálogo guardado en Room (la fuente de verdad); null hasta la primera lectura.
     * Es un StateFlow para poder leer el producto al agregarlo al carrito.
     */
    private val products: StateFlow<List<Product>?> = observeProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    /** WhileSubscribed(5s) mantiene el estado durante una rotación sin volver a pedir la API. */
    val uiState: StateFlow<CatalogUiState> = combine(
        combine(products, refreshStatus, ::Pair),
        snapshotFlow { query },
        selectedCategory,
        selectedSort,
        observeCart()
    ) { (cached, status), query, category, sort, cart ->
        when {
            // Sin datos guardados: se espera a la API, y si falla se muestra el error a pantalla completa.
            cached == null -> CatalogUiState.Loading

            cached.isEmpty() && status is RefreshStatus.Loading -> CatalogUiState.Loading

            cached.isEmpty() && status is RefreshStatus.Failed -> CatalogUiState.Error(status.error)

            // Con datos guardados se muestran siempre; si el refresh falló, la UI avisa sin taparlos.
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

    /** Cantidad total de unidades en el carrito, para el badge de la barra superior. */
    val cartCount: StateFlow<Int> = observeCartCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), 0)

    fun onRetry() {
        refreshRequests.tryEmit(Unit)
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

    fun onAddToCart(productId: Int) {
        // El carrito guarda una copia del producto: se toma del catálogo ya cargado.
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
