package edu.udb.sv.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.udb.sv.api.RetrofitClient
import edu.udb.sv.model.Resource
import kotlinx.coroutines.launch

class ResourceViewModel : ViewModel() {

    private val _resources = MutableLiveData<List<Resource>>()
    val resources: LiveData<List<Resource>> = _resources

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _message = MutableLiveData<String>()
    val message: LiveData<String> = _message

    private val apiService = RetrofitClient.instance

    fun loadResources() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val result = apiService.getResources()
                _resources.value = result
                _message.value = "Recursos cargados correctamente"
            } catch (e: Exception) {
                e.printStackTrace()
                _resources.value = emptyList()
                _message.value = "Error al cargar recursos: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun searchResources(query: String) {
        viewModelScope.launch {
            try {
                val allResources = apiService.getResources()
                val filtered = allResources.filter {
                    it.id?.contains(query, true) == true ||
                            it.titulo.contains(query, true) ||
                            it.tipo.contains(query, true)
                }
                _resources.value = filtered
                _message.value = "Búsqueda completada: ${filtered.size} resultados"
            } catch (e: Exception) {
                e.printStackTrace()
                _message.value = "Error en la búsqueda: ${e.message}"
            }
        }
    }

    fun deleteResource(resourceId: String) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                apiService.deleteResource(resourceId)
                loadResources()
                _message.value = "Recurso eliminado correctamente"
            } catch (e: Exception) {
                e.printStackTrace()
                _message.value = "Error al eliminar recurso: ${e.message}"
                _isLoading.value = false
            }
        }
    }
    fun createResource(resource: Resource) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                apiService.createResource(resource)
                loadResources()
                _message.value = "Recurso creado correctamente"
            } catch (e: Exception) {
                e.printStackTrace()
                _message.value = "Error al crear recurso: ${e.message}"
                _isLoading.value = false
            }
        }
    }

    fun updateResource(id: String, resource: Resource) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                apiService.updateResource(id, resource)
                loadResources()
                _message.value = "Recurso actualizado correctamente"
            } catch (e: Exception) {
                e.printStackTrace()
                _message.value = "Error al actualizar recurso: ${e.message}"
                _isLoading.value = false
            }
        }
    }
}