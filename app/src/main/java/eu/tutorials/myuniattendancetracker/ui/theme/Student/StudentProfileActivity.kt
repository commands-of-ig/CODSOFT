package eu.tutorials.myuniattendancetracker.ui.theme.Student

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import eu.tutorials.myuniattendancetracker.R

class StudentProfileActivity : AppCompatActivity() {

    private lateinit var nameTv: TextView
    private lateinit var emailTv: TextView
    private lateinit var roleTv: TextView
    private lateinit var courseCountTv: TextView

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_profile)

        nameTv = findViewById(R.id.nameTv)
        emailTv = findViewById(R.id.emailTv)
        roleTv = findViewById(R.id.roleTv)
        courseCountTv = findViewById(R.id.courseCountTv)

        loadProfile()
        loadCourseCount()
    }

    private fun loadProfile() {

        val uid = auth.currentUser?.uid ?: return

        db.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { doc ->

                nameTv.text = "Name: ${doc.getString("name") ?: "N/A"}"
                emailTv.text = "Email: ${doc.getString("email") ?: "N/A"}"
                roleTv.text = "Role: ${doc.getString("role") ?: "N/A"}"
            }
    }

    private fun loadCourseCount() {

        val uid = auth.currentUser?.uid ?: return

        db.collection("courses")
            .whereArrayContains("students", uid)
            .get()
            .addOnSuccessListener { result ->

                val count = result.size()
                courseCountTv.text = "Courses Enrolled: $count"
            }
    }
}