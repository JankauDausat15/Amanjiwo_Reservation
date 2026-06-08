package com.smk.amanjiwo_reservation

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.cardview.widget.CardView
import com.smk.amanjiwo_reservation.api.RetrofitClient
import com.smk.amanjiwo_reservation.model.TransactionRequest
import com.smk.amanjiwo_reservation.model.TransactionResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.NumberFormat
import java.util.Locale

class TransactionPaymentActivity : AppCompatActivity() {

    private var reservationId: Int = 0
    private var selectedPaymentMethod: String = "transfer_bank"
    private var selectedBank: String = "BNI"

    private lateinit var progressBar: ProgressBar
    private lateinit var btnPay: AppCompatButton
    private lateinit var tabTransfer: TextView
    private lateinit var tabCard: TextView
    private lateinit var layoutTransfer: LinearLayout
    private lateinit var layoutCard: LinearLayout
    private lateinit var cardBNI: CardView
    private lateinit var cardBCA: CardView
    private lateinit var cardMandiri: CardView
    private lateinit var cardVisa: CardView
    private lateinit var cardMaster: CardView
    private lateinit var ivBNICheck: ImageView
    private lateinit var ivBCACheck: ImageView
    private lateinit var ivMandiriCheck: ImageView
    private lateinit var ivVisaCheck: ImageView
    private lateinit var ivMasterCheck: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_transaction_payment)

        reservationId = intent.getIntExtra("RESERVATION_ID", 0)
        val roomName = intent.getStringExtra("ROOM_NAME") ?: "Room"
        val totalPrice = intent.getIntExtra("TOTAL_PRICE", 0)
        val checkIn = intent.getStringExtra("CHECK_IN") ?: "-"
        val checkOut = intent.getStringExtra("CHECK_OUT") ?: "-"

        progressBar = findViewById(R.id.progressBar)
        btnPay = findViewById(R.id.btnPayNow)
        tabTransfer = findViewById(R.id.tabTransfer)
        tabCard = findViewById(R.id.tabCard)
        layoutTransfer = findViewById(R.id.layoutTransfer)
        layoutCard = findViewById(R.id.layoutCard)
        cardBNI = findViewById(R.id.cardBNI)
        cardBCA = findViewById(R.id.cardBCA)
        cardMandiri = findViewById(R.id.cardMandiri)
        cardVisa = findViewById(R.id.cardVisa)
        cardMaster = findViewById(R.id.cardMaster)
        ivBNICheck = findViewById(R.id.ivBNICheck)
        ivBCACheck = findViewById(R.id.ivBCACheck)
        ivMandiriCheck = findViewById(R.id.ivMandiriCheck)
        ivVisaCheck = findViewById(R.id.ivVisaCheck)
        ivMasterCheck = findViewById(R.id.ivMasterCheck)

        // Isi data dari intent
        findViewById<TextView>(R.id.tvRoomName).text = roomName
        findViewById<TextView>(R.id.tvCheckIn).text = checkIn
        findViewById<TextView>(R.id.tvCheckOut).text = checkOut

        // FIX: Format harga dari integer langsung
        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        val formattedPrice = formatRupiah.format(totalPrice.toLong())
        findViewById<TextView>(R.id.tvSubTotal).text = formattedPrice
        findViewById<TextView>(R.id.tvGrandTotal).text = formattedPrice

        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        selectBank("BNI")

        tabTransfer.setOnClickListener {
            selectedPaymentMethod = "transfer_bank"
            tabTransfer.setBackgroundResource(R.drawable.gold_button)
            tabTransfer.setTextColor(resources.getColor(android.R.color.white))
            tabCard.background = null
            tabCard.setTextColor(resources.getColor(android.R.color.darker_gray))
            layoutTransfer.visibility = View.VISIBLE
            layoutCard.visibility = View.GONE
        }

        tabCard.setOnClickListener {
            selectedPaymentMethod = "kartu_kredit"
            tabCard.setBackgroundResource(R.drawable.gold_button)
            tabCard.setTextColor(resources.getColor(android.R.color.white))
            tabTransfer.background = null
            tabTransfer.setTextColor(resources.getColor(android.R.color.darker_gray))
            layoutTransfer.visibility = View.GONE
            layoutCard.visibility = View.VISIBLE
            selectBank("Visa")
        }

        cardBNI.setOnClickListener { selectBank("BNI") }
        cardBCA.setOnClickListener { selectBank("BCA") }
        cardMandiri.setOnClickListener { selectBank("Mandiri") }
        cardVisa.setOnClickListener { selectBank("Visa") }
        cardMaster.setOnClickListener { selectBank("Mastercard") }

        btnPay.setOnClickListener { processPayment() }
    }

    private fun selectBank(bank: String) {
        selectedBank = bank

        listOf(cardBNI, cardBCA, cardMandiri, cardVisa, cardMaster).forEach {
            it.setCardBackgroundColor(0x26FFFFFF.toInt())
        }
        listOf(ivBNICheck, ivBCACheck, ivMandiriCheck, ivVisaCheck, ivMasterCheck).forEach {
            it.visibility = View.GONE
        }

        when (bank) {
            "BNI" -> {
                cardBNI.setCardBackgroundColor(0x33C9A84C.toInt())
                ivBNICheck.visibility = View.VISIBLE
            }
            "BCA" -> {
                cardBCA.setCardBackgroundColor(0x33C9A84C.toInt())
                ivBCACheck.visibility = View.VISIBLE
            }
            "Mandiri" -> {
                cardMandiri.setCardBackgroundColor(0x33C9A84C.toInt())
                ivMandiriCheck.visibility = View.VISIBLE
            }
            "Visa" -> {
                cardVisa.setCardBackgroundColor(0x33C9A84C.toInt())
                ivVisaCheck.visibility = View.VISIBLE
            }
            "Mastercard" -> {
                cardMaster.setCardBackgroundColor(0x33C9A84C.toInt())
                ivMasterCheck.visibility = View.VISIBLE
            }
        }
    }

    private fun processPayment() {
        if (reservationId == 0) {
            Toast.makeText(this, "ID Reservasi tidak valid!", Toast.LENGTH_SHORT).show()
            return
        }

        showLoading(true)

        val requestBody = TransactionRequest(
            reservation_id = reservationId,
            payment_method = selectedPaymentMethod
        )

        RetrofitClient.instance.storeTransaction(requestBody)
            .enqueue(object : Callback<TransactionResponse> {
                override fun onResponse(
                    call: Call<TransactionResponse>,
                    response: Response<TransactionResponse>
                ) {
                    showLoading(false)
                    if (response.isSuccessful && response.body()?.success == true) {
                        Toast.makeText(
                            this@TransactionPaymentActivity,
                            "Pembayaran Berhasil!",
                            Toast.LENGTH_LONG
                        ).show()

                        val intent = Intent(
                            this@TransactionPaymentActivity,
                            TransactionActivity::class.java
                        )
                        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
                        startActivity(intent)
                        finish()
                    } else {
                        val errorBody = response.errorBody()?.string()
                        Toast.makeText(
                            this@TransactionPaymentActivity,
                            "Gagal: $errorBody",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                override fun onFailure(call: Call<TransactionResponse>, t: Throwable) {
                    showLoading(false)
                    Toast.makeText(
                        this@TransactionPaymentActivity,
                        "Network Error: ${t.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun showLoading(isLoading: Boolean) {
        progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        btnPay.isEnabled = !isLoading
    }
}