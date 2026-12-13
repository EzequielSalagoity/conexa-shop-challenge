package com.ezequielsalagoity.conexashop.ui.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ezequielsalagoity.conexashop.domain.usecase.ClearCartUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.DecreaseCartItemUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.GetCartSummaryUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.IncreaseCartItemUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.ObserveCartUseCase
import com.ezequielsalagoity.conexashop.domain.usecase.RemoveFromCartUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * El estado sale de observar el carrito: Room emite cada cambio y los totales se recalculan solos.
 * La confirmación de vaciar el carrito vive en la UI; onClearCart se llama ya confirmado.
 */
@HiltViewModel
class CartViewModel @Inject constructor(
    observeCart: ObserveCartUseCase,
    private val getCartSummary: GetCartSummaryUseCase,
    private val increaseCartItem: IncreaseCartItemUseCase,
    private val decreaseCartItem: DecreaseCartItemUseCase,
    private val removeFromCart: RemoveFromCartUseCase,
    private val clearCart: ClearCartUseCase
) : ViewModel() {

    val uiState: StateFlow<CartUiState> = observeCart()
        .map { items ->
            val summary = getCartSummary(items)
            CartUiState.Content(
                items = summary.lines.map { line ->
                    CartItemUi(
                        productId = line.item.productId,
                        title = line.item.title,
                        imageUrl = line.item.imageUrl,
                        quantity = line.item.quantity,
                        unitPriceArs = line.unitPriceArs,
                        subtotalArs = line.subtotalArs
                    )
                },
                totalUnits = summary.totalUnits,
                totalArs = summary.totalArs
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = CartUiState.Loading
        )

    fun onIncrease(productId: Int) {
        viewModelScope.launch { increaseCartItem(productId) }
    }

    fun onDecrease(productId: Int) {
        viewModelScope.launch { decreaseCartItem(productId) }
    }

    fun onRemove(productId: Int) {
        viewModelScope.launch { removeFromCart(productId) }
    }

    fun onClearCart() {
        viewModelScope.launch { clearCart() }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
