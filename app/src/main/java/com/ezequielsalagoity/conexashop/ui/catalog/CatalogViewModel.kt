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
import com.ezequielsalagoity.conexashop.domain.usecase.AddToCartUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.DecreaseCartItemUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.FilterProductsUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.GetCategoriesUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.GetProductsUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.ObserveCartCountUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.ObserveCartUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.PriceConverter
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
    private val getProducts: GetProductsUseCase,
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

    // Cada valor dispara una carga. Buffer de 1 para que tryEmit no se pierda si no hay carga en curso.
    private val loadRequests = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    /**
     * null mientras carga; si no, el resultado de la API.
     * Es un StateFlow para poder leer el último catálogo al agregar un producto al carrito.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    private val catalog: StateFlow<DataResult<List<Product>>?> = loadRequests
        .onStart { emit(Unit) }
        .flatMapLatest {
            flow {
                emit(null)
                emit(getProducts())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    /**
     * La primera carga arranca cuando la UI se suscribe (onStart), no en un init.
     * flatMapLatest cancela una carga en curso si llega un reintento.
     * WhileSubscribed(5s) mantiene el estado durante una rotación sin volver a cargar.
     */
    val uiState: StateFlow<CatalogUiState> = combine(
        catalog,
        snapshotFlow { query },
        selectedCategory,
        selectedSort,
        observeCart()
    ) { result, query, category, sort, cart ->
        when (result) {
            null -> CatalogUiState.Loading

            is DataResult.Error -> CatalogUiState.Error(result.error)

            is DataResult.Success -> buildSuccess(
                products = result.data,
                query = query,
                category = category,
                sort = sort?.let(ProductSort::valueOf),
                quantities = cart.associate { it.productId to it.quantity }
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

    fun onAddToCart(productId: Int) {
        // El carrito guarda una copia del producto: se toma del catálogo ya cargado.
        val product = (catalog.value as? DataResult.Success)?.data?.find { it.id == productId } ?: return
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
        quantities: Map<Int, Int>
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
        hasActiveFilters = category != null || query.isNotBlank()
    )

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val KEY_CATEGORY = "category"
        const val KEY_SORT = "sort"
    }
}
