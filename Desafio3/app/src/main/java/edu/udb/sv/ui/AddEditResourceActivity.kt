package edu.udb.sv.ui

import android.app.AlertDialog
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputLayout
import edu.udb.sv.databinding.ActivityAddEditResourceBinding
import edu.udb.sv.model.Resource
import edu.udb.sv.viewmodel.ResourceViewModel

class AddEditResourceActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddEditResourceBinding
    private val viewModel: ResourceViewModel by viewModels()
    private var isEditing = false
    private var currentResource: Resource? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddEditResourceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        isEditing = intent.getBooleanExtra("isEditing", false)
        currentResource = intent.getSerializableExtra("resource") as? Resource

        setupUI()
        setupObservers()

        if (isEditing) {
            loadResourceData()
        }
    }

    private fun setupUI() {
        if (isEditing) {
            binding.tvTitle.text = "Editar Recurso"
        } else {
            binding.tvTitle.text = "Agregar Recurso"
        }

        binding.btnSave.setOnClickListener {
            if (validateForm()) {
                showSaveConfirmation()
            }
        }

        binding.btnCancel.setOnClickListener {
            showCancelConfirmation()
        }
    }

    private fun setupObservers() {
        viewModel.message.observe(this) { message ->
            if (message.isNotEmpty()) {
                if (message.contains("éxito") || message.contains("correctamente")) {
                    showSuccessAlert(message)
                } else {
                    showErrorAlert(message)
                }
            }
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) android.view.View.VISIBLE else android.view.View.GONE
            binding.btnSave.isEnabled = !isLoading
            binding.btnCancel.isEnabled = !isLoading
        }
    }

    private fun loadResourceData() {
        currentResource?.let { resource ->
            binding.etTitle.setText(resource.titulo)
            binding.etDescription.setText(resource.descripcion)
            binding.etType.setText(resource.tipo)
            binding.etImageUrl.setText(resource.imagen)
            binding.etLink.setText(resource.enlace)
        }
    }

    private fun validateForm(): Boolean {
        val title = binding.etTitle.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        val type = binding.etType.text.toString().trim()
        val imageUrl = binding.etImageUrl.text.toString().trim()
        val link = binding.etLink.text.toString().trim()

        clearFieldErrors()

        var isValid = true

        if (title.isEmpty()) {
            showFieldError(binding.tilTitle, "El título es requerido")
            isValid = false
        } else if (title.length < 3) {
            showFieldError(binding.tilTitle, "El título debe tener al menos 3 caracteres")
            isValid = false
        }

        if (description.isEmpty()) {
            showFieldError(binding.tilDescription, "La descripción es requerida")
            isValid = false
        } else if (description.length < 10) {
            showFieldError(binding.tilDescription, "La descripción debe tener al menos 10 caracteres")
            isValid = false
        }

        if (type.isEmpty()) {
            showFieldError(binding.tilType, "El tipo es requerido")
            isValid = false
        }

        if (imageUrl.isEmpty()) {
            showFieldError(binding.tilImageUrl, "La URL de la imagen es requerida")
            isValid = false
        } else if (!isValidUrl(imageUrl)) {
            showFieldError(binding.tilImageUrl, "Ingresa una URL válida para la imagen")
            isValid = false
        }

        if (link.isEmpty()) {
            showFieldError(binding.tilLink, "El enlace del recurso es requerido")
            isValid = false
        } else if (!isValidUrl(link)) {
            showFieldError(binding.tilLink, "Ingresa una URL válida para el recurso")
            isValid = false
        }

        return isValid
    }

    private fun isValidUrl(url: String): Boolean {
        return url.startsWith("http://") || url.startsWith("https://")
    }

    private fun saveResource() {
        val title = binding.etTitle.text.toString().trim()
        val description = binding.etDescription.text.toString().trim()
        val type = binding.etType.text.toString().trim()
        val imageUrl = binding.etImageUrl.text.toString().trim()
        val link = binding.etLink.text.toString().trim()

        if (isEditing) {
            currentResource?.let { resource ->
                val updatedResource = resource.copy(
                    titulo = title,
                    descripcion = description,
                    tipo = type,
                    imagen = imageUrl,
                    enlace = link
                )
                resource.id?.let { id ->
                    viewModel.updateResource(id, updatedResource)
                }
            }
        } else {
            val newResource = Resource(
                titulo = title,
                descripcion = description,
                tipo = type,
                imagen = imageUrl,
                enlace = link
            )
            viewModel.createResource(newResource)
        }
    }

    private fun showFieldError(textInputLayout: TextInputLayout, message: String) {
        textInputLayout.error = message
    }

    private fun clearFieldErrors() {
        binding.tilTitle.error = null
        binding.tilDescription.error = null
        binding.tilType.error = null
        binding.tilImageUrl.error = null
        binding.tilLink.error = null
    }

    private fun showSaveConfirmation() {
        AlertDialog.Builder(this)
            .setTitle(if (isEditing) "Confirmar Edición" else "Confirmar Guardado")
            .setMessage("¿Estás seguro de que quieres ${if (isEditing) "editar" else "agregar"} este recurso?")
            .setPositiveButton("Sí, Guardar") { dialog, which ->
                saveResource()
            }
            .setNegativeButton("Cancelar", null)
            .setIcon(android.R.drawable.ic_dialog_info)
            .show()
    }

    private fun showCancelConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Confirmar Cancelación")
            .setMessage("¿Estás seguro de que quieres cancelar? Los cambios no guardados se perderán.")
            .setPositiveButton("Sí, Cancelar") { dialog, which ->
                finish()
            }
            .setNegativeButton("Continuar Editando", null)
            .setIcon(android.R.drawable.ic_dialog_alert)
            .show()
    }

    private fun showSuccessAlert(message: String) {
        AlertDialog.Builder(this)
            .setTitle("¡Éxito!")
            .setMessage(message)
            .setPositiveButton("Aceptar") { dialog, which ->
                finish()
            }
            .setIcon(android.R.drawable.ic_dialog_info)
            .setCancelable(false)
            .show()
    }

    private fun showErrorAlert(message: String) {
        AlertDialog.Builder(this)
            .setTitle("Error")
            .setMessage(message)
            .setPositiveButton("Aceptar", null)
            .setIcon(android.R.drawable.ic_dialog_alert)
            .show()
    }
}