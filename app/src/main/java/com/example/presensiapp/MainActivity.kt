package com.example.presensiapp

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.View
import android.view.Window
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.CalendarView
import android.widget.EditText
import android.widget.TextView
import android.widget.TimePicker
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var calendarView: CalendarView
    private lateinit var timePicker: TimePicker
    private lateinit var spinnerStatus: AutoCompleteTextView
    private lateinit var etKeterangan: EditText
    private lateinit var btnSubmit: Button
    private lateinit var tvNotification: TextView

    private val calendar = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Inisialisasi View
        calendarView = findViewById(R.id.calendarView)
        timePicker = findViewById(R.id.timePicker)
        spinnerStatus = findViewById(R.id.spinnerStatus)
        etKeterangan = findViewById(R.id.etKeterangan)
        btnSubmit = findViewById(R.id.btnSubmit)
        tvNotification = findViewById(R.id.tvNotification)

        setupCalendar()
        setupDropdown()
        setupSubmitButton()
        setupBackPressedHandler()
    }

    private fun setupCalendar() {
        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.MONTH, month)
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
        }
    }

    private fun setupDropdown() {
        val listStatus = arrayOf("Hadir Tepat Waktu", "Sakit", "Terlambat", "Izin")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, listStatus)
        spinnerStatus.setAdapter(adapter)

        spinnerStatus.setOnItemClickListener { _, _, position, _ ->
            val selectedStatus = listStatus[position]
            if (selectedStatus != "Hadir Tepat Waktu") {
                etKeterangan.visibility = View.VISIBLE
            } else {
                etKeterangan.visibility = View.GONE
                etKeterangan.text.clear()
            }
        }
    }

    private fun setupSubmitButton() {
        btnSubmit.setOnClickListener {
            val selectedStatus = spinnerStatus.text.toString()

            if (selectedStatus != "Hadir Tepat Waktu" && etKeterangan.text.toString().trim().isEmpty()) {
                Toast.makeText(this, "Harap isi keterangan terlebih dahulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            calendar.set(Calendar.HOUR_OF_DAY, timePicker.hour)
            calendar.set(Calendar.MINUTE, timePicker.minute)

            val dateFormat = SimpleDateFormat("dd MMMM yyyy 'jam' HH:mm", Locale("id", "ID"))
            val formattedDate = dateFormat.format(calendar.time)

            tvNotification.text = "Presensi berhasil $formattedDate AM"
            tvNotification.visibility = View.VISIBLE
        }
    }

    private fun setupBackPressedHandler() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                showCustomExitDialog()
            }
        })
    }

    private fun showCustomExitDialog() {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_exit)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setCancelable(true)

        val btnCancel = dialog.findViewById<Button>(R.id.btnCancel)
        val btnExit = dialog.findViewById<Button>(R.id.btnExit)

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        btnExit.setOnClickListener {
            dialog.dismiss()
            finish()
        }

        dialog.show()
    }
}