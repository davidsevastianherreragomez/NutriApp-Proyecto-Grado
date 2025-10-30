package com.proyecto.nutriapp.ui.fragments.recetas

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.navigation.findNavController
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.proyecto.nutriapp.R
import com.proyecto.nutriapp.models.Receta

class RecetasAdapter(
    private val listaRecetas: List<Receta>,
    private val origen: String
) : RecyclerView.Adapter<RecetasAdapter.RecetaViewHolder>() {

    class RecetaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgReceta: ImageView = itemView.findViewById(R.id.imgReceta)
        val txtNombre: TextView = itemView.findViewById(R.id.txtNombre)
        val txtDescripcion: TextView = itemView.findViewById(R.id.txtDescripcion)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecetaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_receta, parent, false)
        return RecetaViewHolder(view)
    }

    override fun onBindViewHolder(holder: RecetaViewHolder, position: Int) {
        val receta = listaRecetas[position]

        holder.txtNombre.text = receta.nombre
        holder.txtDescripcion.text = receta.descripcion

        Glide.with(holder.itemView.context)
            .load(receta.imagenUrl)
            .into(holder.imgReceta)

        holder.itemView.setOnClickListener {
            val categoriaReal = receta.categoria ?: origen

            val bundle = Bundle().apply {
                putString("nombre", receta.nombre)
                putString("descripcion", receta.descripcion)
                putString("ingredientes", receta.ingredientes)
                putString("imagenUrl", receta.imagenUrl)
                putString("idReceta", receta.id)
                putString("categoria", categoriaReal)
            }

            val navController = it.findNavController()

            when (origen) {
                "favoritos" -> {
                    navController.navigate(
                        R.id.action_dashboardFragment_to_detalleRecetaFragment,
                        bundle
                    )
                }

                else -> {
                    navController.navigate(
                        R.id.action_recetasFragment_to_detalleRecetaFragment,
                        bundle
                    )
                }
            }
        }
    }

    override fun getItemCount(): Int = listaRecetas.size
}