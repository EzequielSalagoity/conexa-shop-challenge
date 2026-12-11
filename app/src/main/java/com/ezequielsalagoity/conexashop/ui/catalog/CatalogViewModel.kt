package com.ezequielsalagoity.conexashop.ui.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ezequielsalagoity.conexashop.domain.model.DataResult
import com.ezequielsalagoity.conexashop.domain.usecase.GetProductsUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.PriceConverter
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class CatalogViewModel @Inject constructor(
    private val getProducts: GetProductsUseCase,
    private val convertPrice: PriceConverter
) : ViewModel() {

    // Cada valor dispara una carga. Buffer de 1 para que tryEmit no se pierda si no hay carga en curso.
    private val loadRequests = MutableSharedFlow<Unit>(extraBufferCapacity = 1)

    /**
     * La primera carga arranca cuando la UI se suscribe (onStart), no en un init.
     * flatMapLatest cancela una carga en curso si llega un reintento.
     * WhileSubscribed(5s) mantiene el estado durante una rotación sin volver a cargar.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<CatalogUiState> = loadRequests
        .onStart { emit(Unit) }
        .flatMapLatest {
            flow {
                emit(CatalogUiState.Loading)
                emit(loadCatalog())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = CatalogUiState.Loading
        )

    fun onRetry() {
        loadRequests.tryEmit(Unit)
    }

    private suspend fun loadCatalog(): CatalogUiState = when (val result = getProducts()) {
        is DataResult.Success -> CatalogUiState.Success(
            result.data.map { product ->
                ProductItemUi(
                    id = product.id,
                    title = product.title,
                    imageUrl = product.imageUrl,
                    priceArs = convertPrice(product.priceUsd)
                )
            }
        )

        is DataResult.Error -> CatalogUiState.Error(result.error)
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
