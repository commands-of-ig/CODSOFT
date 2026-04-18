package eu.tutorials.myuniattendancetracker.ui.theme.auth

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import android.content.Intent
import eu.tutorials.myuniattendancetracker.R
import eu.tutorials.myuniattendancetracker.viewmodel.AuthViewModel

class RegisterActivity : AppCompatActivity() {

    private lateinit var viewModel: AuthViewModel

    private lateinit var nameEt: EditText
    private lateinit var emailEt: EditText
    private lateinit var passwordEt: EditText
    private lateinit var roleSpinner: Spinner
    private lateinit var registerBtn: Button
    private lateinit var roleContainer: LinearLayout
    private lateinit var goToLogin: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        // ViewModel
        viewModel = AuthViewModel()

        // Bind UI
        nameEt = findViewById(R.id.nameEt)
        emailEt = findViewById(R.id.emailEt)
        passwordEt = findViewById(R.id.passwordEt)
        roleSpinner = findViewById(R.id.roleSpinner)
        registerBtn = findViewById(R.id.registerBtn)
        roleContainer = findViewById(R.id.roleContainer)
        goToLogin = findViewById(R.id.goToLogin)

        // Spinner setup
        val roles = arrayOf("student", "instructor")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, roles)
        roleSpinner.adapter = adapter

        // 🎨 Role color change (ONLY spinner section)
        roleSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {

            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {

                val selectedRole = parent?.getItemAtPosition(position).toString()

                if (selectedRole == "student") {
                    roleContainer.setBackgroundColor(Color.parseColor("#C8E6C9"))
                } else {
                    roleContainer.setBackgroundColor(Color.parseColor("#FFCDD2"))
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // 🔁 Go to Login
        goToLogin.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }

        // Register button
        registerBtn.setOnClickListener {

            val name = nameEt.text.toString().trim()
            val email = emailEt.text.toString().trim()
            val password = passwordEt.text.toString().trim()
            val role = roleSpinner.selectedItem.toString()

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password.length < 6) {
                Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.register(name, email, password, role) { success, error ->

                if (success) {
                    Toast.makeText(this, "Registered Successfully", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, error ?: "Registration Failed", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}