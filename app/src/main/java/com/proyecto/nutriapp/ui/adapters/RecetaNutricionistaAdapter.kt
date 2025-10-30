package com.proyecto.nutriapp.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.proyecto.nutriapp.R
import com.proyecto.nutriapp.models.Receta

class RecetaNutricionistaAdapter(
    private val recetas: List<Receta>,
    private val onItemClick: (Receta) -> Unit
) : RecyclerView.Adapter<RecetaNutricionistaAdapter.RecetaViewHolder>() {

    inner class RecetaViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imagen: ImageView = view.findViewById(R.id.ivRecetaNutricionista)
        val nombre: TextView = view.findViewById(R.id.tvNombreRecetaNutricionista)
        val descripcion: TextView = view.findViewById(R.id.tvDescripcionRecetaNutricionista)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecetaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_receta_nutricionista, parent, false)
        return RecetaViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecetaViewHolder, position: Int) {
        val receta = recetas[position]
        holder.nombre.text = receta.nombre ?: "Receta sin nombre"
        holder.descripcion.text = receta.descripcion ?: "Sin descripción"

        Glide.with(holder.itemView.context)
            .load(receta.imagenUrl)
            .placeholder(R.drawable.ic_food)
            .error(R.drawable.ic_food)
            .into(holder.imagen)

        holder.itemView.setOnClickListener { onItemClick(receta) }
    }

    override fun getItemCount() = recetas.size
}
