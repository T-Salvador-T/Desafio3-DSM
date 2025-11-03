package edu.udb.sv.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import edu.udb.sv.R
import edu.udb.sv.databinding.ActivityLoginBinding
import edu.udb.sv.utils.Validators

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        setupClickListeners()
        checkCurrentUser()
        setupPasswordToggle()
    }

    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener {
            loginUser()
        }

        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun setupPasswordToggle() {
        binding.passwordInputLayout.setEndIconOnClickListener {
            val isPasswordVisible = binding.etPassword.transformationMethod == null
            if (isPasswordVisible) {
                binding.etPassword.transformationMethod = android.text.method.PasswordTransformationMethod.getInstance()
                binding.passwordInputLayout.endIconDrawable = ContextCompat.getDrawable(this, com.google.android.material.R.drawable.design_ic_visibility_off)
            } else {
                binding.etPassword.transformationMethod = null
                binding.passwordInputLayout.endIconDrawable = ContextCompat.getDrawable(this, com.google.android.material.R.drawable.design_ic_visibility)
            }
            binding.etPassword.setSelection(binding.etPassword.text?.length ?: 0)
        }

        binding.passwordInputLayout.endIconDrawable = ContextCompat.getDrawable(this, com.google.android.material.R.drawable.design_ic_visibility_off)
    }

    private fun checkCurrentUser() {
        if (auth.currentUser != null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }

    private fun loginUser() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        clearFieldErrors()

        if (!validateForm(email, password)) {
            return
        }

        showProgress(true)

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                showProgress(false)
                if (task.isSuccessful) {
                    showSuccess("¡Bienvenido!")
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                } else {
                    handleLoginError(task.exception)
                }
            }
    }

    private fun validateForm(email: String, password: String): Boolean {
        var isValid = true

        if (email.isEmpty()) {
            showFieldError(binding.emailInputLayout, "El email es requerido")
            isValid = false
        } else if (!Validators.isValidEmail(email)) {
            showFieldError(binding.emailInputLayout, "Por favor, ingresa un email válido")
            isValid = false
        }

        if (password.isEmpty()) {
            showFieldError(binding.passwordInputLayout, "La contraseña es requerida")
            isValid = false
        } else if (password.length < 6) {
            showFieldError(binding.passwordInputLayout, "La contraseña debe tener al menos 6 caracteres")
            isValid = false
        }

        return isValid
    }

    private fun handleLoginError(exception: Exception?) {
        when (exception) {
            is FirebaseAuthInvalidUserException -> {
                showError("El usuario no existe. Verifica tu email o regístrate.")
                showFieldError(binding.emailInputLayout, "Usuario no encontrado")
            }
            is FirebaseAuthInvalidCredentialsException -> {
                showError("Contraseña incorrecta. Intenta nuevamente.")
                showFieldError(binding.passwordInputLayout, "Contraseña incorrecta")
            }
            else -> {
                val errorMessage = when {
                    exception?.message?.contains("network", ignoreCase = true) == true ->
                        "Error de conexión. Verifica tu internet."
                    exception?.message?.contains("connection", ignoreCase = true) == true ->
                        "Sin conexión a internet."
                    else ->
                        "Error al iniciar sesión: ${exception?.message ?: "Intenta nuevamente"}"
                }
                showError(errorMessage)
            }
        }
    }

    private fun showFieldError(textInputLayout: TextInputLayout, message: String) {
        textInputLayout.error = message
    }

    private fun clearFieldErrors() {
        binding.emailInputLayout.error = null
        binding.passwordInputLayout.error = null
    }

    private fun showProgress(show: Boolean) {
        binding.btnLogin.isEnabled = !show
        if (show) {
            binding.btnLogin.text = "Cargando..."
        } else {
            binding.btnLogin.text = getString(R.string.login)
        }
    }

    private fun showSuccess(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}