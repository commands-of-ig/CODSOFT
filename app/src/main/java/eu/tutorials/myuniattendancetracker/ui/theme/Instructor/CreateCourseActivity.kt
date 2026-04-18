package eu.tutorials.myuniattendancetracker.ui.theme.Instructor

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import eu.tutorials.myuniattendancetracker.R

class CreateCourseActivity : AppCompatActivity() {

    private lateinit var courseNameEt: EditText
    private lateinit var createBtn: Button

    private lateinit var backbtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_course)

        courseNameEt = findViewById(R.id.courseNameEt)
        createBtn = findViewById(R.id.createBtn)


        val backBtn = findViewById<Button>(R.id.backBtn)

        backBtn.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()   // 🔙 goes back to Instructor Dashboard
        }

        createBtn.setOnClickListener {

            val courseName = courseNameEt.text.toString().trim()

            if (courseName.isEmpty()) {
                Toast.makeText(this, "Enter course name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val instructorId = FirebaseAuth.getInstance().currentUser?.uid ?: return@setOnClickListener

            val db = FirebaseFirestore.getInstance()

            // ✅ Create document first to get ID
            val docRef = db.collection("courses").document()

            val courseMap = mapOf(
                "courseName" to courseName,
                "instructorId" to instructorId
            )

            docRef.set(courseMap)
                .addOnSuccessListener {
                    Toast.makeText(this, "Course Created", Toast.LENGTH_SHORT).show()
                    finish()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Failed to create course", Toast.LENGTH_SHORT).show()
                }
        }
    }
}