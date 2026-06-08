package com.smk.amanjiwo_reservation.model

// ==========================================
// 1. AUTH & GENERAL
// ==========================================
data class BaseResponse(
    val status: Boolean,
    val message: String? = null
)

data class RegisterResponse(
    val status: Boolean,
    val message: String? = null
)

data class LoginResponse(
    val status: Boolean,
    val message: String? = null,
    val data: UserData? = null
)

data class UserData(
    val id: Int,
    val name: String,
    val email: String
)

// ==========================================
// 2. ROOM
// ==========================================
data class RoomType(
    val id: Int,
    val name: String,
    val category: String,
    val price_per_night: Int,
    val description: String,
    val image: String? = null,
    val imageLocal: Int = 0
) {
    fun getPrice(): Int = price_per_night
}

data class RoomResponse(
    val status: Boolean,
    val data: List<RoomType>? = null
)

// ==========================================
// 3. RESERVATION
// ==========================================
data class ReservationRequest(
    val user_id: Int,
    val room_type_id: Int,
    val customer_name: String,
    val customer_email: String,
    val check_in: String,
    val check_out: String
)

data class ReservationData(
    val id: Int,
    val user_id: Int,
    val room_type_id: Int,
    val customer_name: String,
    val customer_email: String,
    val check_in: String,
    val check_out: String,
    val total_price: Int,
    val room_type: RoomType? = null,
    val transaction_status: String? = null,
    val transaction_id: Int? = null
)

data class ReservationSingleResponse(
    val status: Boolean,
    val message: String? = null,
    val data: ReservationData? = null
)

data class ReservationResponse(
    val status: Boolean,
    val message: String? = null,
    val data: List<ReservationData>? = null
)

// ==========================================
// 4. TRANSACTION
// ==========================================
data class TransactionRequest(
    val reservation_id: Int,
    val payment_method: String
)

data class TransactionData(
    val id: Int,
    val reservation_id: Int,
    val invoice_number: String? = null,
    val amount: Int,
    val status: String,
    val reservation: ReservationData? = null
)

data class TransactionResponse(
    val success: Boolean = false,
    val status: Boolean = false,
    val message: String? = null,
    val data: TransactionData? = null,
    val errors: Map<String, List<String>>? = null
)

data class TransactionListResponse(
    val success: Boolean = false,
    val data: List<TransactionData>? = null
)

// ==========================================
// 5. AVAILABILITY
// ==========================================
data class AvailabilityRequest(
    val room_type_id: Int,
    val check_in: String,
    val check_out: String
)

data class AvailabilityResponse(
    val status: Boolean,
    val available: Boolean,
    val message: String,
    val room: RoomType? = null,
    val check_in: String? = null,
    val check_out: String? = null,
    val nights: Int = 0,
    val total_price: Long = 0L
)