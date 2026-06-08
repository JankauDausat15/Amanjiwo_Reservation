package com.smk.amanjiwo_reservation

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment

class Main_menu : AppCompatActivity() {

    private lateinit var mainScrollView: ScrollView
    private lateinit var fragmentContainer: FrameLayout
    private lateinit var layoutHeader: View
    private lateinit var etSearchMain: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main_menu)

        val rootLayout = findViewById<View>(R.id.main)
        mainScrollView = findViewById(R.id.mainScrollView)
        fragmentContainer = findViewById(R.id.fragment_container)
        layoutHeader = findViewById(R.id.layoutHeader)
        etSearchMain = findViewById(R.id.etSearch)

        val tvWelcome = findViewById<TextView>(R.id.tvWelcome)
        val btnSearch = findViewById<Button>(R.id.btnSearchRoom)
        val ivProfileTop = findViewById<ImageView>(R.id.ivProfileTop)

        val navHome = findViewById<LinearLayout>(R.id.navHome)
        val navRooms = findViewById<LinearLayout>(R.id.navRooms)
        val navBooking = findViewById<LinearLayout>(R.id.navBooking)
        val navProfile = findViewById<LinearLayout>(R.id.navProfile)

        ViewCompat.setOnApplyWindowInsetsListener(rootLayout) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val sharedPref = getSharedPreferences("USER_DATA", Context.MODE_PRIVATE)
        val userName = sharedPref.getString("NAME", "Guest")
        tvWelcome.text = "Welcome, $userName"

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (fragmentContainer.visibility == View.VISIBLE) {
                    showHome()
                } else {
                    finish()
                }
            }
        })

        // FIX: Profile icon di header juga buka ProfileActivity
        ivProfileTop.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        navHome.setOnClickListener { showHome() }

        navRooms.setOnClickListener {
            navigateToSearch("", null, null)
        }

        btnSearch.setOnClickListener {
            val input = etSearchMain.text.toString().trim()
            if (input.isEmpty()) {
                navigateToSearch("", null, null)
                return@setOnClickListener
            }
            val cleanInput = input.replace(".", "").replace(",", "")
            if (cleanInput.all { it.isDigit() }) {
                try {
                    val price = cleanInput.toInt()
                    navigateToSearch("", price, price)
                    Toast.makeText(this, "Searching price: Rp $price", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(this, "Price too high!", Toast.LENGTH_SHORT).show()
                }
            } else {
                navigateToSearch(input, null, null)
                Toast.makeText(this, "Searching: $input", Toast.LENGTH_SHORT).show()
            }
        }

        // FIX: Booking buka TransactionActivity
        navBooking.setOnClickListener {
            startActivity(Intent(this, TransactionActivity::class.java))
        }

        // FIX: Profile buka ProfileActivity
        navProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    private fun navigateToSearch(query: String, minPrice: Int?, maxPrice: Int?) {
        val fragment = Junior_suite()
        val bundle = Bundle()
        bundle.putString("SEARCH_QUERY", query)
        if (minPrice != null) bundle.putInt("MIN_PRICE", minPrice)
        if (maxPrice != null) bundle.putInt("MAX_PRICE", maxPrice)
        fragment.arguments = bundle
        replaceFragment(fragment)
    }

    private fun showHome() {
        mainScrollView.visibility = View.VISIBLE
        layoutHeader.visibility = View.VISIBLE
        fragmentContainer.visibility = View.GONE
        val currentFragment = supportFragmentManager.findFragmentById(R.id.fragment_container)
        if (currentFragment != null) {
            supportFragmentManager.beginTransaction().remove(currentFragment).commit()
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        mainScrollView.visibility = View.GONE
        layoutHeader.visibility = View.GONE
        fragmentContainer.visibility = View.VISIBLE
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }
}