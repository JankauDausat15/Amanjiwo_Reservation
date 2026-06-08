package com.smk.amanjiwo_reservation

import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.ImageView
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import com.smk.amanjiwo_reservation.api.RetrofitClient
import com.smk.amanjiwo_reservation.model.ReservationRequest
import com.smk.amanjiwo_reservation.model.ReservationSingleResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Calendar

class Detail_room : AppCompatActivity() {

    private var selectedDate: String = ""
    private var roomId: Int = 0
    private var roomPriceRaw: Int = 0  //

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detail_room)

        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val btnFavorite = findViewById<ImageButton>(R.id.btnDetailFavorite)
        val btnSelectDate = findViewById<ImageButton>(R.id.btnSelectDate)
        val btnBook = findViewById<AppCompatButton>(R.id.btnConfirmBooking)

        val tvName = findViewById<TextView>(R.id.tvName)
        val tvPrice = findViewById<TextView>(R.id.tvPrice)
        val tvRules = findViewById<TextView>(R.id.tvRules)
        val ivDetailRoom = findViewById<ImageView>(R.id.ivDetailRoom)

        roomId = intent.getIntExtra("ROOM_ID", 0)
        // FIX: Ambil harga integer langsung dari intent
        roomPriceRaw = intent.getIntExtra("ROOM_PRICE_RAW", 0)

        val intentName = intent.getStringExtra("ROOM_NAME")
        val intentPrice = intent.getStringExtra("ROOM_PRICE")
        val intentRules = intent.getStringExtra("ROOM_RULES")
        val intentImage = intent.getIntExtra("ROOM_IMAGE", 0)

        tvName.text = intentName ?: "Amanjiwo Room"
        tvPrice.text = intentPrice ?: "Rp 0"
        tvRules.text = intentRules ?: "Standard hotel policy applies."

        if (intentImage != 0) {
            ivDetailRoom.setImageResource(intentImage)
        }

        btnBack.setOnClickListener { finish() }

        var isFav = false
        btnFavorite.setOnClickListener {
            isFav = !isFav
            btnFavorite.setColorFilter(if (isFav) Color.RED else Color.WHITE)
            if (isFav) {
                Toast.makeText(this, "❤️ Saved to favorites!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Removed from favorites", Toast.LENGTH_SHORT).show()
            }
        }

        btnSelectDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            val datePicker = DatePickerDialog(this, { _, year, month, day ->
                selectedDate = String.format("%d-%02d-%02d", year, month + 1, day)
                Toast.makeText(this, "Check-in: $selectedDate", Toast.LENGTH_SHORT).show()
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH))
            datePicker.datePicker.minDate = System.currentTimeMillis()
            datePicker.show()
        }

        btnBook.setOnClickListener {
            if (selectedDate.isEmpty()) {
                Toast.makeText(this, "Please select a check-in date first!", Toast.LENGTH_SHORT).show()
            } else {
                showConfirmDialog(tvName.text.toString())
            }
        }
    }

    private fun showConfirmDialog(roomName: String) {
        AlertDialog.Builder(this)
            .setTitle("Confirm Reservation")
            .setMessage("Book $roomName for $selectedDate?")
            .setPositiveButton("Yes, Book Now") { _, _ -> kirimDataKeLaravel() }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun kirimDataKeLaravel() {
        val sharedPref = getSharedPreferences("USER_DATA", Context.MODE_PRIVATE)
        val userId = sharedPref.getInt("USER_ID", 1)
        val userName = sharedPref.getString("NAME", "Guest") ?: "Guest"
        val userEmail = sharedPref.getString("EMAIL", "guest@example.com") ?: "guest@example.com"

        val request = ReservationRequest(
            user_id = userId,
            room_type_id = roomId,
            customer_name = userName,
            customer_email = userEmail,
            check_in = selectedDate,
            check_out = selectedDate
        )

        RetrofitClient.instance.storeReservation(request)
            .enqueue(object : Callback<ReservationSingleResponse> {
                override fun onResponse(
                    call: Call<ReservationSingleResponse>,
                    response: Response<ReservationSingleResponse>
                ) {
                    if (response.isSuccessful && response.body() != null) {
                        val res = response.body()!!
                        if (res.status) {
                            val reservationId = res.data?.id
                            // FIX: Ambil total_price dari response Laravel
                            // karena Laravel yang hitung (bisa beda kalau multi malam)
                            val totalPrice = res.data?.total_price ?: roomPriceRaw

                            if (reservationId != null) {
                                Toast.makeText(
                                    this@Detail_room,
                                    "Reservation Saved!",
                                    Toast.LENGTH_SHORT
                                ).show()

                                val intent = Intent(
                                    this@Detail_room,
                                    TransactionPaymentActivity::class.java
                                )
                                intent.putExtra("RESERVATION_ID", reservationId)
                                intent.putExtra("ROOM_NAME", findViewById<TextView>(R.id.tvName).text.toString())
                                // FIX: Kirim total_price dari response Laravel
                                intent.putExtra("TOTAL_PRICE", totalPrice)
                                intent.putExtra("CHECK_IN", selectedDate)
                                intent.putExtra("CHECK_OUT", selectedDate)
                                startActivity(intent)
                                finish()
                            }
                        } else {
                            Toast.makeText(
                                this@Detail_room,
                                "Failed: ${res.message}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    } else {
                        val errorBody = response.errorBody()?.string()
                        Toast.makeText(
                            this@Detail_room,
                            "Error ${response.code()}: $errorBody",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                override fun onFailure(call: Call<ReservationSingleResponse>, t: Throwable) {
                    Toast.makeText(
                        this@Detail_room,
                        "Network Error: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }
}