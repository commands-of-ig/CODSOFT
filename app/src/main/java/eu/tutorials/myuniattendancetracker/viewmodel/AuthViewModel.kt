package eu.tutorials.myuniattendancetracker.viewmodel



import androidx.lifecycle.ViewModel
import eu.tutorials.myuniattendancetracker.data.repository.AuthRepository

class AuthViewModel : ViewModel() {

    private val repo = AuthRepository()

    fun register(
        name: String,
        email: String,
        password: String,
        role: String,
        callback: (Boolean, String?) -> Unit
    ) {
        repo.registerUser(name, email, password, role, callback)
    }

    fun login(
        email: String,
        password: String,
        callback: (Boolean, String?, String?) -> Unit
    ) {
        repo.loginUser(email, password, callback)
    }
}