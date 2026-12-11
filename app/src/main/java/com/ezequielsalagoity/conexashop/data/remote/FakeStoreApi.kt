package com.ezequielsalagoity.conexashop.data.remote

import com.ezequielsalagoity.conexashop.data.remote.dto.ProductDto
import retrofit2.http.GET

/** Endpoints de https://fakestoreapi.com que usa la app. */
interface FakeStoreApi {
    @GET("products")
    suspend fun getProducts(): List<ProductDto>
}
