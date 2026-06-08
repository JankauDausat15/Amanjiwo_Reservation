package com.smk.amanjiwo_reservation.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.smk.amanjiwo_reservation.R
import com.smk.amanjiwo_reservation.model.ReservationData
import java.text.NumberFormat
import java.util.Locale

class TransactionAdapter(private val list: List<ReservationData>) :
    RecyclerView.Adapter<TransactionAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvTransRoomName)
        val tvDate: TextView = view.findViewById(R.id.tvTransDate)
        val tvPrice: TextView = view.findViewById(R.id.tvTransPrice)
        val tvStatus: TextView = view.findViewById(R.id.tvTransStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = list[position]

        holder.tvName.text = item.room_type?.name ?: "Room Type"
        holder.tvDate.text = "Check-in: ${item.check_in}"

        val formatRupiah = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
        holder.tvPrice.text = formatRupiah.format(item.total_price.toDouble())

        // FIX: pakai transaction_status bukan transaction?.status
        val status = item.transaction_status ?: "pending"

        when (status.lowercase()) {
            "paid" -> {
                holder.tvStatus.text = "CONFIRMED"
                holder.tvStatus.setTextColor(Color.parseColor("#4CAF50"))
            }
            "pending" -> {
                holder.tvStatus.text = "PENDING"
                holder.tvStatus.setTextColor(Color.parseColor("#FF9800"))
            }
            "cancelled" -> {
                holder.tvStatus.text = "CANCELLED"
                holder.tvStatus.setTextColor(Color.RED)
            }
            else -> {
                holder.tvStatus.text = status.uppercase()
                holder.tvStatus.setTextColor(Color.WHITE)
            }
        }
    }

    override fun getItemCount(): Int = list.size
}