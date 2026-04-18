package eu.tutorials.myuniattendancetracker.ui.theme.Instructor

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import eu.tutorials.myuniattendancetracker.R

class ManageStudentsActivity : AppCompatActivity() {

    private lateinit var container: LinearLayout
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_students)

        val backBtn = findViewById<Button>(R.id.backBtn)

        backBtn.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        container = findViewById(R.id.container)

        loadRequests()
    }

    private fun loadRequests() {

        val instructorId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        db.collection("courses")
            .whereEqualTo("instructorId", instructorId)
            .get()
            .addOnSuccessListener { courseDocs ->

                val courseMap = mutableMapOf<String, String>() // courseId → courseName

                for (doc in courseDocs) {
                    courseMap[doc.id] = doc.getString("courseName") ?: "Unknown"
                }

                if (courseMap.isEmpty()) {
                    Toast.makeText(this, "No courses found", Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }

                // 🔥 Fetch only pending requests
                db.collection("enrollment_requests")
                    .whereEqualTo("status", "pending")
                    .get()
                    .addOnSuccessListener { requestDocs ->

                        container.removeAllViews()

                        for (doc in requestDocs) {

                            val studentId = doc.getString("studentId") ?: continue
                            val courseId = doc.getString("courseId") ?: continue

                            // 🔥 Only instructor's courses
                            if (!courseMap.containsKey(courseId)) continue

                            val courseName = courseMap[courseId] ?: "Unknown"

                            // 🔥 Fetch student name
                            db.collection("users").document(studentId).get()
                                .addOnSuccessListener { userDoc ->

                                    val studentName = userDoc.getString("name") ?: "Unknown Student"

                                    val layout = LinearLayout(this)
                                    layout.orientation = LinearLayout.VERTICAL
                                    layout.setPadding(20, 20, 20, 20)

                                    val info = TextView(this)
                                    info.text = "Course: $courseName ($courseId)\nStudent: $studentName"

                                    val approveBtn = Button(this)
                                    approveBtn.text = "Approve"
                                    approveBtn.setBackgroundColor(resources.getColor(android.R.color.holo_green_dark))
                                    approveBtn.setTextColor(resources.getColor(android.R.color.black))

                                    val rejectBtn = Button(this)
                                    rejectBtn.text = "Reject"
                                    rejectBtn.setBackgroundColor(resources.getColor(android.R.color.holo_red_dark))
                                    rejectBtn.setTextColor(resources.getColor(android.R.color.white))

                                    approveBtn.setOnClickListener {
                                        approveRequest(doc.id, studentId, courseId)
                                        container.removeView(layout)
                                    }

                                    rejectBtn.setOnClickListener {
                                        rejectRequest(doc.id)
                                        container.removeView(layout)
                                    }

                                    layout.addView(info)
                                    layout.addView(approveBtn)
                                    layout.addView(rejectBtn)

                                    container.addView(layout)
                                }
                                .addOnFailureListener {
                                    Toast.makeText(this, "User fetch failed", Toast.LENGTH_SHORT).show()
                                }
                        }
                    }
            }
    }
    private fun approveRequest(docId: String, studentId: String, courseId: String) {

        val enrollment = mapOf(
            "studentId" to studentId,
            "courseId" to courseId
        )

        db.collection("enrollments").add(enrollment)

        db.collection("enrollment_requests")
            .document(docId)
            .update("status", "approved")

        Toast.makeText(this, "Approved", Toast.LENGTH_SHORT).show()
    }

    private fun rejectRequest(docId: String) {

        db.collection("enrollment_requests")
            .document(docId)
            .update("status", "rejected")

        Toast.makeText(this, "Rejected", Toast.LENGTH_SHORT).show()
    }
}