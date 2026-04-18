package eu.tutorials.myuniattendancetracker.ui.theme.auth


import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import eu.tutorials.myuniattendancetracker.R
import eu.tutorials.myuniattendancetracker.ui.theme.Instructor.InstructorDashboardActivity
import eu.tutorials.myuniattendancetracker.ui.theme.Student.StudentDashboardActivity
import eu.tutorials.myuniattendancetracker.viewmodel.AuthViewModel


class LoginActivity : AppCompatActivity() {

    private lateinit var viewModel: AuthViewModel

    private lateinit var emailEt: EditText
    private lateinit var passwordEt: EditText
    private lateinit var loginBtn: Button
    private lateinit var goToRegister: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Initialize ViewModel
        viewModel = AuthViewModel()

        // Bind UI
        emailEt = findViewById(R.id.emailEt)
        passwordEt = findViewById(R.id.passwordEt)
        loginBtn = findViewById(R.id.loginBtn)
        goToRegister = findViewById(R.id.goToRegister)

        // Login Button
        loginBtn.setOnClickListener {

            val email = emailEt.text.toString().trim()
            val password = passwordEt.text.toString().trim()

            // Validation
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Fields cannot be empty", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password.length < 6) {
                Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Call ViewModel
            viewModel.login(email, password) { success, role, error ->

                if (success) {

                    Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show()

                    // Role-based navigation
                    if (role == "student") {
                        Toast.makeText(this, "Opening Student Dashboard", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, StudentDashboardActivity::class.java))
                    } else if (role == "instructor") {
                        startActivity(Intent(this, InstructorDashboardActivity::class.java))
                    } else {
                        Toast.makeText(this, "Role not found", Toast.LENGTH_SHORT).show()
                    }

                    finish()

                } else {
                    Toast.makeText(this, error ?: "Login Failed", Toast.LENGTH_SHORT).show()
                }
            }
        }

        // Go to Register Screen
        goToRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}