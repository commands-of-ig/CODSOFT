package eu.tutorials.myuniattendancetracker.ui.theme.Instructor



import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import eu.tutorials.myuniattendancetracker.R
import eu.tutorials.myuniattendancetracker.ui.theme.auth.LoginActivity

class InstructorDashboardActivity : AppCompatActivity() {

    private lateinit var createCourseBtn: Button
    private lateinit var manageStudentsBtn: Button
    private lateinit var logoutBtn: Button

    private lateinit var rosterBtn: Button

    private lateinit var helloText: TextView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_instructor_dashboard)

        createCourseBtn = findViewById(R.id.createCourseBtn)
        manageStudentsBtn = findViewById(R.id.manageStudentsBtn)
        logoutBtn = findViewById(R.id.logoutBtn)
        helloText = findViewById(R.id.helloText)   // ✅ FIXED

        loadUserName()

        rosterBtn = findViewById(R.id.rosterBtn)

        rosterBtn.setOnClickListener {
            startActivity(Intent(this, StudentRosterActivity::class.java))
        }

        createCourseBtn.setOnClickListener {
            startActivity(Intent(this, CreateCourseActivity::class.java))
        }

        manageStudentsBtn.setOnClickListener {
            startActivity(Intent(this, ManageStudentsActivity::class.java))
        }

        logoutBtn.setOnClickListener {
            FirebaseAuth.getInstance().signOut()

            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

            startActivity(intent)
            finish()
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
}