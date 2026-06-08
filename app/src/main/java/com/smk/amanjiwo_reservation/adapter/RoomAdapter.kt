package com.smk.amanjiwo_reservation.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.smk.amanjiwo_reservation.Detail_room
import com.smk.amanjiwo_reservation.R
import com.smk.amanjiwo_reservation.model.RoomType
import java.text.NumberFormat
import java.util.Locale

class RoomAdapter(private val roomList: List<RoomType>) :
    RecyclerView.Adapter<RoomAdapter.RoomViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RoomViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_room, parent, false)
        return RoomViewHolder(view)
    }

    override fun onBindViewHolder(holder: RoomViewHolder, position: Int) {
        val room = roomList[position]
        val context = holder.itemView.context

        holder.tvName.text = room.name
        holder.tvDesc.text = room.description

        val localeID = Locale("in", "ID")
        val formatRupiah = NumberFormat.getCurrencyInstance(localeID)
        val formattedPrice = formatRupiah.format(room.price_per_night.toLong())
        holder.tvPrice.text = formattedPrice

        if (room.imageLocal != 0) {
            holder.imgRoom.setImageResource(room.imageLocal)
        } else {
            holder.imgRoom.setImageResource(R.drawable.junior)
        }

        holder.itemView.setOnClickListener {
            val aturan = """
                Aturan Reservasi Amanjiwo:
                1. Check-in mulai pukul 14:00 WIB.
                2. Check-out maksimal pukul 12:00 WIB.
                3. Pembatalan gratis minimal 24 jam sebelum kedatangan.
                4. Dilarang merokok di dalam area kamar.
                5. Harga sudah termasuk sarapan (Breakfast) untuk 2 orang.
            """.trimIndent()

            val intent = Intent(context, Detail_room::class.java).apply {
                putExtra("ROOM_ID", room.id)
                putExtra("ROOM_NAME", room.name)
                putExtra("ROOM_PRICE", formattedPrice)
                putExtra("ROOM_PRICE_RAW", room.price_per_night)
                putExtra("ROOM_IMAGE", room.imageLocal)
                putExtra("ROOM_RULES", aturan)  // ✅ semua extra sebelum startActivity
            }
            context.startActivity(intent)  // ✅ dipanggil sekali saja
        }
    }

    override fun getItemCount(): Int = roomList.size

    class RoomViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvName: TextView = itemView.findViewById(R.id.tvRoomName)
        val tvPrice: TextView = itemView.findViewById(R.id.tvRoomPrice)
        val tvDesc: TextView = itemView.findViewById(R.id.tvRoomDesc)
        val imgRoom: ImageView = itemView.findViewById(R.id.imgRoom)
    }
}