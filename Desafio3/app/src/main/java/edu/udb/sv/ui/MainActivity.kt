package edu.udb.sv.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import edu.udb.sv.adapter.ResourceAdapter
import edu.udb.sv.databinding.ActivityMainBinding
import edu.udb.sv.model.Resource
import edu.udb.sv.viewmodel.ResourceViewModel
import java.io.Serializable

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: ResourceAdapter
    private val viewModel: ResourceViewModel by viewModels()
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        setupUI()
        setupObservers()
        loadResources()
    }

    private fun setupUI() {
        adapter = ResourceAdapter(
            onItemClick = { resource ->
                showResourceDetails(resource)
            },
            onEditClick = { resource ->
                editResource(resource)
            },
            onDeleteClick = { resource ->
                deleteResource(resource)
            },
            onViewResourceClick = { resource ->
                viewResource(resource)
            }
        )

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
        }

        binding.btnAddResource.setOnClickListener {
            showAddResourceDialog()
        }

        binding.btnLogout.setOnClickListener {
            logout()
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                s?.let {
                    if (it.isEmpty()) loadResources()
                    else searchResources(it.toString())
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        // Hacer click en toda el área de búsqueda
        binding.searchContainer.setOnClickListener {
            binding.etSearch.requestFocus()
            // Mostrar teclado
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(binding.etSearch, InputMethodManager.SHOW_IMPLICIT)
        }
    }

    private fun editResource(resource: Resource) {
        val intent = Intent(this, AddEditResourceActivity::class.java).apply {
            putExtra("resource", resource as Serializable)
            putExtra("isEditing", true)
        }
        startActivity(intent)
    }

    private fun deleteResource(resource: Resource) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar Recurso")
            .setMessage("¿Estás seguro de que quieres eliminar '${resource.titulo}'?")
            .setPositiveButton("Eliminar") { dialog, which ->
                resource.id?.let { id ->
                    viewModel.deleteResource(id)
                    Toast.makeText(this, "Recurso eliminado", Toast.LENGTH_SHORT).show()
                } ?: run {
                    Toast.makeText(this, "Error: ID del recurso no válido", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun viewResource(resource: Resource) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(resource.enlace))
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "No se puede abrir el enlace: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showAddResourceDialog() {
        val intent = Intent(this, AddEditResourceActivity::class.java).apply {
            putExtra("isEditing", false)
        }
        startActivity(intent)
    }

    private fun setupObservers() {
        viewModel.resources.observe(this) { resources ->
            adapter.submitList(resources)
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.message.observe(this) { message ->
            if (message.isNotEmpty()) {
                Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadResources() {
        viewModel.loadResources()
    }

    private fun searchResources(query: String) {
        viewModel.searchResources(query)
    }

    private fun showResourceDetails(resource: Resource) {
        AlertDialog.Builder(this)
            .setTitle(resource.titulo)
            .setMessage("${resource.descripcion}\n\nTipo: ${resource.tipo}")
            .setPositiveButton("Abrir Recurso") { dialog, which ->
                viewResource(resource)
            }
            .setNegativeButton("Cerrar", null)
            .show()
    }

    private fun logout() {
        auth.signOut()
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    override fun dispatchTouchEvent(ev: android.view.MotionEvent): Boolean {
        if (currentFocus != null) {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(currentFocus!!.windowToken, 0)
        }
        return super.dispatchTouchEvent(ev)
    }
}