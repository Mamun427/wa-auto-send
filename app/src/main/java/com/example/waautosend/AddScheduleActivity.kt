package com.example.waautosend

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddScheduleActivity : AppCompatActivity() {

    private val calendar = Calendar.getInstance()
    private var dateTimeSet = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_schedule)

        val phoneInput = findViewById<EditText>(R.id.phoneInput)
        val messageInput = findViewById<EditText>(R.id.messageInput)
        val selectedDateTimeText = findViewById<TextView>(R.id.selectedDateTimeText)
        val whatsappTypeGroup = findViewById<RadioGroup>(R.id.whatsappTypeGroup)

        findViewById<Button>(R.id.pickDateTimeButton).setOnClickListener {
            val now = Calendar.getInstance()
            DatePickerDialog(this, { _, year, month, day ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, day)

                TimePickerDialog(this, { _, hour, minute ->
                    calendar.set(Calendar.HOUR_OF_DAY, hour)
                    calendar.set(Calendar.MINUTE, minute)
                    calendar.set(Calendar.SECOND, 0)
                    dateTimeSet = true
                    val fmt = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
                    selectedDateTimeText.text = fmt.format(calendar.time)
                }, now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), false).show()

            }, now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH)).show()
        }

        findViewById<Button>(R.id.saveScheduleButton).setOnClickListener {
            val phone = phoneInput.text.toString().trim()
            val message = messageInput.text.toString().trim()

            if (phone.isEmpty() || message.isEmpty()) {
                Toast.makeText(this, "ফোন নম্বর ও মেসেজ দুটোই দিতে হবে", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!dateTimeSet) {
                Toast.makeText(this, "তারিখ ও সময় নির্বাচন করুন", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (calendar.timeInMillis <= System.currentTimeMillis()) {
                Toast.makeText(this, "ভবিষ্যতের একটি সময় নির্বাচন করুন", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val useBusiness = whatsappTypeGroup.checkedRadioButtonId == R.id.radioBusinessWhatsapp
            val id = ScheduleStore.nextId(this)
            val item = ScheduledMessage(id, phone, message, calendar.timeInMillis, useBusiness)
            ScheduleStore.add(this, item)
            AlarmScheduler.schedule(this, item)

            Toast.makeText(this, "শিডিউল সেভ হয়েছে", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}