package com.proyecto.nutriapp.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.proyecto.nutriapp.R
import com.proyecto.nutriapp.models.MensajeNutricionista
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MensajesAdapter(
    private val mensajes: List<MensajeNutricionista>
) : RecyclerView.Adapter<MensajesAdapter.MensajeViewHolder>() {

    class MensajeViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val titulo: TextView = view.findViewById(R.id.tvTituloMensaje)
        val mensaje: TextView = view.findViewById(R.id.tvContenidoMensaje)
        val fecha: TextView = view.findViewById(R.id.tvFechaMensaje)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MensajeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_mensaje_nutricionista, parent, false)
        return MensajeViewHolder(view)
    }

    override fun onBindViewHolder(holder: MensajeViewHolder, position: Int) {
        val item = mensajes[position]

        holder.titulo.text = item.titulo ?: "Mensaje"
        holder.mensaje.text = item.mensaje ?: ""

        val fechaTexto = item.fecha?.let {
            SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(it))
        } ?: ""

        holder.fecha.text = fechaTexto
    }

    override fun getItemCount(): Int = mensajes.size
}