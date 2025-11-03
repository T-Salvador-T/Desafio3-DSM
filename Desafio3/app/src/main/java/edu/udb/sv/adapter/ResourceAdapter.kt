package edu.udb.sv.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import edu.udb.sv.databinding.ItemResourceBinding
import edu.udb.sv.model.Resource

class ResourceAdapter(
    private val onItemClick: (Resource) -> Unit,
    private val onEditClick: (Resource) -> Unit,
    private val onDeleteClick: (Resource) -> Unit,
    private val onViewResourceClick: (Resource) -> Unit  // Nuevo callback
) : ListAdapter<Resource, ResourceAdapter.ViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemResourceBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val resource = getItem(position)
        holder.bind(resource)
    }

    inner class ViewHolder(private val binding: ItemResourceBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(resource: Resource) {
            binding.tvTitle.text = resource.titulo
            binding.tvDescription.text = resource.descripcion
            binding.tvType.text = resource.tipo

            // Cargar imagen con Glide
            Glide.with(binding.root.context)
                .load(resource.imagen)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(binding.ivImage)

            // Click en toda la tarjeta
            binding.root.setOnClickListener {
                onItemClick(resource)
            }

            // Botón Ver Recurso
            binding.btnViewResource.setOnClickListener {
                onViewResourceClick(resource)
            }

            // Botón Editar
            binding.btnEdit.setOnClickListener {
                onEditClick(resource)
            }

            // Botón Eliminar
            binding.btnDelete.setOnClickListener {
                onDeleteClick(resource)
            }
        }
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Resource>() {
        override fun areItemsTheSame(oldItem: Resource, newItem: Resource): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Resource, newItem: Resource): Boolean {
            return oldItem == newItem
        }
    }
}