package com.smk.amanjiwo_reservation

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.smk.amanjiwo_reservation.adapter.TransactionAdapter
import com.smk.amanjiwo_reservation.api.RetrofitClient
import com.smk.amanjiwo_reservation.model.ReservationResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class TransactionActivity : AppCompatActivity() {

    private lateinit var rvTransaction: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_transaction)

        rvTransaction = findViewById(R.id.rvTransaction)
        rvTransaction.layoutManager = LinearLayoutManager(this)

        val btnBack = findViewById<ImageButton>(R.id.btnBackTrans)
        btnBack.setOnClickListener { finish() }

        loadTransactions()
    }

    override fun onResume() {
        super.onResume()
        loadTransactions()
    }

    private fun loadTransactions() {
        // FIX: Ambil userId dari SharedPreferences, bukan hardcode 1
        val sharedPref = getSharedPreferences("USER_DATA", Context.MODE_PRIVATE)
        val userId = sharedPref.getInt("USER_ID", 0)

        if (userId == 0) {
            Toast.makeText(this, "Silakan login terlebih dahulu", Toast.LENGTH_SHORT).show()
            return
        }

        RetrofitClient.instance.getUserReservations(userId)
            .enqueue(object : Callback<ReservationResponse> {
                override fun onResponse(
                    call: Call<ReservationResponse>,
                    response: Response<ReservationResponse>
                ) {
                    if (response.isSuccessful) {
                        val body = response.body()
                        if (body != null && body.status == true) {
                            val transactions = body.data
                            if (!transactions.isNullOrEmpty()) {
                                rvTransaction.adapter = TransactionAdapter(transactions)
                            } else {
                                Toast.makeText(
                                    this@TransactionActivity,
                                    "Belum ada riwayat transaksi.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        } else {
                            Toast.makeText(
                                this@TransactionActivity,
                                "Gagal memuat data: ${body?.message}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    } else {
                        val errorMsg = "Error ${response.code()}: Server bermasalah"
                        Log.e("TRANSACTION_DEBUG", errorMsg)
                        Toast.makeText(
                            this@TransactionActivity,
                            errorMsg,
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                override fun onFailure(call: Call<ReservationResponse>, t: Throwable) {
                    Log.e("TRANSACTION_DEBUG", "Failure: ${t.message}")
                    Toast.makeText(
                        this@TransactionActivity,
                        "Koneksi Bermasalah: ${t.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            })
    }
}