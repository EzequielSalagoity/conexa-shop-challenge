package com.ezequielsalagoity.conexashop.domain.usecase

import com.ezequielsalagoity.conexashop.domain.model.ProductSort
import com.ezequielsalagoity.conexashop.testutil.product
import org.junit.Assert.assertEquals
import org.junit.Test

class FilterProductsUseCaseTest {

    private val filterProducts = FilterProductsUseCase()

    private val backpack = product(id = 1, title = "Backpack", price = "109.95", category = "men's clothing")
    private val ring = product(id = 2, title = "silver ring", price = "9.99", category = "jewelery")
    private val monitor = product(id = 3, title = "Monitor", price = "599.00", category = "electronics")
    private val products = listOf(backpack, ring, monitor)

    @Test
    fun `sin filtros devuelve la lista en el orden original`() {
        assertEquals(products, filterProducts(products))
    }

    @Test
    fun `filtra por categoría`() {
        assertEquals(listOf(ring), filterProducts(products, category = "jewelery"))
    }

    @Test
    fun `busca por título sin distinguir mayúsculas e ignora espacios`() {
        assertEquals(listOf(ring), filterProducts(products, query = "  RING "))
    }

    @Test
    fun `combina categoría y búsqueda`() {
        assertEquals(emptyList<Any>(), filterProducts(products, category = "electronics", query = "ring"))
    }

    @Test
    fun `ordena por nombre A-Z y Z-A sin distinguir mayúsculas`() {
        assertEquals(listOf(backpack, monitor, ring), filterProducts(products, sort = ProductSort.NAME_ASC))
        assertEquals(listOf(ring, monitor, backpack), filterProducts(products, sort = ProductSort.NAME_DESC))
    }

    @Test
    fun `ordena por precio ascendente y descendente`() {
        assertEquals(listOf(ring, backpack, monitor), filterProducts(products, sort = ProductSort.PRICE_ASC))
        assertEquals(listOf(monitor, backpack, ring), filterProducts(products, sort = ProductSort.PRICE_DESC))
    }
}
