package com.smk.amanjiwo_reservation

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.smk.amanjiwo_reservation.adapter.RoomAdapter
import com.smk.amanjiwo_reservation.api.RetrofitClient
import com.smk.amanjiwo_reservation.model.AvailabilityRequest
import com.smk.amanjiwo_reservation.model.AvailabilityResponse
import com.smk.amanjiwo_reservation.model.RoomResponse
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class Executive_suite : Fragment() {

    private lateinit var rvExecutive: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var spinnerRoom: Spinner
    private lateinit var tvCheckIn: TextView
    private lateinit var tvCheckOut: TextView
    private lateinit var btnCheckAvailability: TextView
    private lateinit var cardResult: LinearLayout
    private lateinit var tvAvailabilityStatus: TextView
    private lateinit var tvAvailabilityDetail: TextView
    private lateinit var layoutNights: LinearLayout
    private lateinit var layoutTotal: LinearLayout
    private lateinit var tvNights: TextView
    private lateinit var tvTotalPrice: TextView

    private var roomAdapter: RoomAdapter? = null
    private var selectedRoomTypeId: Int? = null

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val displayFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    private var checkInDate: String? = null
    private var checkOutDate: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_executive_suite, container, false)

        rvExecutive          = view.findViewById(R.id.rvExecutiveSuite)
        progressBar          = view.findViewById(R.id.progressBar)
        spinnerRoom          = view.findViewById(R.id.spinnerRoomExecutive)
        tvCheckIn            = view.findViewById(R.id.tvCheckInExecutive)
        tvCheckOut           = view.findViewById(R.id.tvCheckOutExecutive)
        btnCheckAvailability = view.findViewById(R.id.btnCheckAvailabilityExecutive)
        cardResult           = view.findViewById(R.id.cardAvailabilityResultExecutive)
        tvAvailabilityStatus = view.findViewById(R.id.tvAvailabilityStatusExecutive)
        tvAvailabilityDetail = view.findViewById(R.id.tvAvailabilityDetailExecutive)
        layoutNights         = view.findViewById(R.id.layoutNightsExecutive)
        layoutTotal          = view.findViewById(R.id.layoutTotalExecutive)
        tvNights             = view.findViewById(R.id.tvNightsExecutive)
        tvTotalPrice         = view.findViewById(R.id.tvTotalPriceExecutive)

        // ✅ Fix scroll - matikan fixed size
        rvExecutive.layoutManager = LinearLayoutManager(requireContext())
        rvExecutive.setHasFixedSize(false)

        val searchQuery = arguments?.getString("SEARCH_QUERY") ?: ""
        val minPrice    = arguments?.getInt("MIN_PRICE")?.takeIf { it != 0 }
        val maxPrice    = arguments?.getInt("MAX_PRICE")?.takeIf { it != 0 }

        view.findViewById<TextView>(R.id.tvTabJunior)?.setOnClickListener {
            switchFragment(Junior_suite(), searchQuery, minPrice, maxPrice)
        }
        view.findViewById<TextView>(R.id.tvTabPresidential)?.setOnClickListener {
            switchFragment(Presidential_suite(), searchQuery, minPrice, maxPrice)
        }

        tvCheckIn.setOnClickListener {
            showDatePicker { date, display ->
                checkInDate = date
                tvCheckIn.text = display
            }
        }
        tvCheckOut.setOnClickListener {
            showDatePicker { date, display ->
                checkOutDate = date
                tvCheckOut.text = display
            }
        }

        btnCheckAvailability.setOnClickListener {
            val roomId = selectedRoomTypeId ?: run {
                Toast.makeText(requireContext(), "Pilih tipe kamar", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val ci = checkInDate ?: run {
                Toast.makeText(requireContext(), "Pilih tanggal check-in", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val co = checkOutDate ?: run {
                Toast.makeText(requireContext(), "Pilih tanggal check-out", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            checkAvailability(roomId, ci, co)
        }

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val searchQuery = arguments?.getString("SEARCH_QUERY") ?: ""
        val minPrice    = arguments?.getInt("MIN_PRICE")?.takeIf { it != 0 }
        val maxPrice    = arguments?.getInt("MAX_PRICE")?.takeIf { it != 0 }
        getData(searchQuery, minPrice, maxPrice)
    }

    private fun showDatePicker(onSelected: (String, String) -> Unit) {
        val cal = Calendar.getInstance()
        DatePickerDialog(requireContext(), { _, y, m, d ->
            val cal2 = Calendar.getInstance().apply { set(y, m, d) }
            onSelected(dateFormat.format(cal2.time), displayFormat.format(cal2.time))
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
    }

    private fun checkAvailability(roomTypeId: Int, checkIn: String, checkOut: String) {
        progressBar.visibility = View.VISIBLE
        cardResult.visibility  = View.GONE

        val body = AvailabilityRequest(roomTypeId, checkIn, checkOut)
        RetrofitClient.instance.Avaibility(body)
            .enqueue(object : Callback<AvailabilityResponse> {
                override fun onResponse(
                    call: Call<AvailabilityResponse>,
                    response: Response<AvailabilityResponse>
                ) {
                    progressBar.visibility = View.GONE
                    val result = response.body()
                    if (result != null) {
                        cardResult.visibility = View.VISIBLE
                        if (result.available) {
                            tvAvailabilityStatus.text = "✅ Kamar Tersedia"
                            tvAvailabilityStatus.setTextColor(
                                resources.getColor(android.R.color.holo_green_dark, null)
                            )
                            layoutNights.visibility = View.VISIBLE
                            tvNights.text = "${result.nights} malam"
                            layoutTotal.visibility = View.VISIBLE
                            val fmt = NumberFormat.getNumberInstance(Locale("id", "ID"))
                            tvTotalPrice.text = "Rp ${fmt.format(result.total_price)}"
                            tvAvailabilityDetail.visibility = View.GONE
                        } else {
                            tvAvailabilityStatus.text = "❌ Kamar Tidak Tersedia"
                            tvAvailabilityStatus.setTextColor(
                                resources.getColor(android.R.color.holo_red_dark, null)
                            )
                            layoutNights.visibility = View.GONE
                            layoutTotal.visibility  = View.GONE
                            tvAvailabilityDetail.visibility = View.VISIBLE
                            tvAvailabilityDetail.text = result.message
                        }
                    }
                }

                override fun onFailure(call: Call<AvailabilityResponse>, t: Throwable) {
                    progressBar.visibility = View.GONE
                    Toast.makeText(requireContext(), "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun getData(keyword: String, min: Int?, max: Int?) {
        progressBar.visibility = View.VISIBLE
        RetrofitClient.instance.getRoomTypes("Executive Suite", keyword, min, max)
            .enqueue(object : Callback<RoomResponse> {
                override fun onResponse(
                    call: Call<RoomResponse>,
                    response: Response<RoomResponse>
                ) {
                    progressBar.visibility = View.GONE
                    if (response.isSuccessful && response.body() != null) {
                        val listData = response.body()?.data
                        if (!listData.isNullOrEmpty()) {
                            val names = listData.map { it.name }
                            val spinnerAdapter = ArrayAdapter(
                                requireContext(),
                                android.R.layout.simple_spinner_dropdown_item,
                                names
                            )
                            spinnerRoom.adapter = spinnerAdapter
                            spinnerRoom.onItemSelectedListener =
                                object : AdapterView.OnItemSelectedListener {
                                    override fun onItemSelected(
                                        p: AdapterView<*>?, v: View?, pos: Int, id: Long
                                    ) {
                                        selectedRoomTypeId = listData[pos].id
                                    }
                                    override fun onNothingSelected(p: AdapterView<*>?) {}
                                }
                            val mappedList = listData.mapIndexed { i, room ->
                                room.copy(imageLocal = getExecutiveImage(i))
                            }
                            roomAdapter = RoomAdapter(mappedList)
                            rvExecutive.adapter = roomAdapter
                        } else {
                            Toast.makeText(requireContext(), "Kamar tidak ditemukan", Toast.LENGTH_SHORT).show()
                        }
                    }
                }

                override fun onFailure(call: Call<RoomResponse>, t: Throwable) {
                    progressBar.visibility = View.GONE
                    Toast.makeText(requireContext(), "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun switchFragment(fragment: Fragment, query: String, min: Int?, max: Int?) {
        val bundle = Bundle().apply {
            putString("SEARCH_QUERY", query)
            min?.let { putInt("MIN_PRICE", it) }
            max?.let { putInt("MAX_PRICE", it) }
        }
        fragment.arguments = bundle
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }

    private fun getExecutiveImage(index: Int): Int {
        val images = arrayOf(
            R.drawable.executive,
            R.drawable.executive_twin_suite,
            R.drawable.executive_lounge_suite,
            R.drawable.executive_corner_suite
        )
        return images[index % images.size]
    }
}