package eu.tutorials.myuniattendancetracker.data.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldPath
import eu.tutorials.myuniattendancetracker.data.model.Course
import java.text.SimpleDateFormat
import java.util.*

class StudentRepository {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    // ✅ FETCH COURSES
    fun getCourses(callback: (List<Course>) -> Unit) {

        val uid = auth.currentUser?.uid

        if (uid == null) {
            Log.d("DEBUG", "UID is null")
            callback(emptyList())
            return
        }

        db.collection("enrollments")
            .whereEqualTo("studentId", uid)
            .get()
            .addOnSuccessListener { enrollments ->

                val courseIds = enrollments.mapNotNull {
                    it.getString("courseId")
                }

                if (courseIds.isEmpty()) {
                    callback(emptyList())
                    return@addOnSuccessListener
                }

                db.collection("courses")
                    .whereIn(FieldPath.documentId(), courseIds.take(10))
                    .get()
                    .addOnSuccessListener { docs ->

                        val courses = docs.map {
                            Course(
                                it.id,
                                it.getString("courseName") ?: "Unknown"
                            )
                        }

                        callback(courses)
                    }
                    .addOnFailureListener {
                        Log.e("DEBUG", "Course fetch failed: ${it.message}")
                        callback(emptyList())
                    }
            }
            .addOnFailureListener {
                Log.e("DEBUG", "Enrollment fetch failed: ${it.message}")
                callback(emptyList())
            }
    }

    // ✅ MARK ATTENDANCE (CLEAN)
    fun markAttendance(courseId: String, callback: (Boolean) -> Unit) {

        val uid = auth.currentUser?.uid

        if (uid == null || courseId.isEmpty()) {
            callback(false)
            return
        }

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        sdf.timeZone = TimeZone.getTimeZone("Asia/Kolkata")

        val date = sdf.format(Date())

        val data = hashMapOf(
            "studentId" to uid,
            "courseId" to courseId,
            "date" to date,
            "status" to "Present"
        )

        db.collection("attendance")
            .add(data)
            .addOnSuccessListener {
                Log.d("ATTENDANCE", "Saved successfully")
                callback(true)
            }
            .addOnFailureListener {
                Log.e("ATTENDANCE", "Error: ${it.message}")
                callback(false)
            }
    }
}