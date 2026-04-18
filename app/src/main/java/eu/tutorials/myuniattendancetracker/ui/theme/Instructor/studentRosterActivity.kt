package eu.tutorials.myuniattendancetracker.ui.theme.Instructor



import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import eu.tutorials.myuniattendancetracker.R

class StudentRosterActivity : AppCompatActivity() {

    private lateinit var container: LinearLayout
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_roster)

        val backBtn = findViewById<Button>(R.id.backBtn)
        container = findViewById(R.id.container)

        backBtn.setOnClickListener {
            finish()
        }

        loadRoster()
    }

    private fun loadRoster() {

        val instructorId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        db.collection("courses")
            .whereEqualTo("instructorId", instructorId)
            .get()
            .addOnSuccessListener { courseDocs ->

                val courseMap = mutableMapOf<String, String>() // courseId → courseName

                for (doc in courseDocs) {
                    courseMap[doc.id] = doc.getString("courseName") ?: "Unknown Course"
                }

                if (courseMap.isEmpty()) return@addOnSuccessListener

                db.collection("enrollments")
                    .get()
                    .addOnSuccessListener { enrollDocs ->

                        container.removeAllViews()

                        // 🔥 Prevent duplicate display
                        val seen = mutableSetOf<String>()

                        for (doc in enrollDocs) {

                            val studentId = doc.getString("studentId") ?: continue
                            val courseId = doc.getString("courseId") ?: continue

                            if (!courseMap.containsKey(courseId)) continue

                            val key = "$studentId-$courseId"
                            if (seen.contains(key)) continue
                            seen.add(key)

                            val courseName = courseMap[courseId] ?: "Unknown Course"

                            db.collection("users").document(studentId).get()
                                .addOnSuccessListener { userDoc ->

                                    val studentName = userDoc.getString("name") ?: "Unknown Student"

                                    val layout = LinearLayout(this)
                                    layout.orientation = LinearLayout.HORIZONTAL
                                    layout.setPadding(10, 10, 10, 10)

                                    val nameText = TextView(this)
                                    nameText.text = "$studentName\n$courseName"
                                    nameText.layoutParams = LinearLayout.LayoutParams(
                                        0,
                                        LinearLayout.LayoutParams.WRAP_CONTENT,
                                        1f
                                    )

                                    val percentBtn = Button(this)
                                    percentBtn.text = "VIEW %"
                                    percentBtn.setBackgroundColor(resources.getColor(android.R.color.holo_blue_dark))
                                    percentBtn.setTextColor(resources.getColor(android.R.color.white))

                                    val deleteBtn = Button(this)
                                    deleteBtn.text = "✖"
                                    deleteBtn.setTextColor(resources.getColor(android.R.color.holo_red_dark))
                                    deleteBtn.setBackgroundColor(android.graphics.Color.TRANSPARENT)

                                    // 🔥 Attendance
                                    percentBtn.setOnClickListener {
                                        showAttendance(studentId, courseId)
                                    }

                                    // 🔥 Remove student
                                    deleteBtn.setOnClickListener {
                                        removeStudent(studentId, courseId)
                                        container.removeView(layout)
                                    }

                                    layout.addView(nameText)
                                    layout.addView(percentBtn)
                                    layout.addView(deleteBtn)

                                    container.addView(layout)
                                }
                        }
                    }
            }
    }

    private fun showAttendance(studentId: String, courseId: String) {

        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        val today = java.util.Calendar.getInstance()

        // 🔹 total days till today (rough estimate)
        val totalDays = today.get(java.util.Calendar.DAY_OF_MONTH)

        db.collection("attendance")
            .whereEqualTo("studentId", studentId)
            .whereEqualTo("courseId", courseId)
            .get()
            .addOnSuccessListener { docs ->

                val present = docs.size()

                val percent = if (totalDays == 0) 0 else (present * 100 / totalDays)

                Toast.makeText(this, "Attendance: $percent%", Toast.LENGTH_LONG).show()
            }
    }

    private fun removeStudent(studentId: String, courseId: String) {

        db.collection("enrollments")
            .whereEqualTo("studentId", studentId)
            .whereEqualTo("courseId", courseId)
            .get()
            .addOnSuccessListener { docs ->

                for (doc in docs) {
                    db.collection("enrollments").document(doc.id).delete()
                }

                Toast.makeText(this, "Student Removed", Toast.LENGTH_SHORT).show()
            }
    }
}