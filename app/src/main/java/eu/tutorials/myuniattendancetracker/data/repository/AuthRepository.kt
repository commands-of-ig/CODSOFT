package eu.tutorials.myuniattendancetracker.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AuthRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    fun registerUser(
        name: String,
        email: String,
        password: String,
        role: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {

                    val userId = auth.currentUser!!.uid

                    val userMap = hashMapOf(
                        "name" to name,
                        "email" to email,
                        "role" to role
                    )

                    db.collection("users").document(userId)
                        .set(userMap)
                        .addOnSuccessListener {
                            onResult(true, null)
                        }
                        .addOnFailureListener {
                            onResult(false, it.message)
                        }

                } else {
                    onResult(false, task.exception?.message)
                }
            }
    }

    fun loginUser(
        email: String,
        password: String,
        onResult: (Boolean, String?, String?) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->

                if (task.isSuccessful) {

                    val userId = auth.currentUser!!.uid

                    db.collection("users").document(userId)
                        .get()
                        .addOnSuccessListener { doc ->
                            val role = doc.getString("role")
                            onResult(true, role, null)
                        }
                        .addOnFailureListener {
                            onResult(false, null, it.message)
                        }

                } else {
                    onResult(false, null, task.exception?.message)
                }
            }
    }
}