package com.ezequielsalagoity.conexashop.domain.usecase

import com.ezequielsalagoity.conexashop.testutil.product
import org.junit.Assert.assertEquals
import org.junit.Test

class GetCategoriesUseCaseTest {

    private val getCategories = GetCategoriesUseCase()

    @Test
    fun `devuelve categorías sin repetir y ordenadas`() {
        val products = listOf(
            product(id = 1, category = "jewelery"),
            product(id = 2, category = "electronics"),
            product(id = 3, category = "jewelery")
        )

        assertEquals(listOf("electronics", "jewelery"), getCategories(products))
    }

    @Test
    fun `sin productos no hay categorías`() {
        assertEquals(emptyList<String>(), getCategories(emptyList()))
    }
}
