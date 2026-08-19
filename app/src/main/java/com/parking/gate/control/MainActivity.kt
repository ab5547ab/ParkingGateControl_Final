package com.parking.gate.control

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    companion object {
        private const val PERMISSION_CALL_PHONE = 1
        private const val PREFS_NAME = "ParkingGatePrefs"
        private const val GATES_KEY = "gates"
    }

    private lateinit var gatesContainer: GridLayout
    private lateinit var prefs: SharedPreferences
    private var gatesList = mutableListOf<GateData>()

    data class GateData(
        var id: String,
        var name: String,
        var phoneNumber: String
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        gatesContainer = findViewById(R.id.gatesContainer)

        requestPhonePermission()
        loadGates()
        buildUI()
    }

    private fun requestPhonePermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CALL_PHONE),
                PERMISSION_CALL_PHONE
            )
        }
    }

    private fun loadGates() {
        val gatesJson = prefs.getString(GATES_KEY, null)
        if (gatesJson != null && gatesJson.isNotEmpty()) {
            gatesJson.split("|").forEach { gateStr ->
                val parts = gateStr.split(",")
                if (parts.size >= 3) {
                    gatesList.add(GateData(parts[0], parts[1], parts[2]))
                }
            }
        } else {
            gatesList.add(GateData("gate1", "חנייה עילית", "0559643981"))
            gatesList.add(GateData("gate2", "חנייה תת קרקעית", "0559643987"))
            saveGates()
        }
    }

    private fun saveGates() {
        val gatesJson = gatesList.joinToString("|") { "${it.id},${it.name},${it.phoneNumber}" }
        prefs.edit().putString(GATES_KEY, gatesJson).apply()
    }

    private fun buildUI() {
        gatesContainer.removeAllViews()
        gatesContainer.columnCount = 2

        gatesList.forEach { gate ->
            val button = createGateButton(gate)
            val params = GridLayout.LayoutParams().apply {
                width = 0
                height = GridLayout.LayoutParams.WRAP_CONTENT
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(16, 16, 16, 16)
            }
            gatesContainer.addView(button, params)
        }
    }

    private fun createGateButton(gate: GateData): View {
        val button = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                200
            )
            setBackgroundColor(ContextCompat.getColor(this@MainActivity, R.color.gate_button_bg))
            elevation = 8f
            setPadding(16, 16, 16, 16)

            setOnClickListener {
                callGate(gate)
            }

            val emojiView = TextView(this@MainActivity).apply {
                text = "🅿️"
                textSize = 48f
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                textAlignment = View.TEXT_ALIGNMENT_CENTER
            }

            val nameView = TextView(this@MainActivity).apply {
                text = gate.name
                textSize = 16f
                setTextColor(ContextCompat.getColor(this@MainActivity, R.color.text_primary))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                textAlignment = View.TEXT_ALIGNMENT_CENTER
            }

            addView(emojiView)
            addView(nameView)
        }

        return button
    }

    private fun callGate(gate: GateData) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE)
            == PackageManager.PERMISSION_GRANTED
        ) {
            try {
                val intent = Intent(Intent.ACTION_CALL).apply {
                    data = Uri.parse("tel:${gate.phoneNumber}")
                }
                startActivity(intent)
                Toast.makeText(this, "חיוג אל ${gate.name}", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this, "שגיאה בחיוג", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "דרוש הרשאה לחיוג", Toast.LENGTH_SHORT).show()
        }
    }
}
