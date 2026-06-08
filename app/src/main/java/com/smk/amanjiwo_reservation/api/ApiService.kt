package com.smk.amanjiwo_reservation.api

import com.smk.amanjiwo_reservation.model.*
import retrofit2.Call
import retrofit2.http.*

interface ApiService {

    @FormUrlEncoded
    @POST("signup")
    fun registerUser(
        @Field("name") name: String,
        @Field("email") email: String,
        @Field("password") pass: String,
        @Field("password_confirmation") passConfirm: String
    ): Call<RegisterResponse>

    @FormUrlEncoded
    @POST("auth/login")
    fun login(
        @Field("email") email: String,
        @Field("password") pass: String
    ): Call<LoginResponse>

    @GET("type-room")
    fun getRoomTypes(
        @Query("category") category: String? = null,
        @Query("search") search: String? = null,
        @Query("min_price") minPrice: Int? = null,
        @Query("max_price") maxPrice: Int? = null
    ): Call<RoomResponse>

    @POST("reservations")
    fun storeReservation(
        @Body request: ReservationRequest
    ): Call<ReservationSingleResponse>

    @GET("users/{user_id}/reservations")
    fun getUserReservations(
        @Path("user_id") userId: Int
    ): Call<ReservationResponse>

    @POST("transactions")
    fun storeTransaction(
        @Body body: TransactionRequest
    ): Call<TransactionResponse>

    // ✅ Endpoint cek ketersediaan kamar
    @POST("check-availability")
    fun Avaibility(
        @Body body: AvailabilityRequest
    ): Call<AvailabilityResponse>
}