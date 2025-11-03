package edu.udb.sv.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.textfield.TextInputLayout
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import edu.udb.sv.R
import edu.udb.sv.databinding.ActivityRegisterBinding
import edu.udb.sv.utils.Validators

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        setupClickListeners()
        setupPasswordToggles()
    }

    private fun setupClickListeners() {
        binding.btnRegister.setOnClickListener {
            registerUser()
        }

        binding.tvLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun setupPasswordToggles() {
        setupPasswordToggle(binding.passwordInputLayout, binding.etPassword)
        setupPasswordToggle(binding.confirmPasswordInputLayout, binding.etConfirmPassword)
    }

    private fun setupPasswordToggle(textInputLayout: TextInputLayout, editText: com.google.android.material.textfield.TextInputEditText) {
        textInputLayout.setEndIconOnClickListener {
            val isPasswordVisible = editText.transformationMethod == null
            if (isPasswordVisible) {
                editText.transformationMethod = android.text.method.PasswordTransformationMethod.getInstance()
                textInputLayout.endIconDrawable = ContextCompat.getDrawable(this, com.google.android.material.R.drawable.design_ic_visibility_off)
            } else {
                editText.transformationMethod = null
                textInputLayout.endIconDrawable = ContextCompat.getDrawable(this, com.google.android.material.R.drawable.design_ic_visibility)
            }
            editText.setSelection(editText.text?.length ?: 0)
        }

        editText.transformationMethod = android.text.method.PasswordTransformationMethod.getInstance()
        textInputLayout.endIconDrawable = ContextCompat.getDrawable(this, com.google.android.material.R.drawable.design_ic_visibility_off)
    }

    private fun registerUser() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString().trim()
        val confirmPassword = binding.etConfirmPassword.text.toString().trim()

        clearFieldErrors()

        if (!validateForm(email, password, confirmPassword)) {
            return
        }

        showProgress(true)

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                showProgress(false)
                if (task.isSuccessful) {
                    showSuccess("¡Cuenta creada exitosamente!")
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                } else {
                    handleRegistrationError(task.exception)
                }
            }
    }

    private fun validateForm(email: String, password: String, confirmPassword: String): Boolean {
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
        } else if (!Validators.isValidPassword(password)) {
            showFieldError(binding.passwordInputLayout, getString(R.string.password_requirements))
            isValid = false
        }

        if (confirmPassword.isEmpty()) {
            showFieldError(binding.confirmPasswordInputLayout, "Confirma tu contraseña")
            isValid = false
        } else if (password != confirmPassword) {
            showFieldError(binding.confirmPasswordInputLayout, "Las contraseñas no coinciden")
            isValid = false
        }

        return isValid
    }

    private fun handleRegistrationError(exception: Exception?) {
        when (exception) {
            is FirebaseAuthUserCollisionException -> {
                showError("El email ya está registrado. ¿Quieres iniciar sesión?")
                showFieldError(binding.emailInputLayout, "Email ya registrado")
            }
            is FirebaseAuthWeakPasswordException -> {
                showError("La contraseña es muy débil. " + getString(R.string.password_requirements))
                showFieldError(binding.passwordInputLayout, "Contraseña muy débil")
            }
            is FirebaseAuthInvalidCredentialsException -> {
                showError("El formato del email no es válido")
                showFieldError(binding.emailInputLayout, "Email inválido")
            }
            else -> {
                val errorMessage = when {
                    exception?.message?.contains("network", ignoreCase = true) == true ->
                        "Error de conexión. Verifica tu internet."
                    exception?.message?.contains("connection", ignoreCase = true) == true ->
                        "Sin conexión a internet."
                    else ->
                        "Error al registrar: ${exception?.message ?: "Intenta nuevamente"}"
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
        binding.confirmPasswordInputLayout.error = null
    }

    private fun showProgress(show: Boolean) {
        binding.progressBar.visibility = if (show) android.view.View.VISIBLE else android.view.View.GONE
        binding.btnRegister.isEnabled = !show
        if (show) {
            binding.btnRegister.text = "Creando cuenta..."
        } else {
            binding.btnRegister.text = getString(R.string.register)
        }
    }

    private fun showSuccess(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }
}