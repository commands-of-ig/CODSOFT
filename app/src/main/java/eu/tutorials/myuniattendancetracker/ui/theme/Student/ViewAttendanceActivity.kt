package eu.tutorials.myuniattendancetracker.ui.theme.Student

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import eu.tutorials.myuniattendancetracker.R
import java.text.SimpleDateFormat
import java.util.*

class ViewAttendanceActivity : AppCompatActivity() {

    private lateinit var calendarGrid: GridLayout
    private lateinit var percentText: TextView
    private lateinit var percentBtn: Button

    private lateinit var backbtn: Button

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private var courseId: String = ""
    private val attendanceDates = mutableSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_attendance)

        calendarGrid = findViewById(R.id.calendarGrid)
        percentText = findViewById(R.id.percentText)
        percentBtn = findViewById(R.id.percentBtn)
        val backBtn = findViewById<Button>(R.id.backBtn)
        courseId = intent.getStringExtra("courseId") ?: ""

        Toast.makeText(this, "Viewing courseId: $courseId", Toast.LENGTH_LONG).show()

        backBtn.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
        loadAttendance()

        percentBtn.setOnClickListener {
            calculatePercentage()
        }
    }

    private fun loadAttendance() {

        val uid = auth.currentUser?.uid ?: return

        attendanceDates.clear()

        // 🔥 TEMP FIX → supports old "c1" + new docId
        db.collection("attendance")
            .whereEqualTo("studentId", uid)
            .get()
            .addOnSuccessListener { docs ->

                for (doc in docs) {

                    val cId = doc.getString("courseId") ?: continue
                    val date = doc.getString("date") ?: continue
                    val status = doc.getString("status") ?: ""

                    // ✅ Accept both old and new IDs
                    if (cId == courseId && status == "Present") {
                        attendanceDates.add(date)
                    }
                }

                drawCalendar()
            }
    }

    private fun drawCalendar() {

        calendarGrid.removeAllViews()

        val calendar = Calendar.getInstance()

        // Set to first day of current month
        calendar.set(Calendar.DAY_OF_MONTH, 1)

        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)

        val firstDay = calendar.get(Calendar.DAY_OF_WEEK)
        val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)

        // Convert Sunday=1 → Monday=1 format
        val startOffset = if (firstDay == Calendar.SUNDAY) 6 else firstDay - 2

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        sdf.timeZone = TimeZone.getTimeZone("Asia/Kolkata")

        // 🔹 EMPTY CELLS BEFORE DAY 1
        for (i in 0 until startOffset) {

            val empty = TextView(this)

            val params = GridLayout.LayoutParams().apply {
                width = 0
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            }

            empty.layoutParams = params
            calendarGrid.addView(empty)
        }

        // 🔹 ACTUAL DAYS
        for (day in 1..daysInMonth) {

            val cell = TextView(this)
            cell.text = day.toString()
            cell.gravity = android.view.Gravity.CENTER
            cell.setPadding(16, 16, 16, 16)

            val params = GridLayout.LayoutParams().apply {
                width = 0
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            }

            cell.layoutParams = params

            val tempCal = Calendar.getInstance()
            tempCal.set(year, month, day)

            val dateStr = sdf.format(tempCal.time)

            if (attendanceDates.contains(dateStr)) {
                cell.setBackgroundColor(resources.getColor(android.R.color.holo_green_light))
            } else {
                cell.setBackgroundColor(resources.getColor(android.R.color.darker_gray))
            }

            calendarGrid.addView(cell)
        }
    }

    private fun calculatePercentage() {

        val cal = Calendar.getInstance()
        val today = cal.get(Calendar.DAY_OF_MONTH)

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        var totalDays = 0
        var presentDays = 0

        for (day in 1..today) {

            val tempCal = Calendar.getInstance()
            tempCal.set(Calendar.DAY_OF_MONTH, day)

            val dayOfWeek = tempCal.get(Calendar.DAY_OF_WEEK)

            // ❌ Skip Sundays
            if (dayOfWeek == Calendar.SUNDAY) continue

            totalDays++

            val dateStr = sdf.format(tempCal.time)

            if (attendanceDates.contains(dateStr)) {
                presentDays++
            }
        }

        val percentage = if (totalDays == 0) 0 else (presentDays * 100) / totalDays

        percentText.text = "Attendance: $percentage%"
    }
}