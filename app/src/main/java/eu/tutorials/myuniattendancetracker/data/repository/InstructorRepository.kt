package eu.tutorials.myuniattendancetracker.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class InstructorRepository {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    fun createCourse(name: String, callback: (Boolean) -> Unit) {

        val uid = auth.currentUser?.uid ?: return

        val doc = db.collection("courses").document()

        val course = hashMapOf(
            "courseId" to doc.id,
            "courseName" to name,
            "instructorId" to uid,
            "students" to listOf<String>()
        )

        doc.set(course)
            .addOnSuccessListener { callback(true) }
            .addOnFailureListener { callback(false) }
    }

    fun addStudent(courseId: String, studentId: String) {

        db.collection("courses")
            .document(courseId)
            .update("students", FieldValue.arrayUnion(studentId))
    }
}