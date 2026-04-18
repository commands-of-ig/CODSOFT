package eu.tutorials.myuniattendancetracker.ui.theme.Student

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import eu.tutorials.myuniattendancetracker.R
import eu.tutorials.myuniattendancetracker.ui.theme.auth.LoginActivity
import eu.tutorials.myuniattendancetracker.viewmodel.StudentViewModel

class StudentDashboardActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: CourseAdapter
    private val viewModel = StudentViewModel()

    private lateinit var helloText: TextView
    private lateinit var enrollBtn: Button

    private lateinit var logoutBtn: Button


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_dashboard)

        recyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        helloText = findViewById(R.id.helloText)
        enrollBtn = findViewById(R.id.enrollBtn)

        loadUserName()

        enrollBtn.setOnClickListener {
            showCourseList()
        }

        loadCourses()

        val logoutBtn = findViewById<Button>(R.id.logoutBtn)

        logoutBtn.setOnClickListener {

            FirebaseAuth.getInstance().signOut()

            val intent = Intent(this, LoginActivity::class.java)

            // 🔥 Clears backstack (important)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)
        }
    }

    private fun loadUserName() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener {
                helloText.text = "Hello, ${it.getString("name")} 👋"
            }
    }

    private fun loadCourses() {
        viewModel.getCourses { courses ->

            Log.d("DEBUG", "Courses loaded: ${courses.size}")

            adapter = CourseAdapter(
                courses,

                // 🔥 MARK ATTENDANCE
                onMark = { courseId ->

                    Log.d("ATTENDANCE", "Clicked courseId: $courseId")
                    Toast.makeText(this, "Clicked: $courseId", Toast.LENGTH_LONG).show()

                    viewModel.markAttendance(courseId) { success ->

                        if (success) {
                            Toast.makeText(this, "Attendance Marked", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(this, "Failed to mark attendance", Toast.LENGTH_SHORT).show()
                        }
                    }
                },

                // 🔥 VIEW ATTENDANCE
                onView = { courseId ->

                    Log.d("VIEW", "Opening courseId: $courseId")

                    val intent = Intent(this, ViewAttendanceActivity::class.java)
                    intent.putExtra("courseId", courseId)
                    startActivity(intent)
                }
            )

            recyclerView.adapter = adapter
        }
    }

    private fun showCourseList() {
        FirebaseFirestore.getInstance()
            .collection("courses")
            .get()
            .addOnSuccessListener { docs ->

                val names = docs.map { it.getString("courseName") ?: "" }
                val ids = docs.map { it.id }

                AlertDialog.Builder(this)
                    .setTitle("Select Course")
                    .setItems(names.toTypedArray()) { _, i ->

                        Log.d("ENROLL", "Selected courseId: ${ids[i]}")
                        sendRequest(ids[i])
                    }
                    .show()
            }
    }

    private fun sendRequest(courseId: String) {

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        val data = mapOf(
            "studentId" to uid,
            "courseId" to courseId,   // ✅ correct (doc ID)
            "status" to "pending"
        )

        FirebaseFirestore.getInstance()
            .collection("enrollment_requests")
            .add(data)
            .addOnSuccessListener {
                Toast.makeText(this, "Request Sent", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Request Failed", Toast.LENGTH_SHORT).show()
            }
    }
}