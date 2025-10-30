package com.proyecto.nutriapp.ui.activities

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.firestore.FirebaseFirestore
import com.proyecto.nutriapp.core.BaseActivity
import com.proyecto.nutriapp.databinding.ActivitySendMessageBinding
import com.proyecto.nutriapp.models.PacienteMensaje

class SendMessageActivity : BaseActivity() {

    private lateinit var binding: ActivitySendMessageBinding

    private val firestore = FirebaseFirestore.getInstance()
    private val database = FirebaseDatabase.getInstance().getReference("mensajes")

    private val pacientes = mutableListOf<PacienteMensaje>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySendMessageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        cargarPacientes()

        binding.btnEnviarMensaje.setOnClickListener {
            enviarMensaje()
        }
    }

    private fun cargarPacientes() {
        showProgressDialog()

        firestore.collection("users")
            .get()
            .addOnSuccessListener { result ->
                pacientes.clear()

                for (doc in result.documents) {
                    val email = doc.getString("email") ?: ""
                    val nombre = doc.getString("firstname") ?: ""
                    val apellido = doc.getString("lastname") ?: ""

                    if (email != "nutricionista@nutriapp.com") {
                        pacientes.add(
                            PacienteMensaje(
                                uid = doc.id,
                                nombreCompleto = "$nombre $apellido",
                                email = email
                            )
                        )
                    }
                }

                val nombres = pacientes.map {
                    "${it.nombreCompleto} - ${it.email}"
                }

                val adapter = ArrayAdapter(
                    this,
                    android.R.layout.simple_spinner_dropdown_item,
                    nombres
                )

                binding.spinnerUsuarios.adapter = adapter
                hideProgressDialog()
            }
            .addOnFailureListener { e ->
                hideProgressDialog()
                Toast.makeText(this, "Error al cargar usuarios: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun enviarMensaje() {
        if (pacientes.isEmpty()) {
            Toast.makeText(this, "No hay pacientes registrados", Toast.LENGTH_SHORT).show()
            return
        }

        val pacienteSeleccionado = pacientes[binding.spinnerUsuarios.selectedItemPosition]
        val titulo = binding.etTituloMensaje.text.toString().trim()
        val mensaje = binding.etMensaje.text.toString().trim()

        if (titulo.isEmpty() || mensaje.isEmpty()) {
            Toast.makeText(this, "Completa el título y el mensaje", Toast.LENGTH_SHORT).show()
            return
        }

        showProgressDialog()

        val mensajeId = database.child(pacienteSeleccionado.uid).push().key

        if (mensajeId == null) {
            hideProgressDialog()
            Toast.makeText(this, "Error al crear mensaje", Toast.LENGTH_SHORT).show()
            return
        }

        val data = mapOf(
            "titulo" to titulo,
            "mensaje" to mensaje,
            "fecha" to System.currentTimeMillis(),
            "leido" to false
        )

        database.child(pacienteSeleccionado.uid).child(mensajeId)
            .setValue(data)
            .addOnSuccessListener {
                hideProgressDialog()
                Toast.makeText(this, "Mensaje enviado correctamente", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                hideProgressDialog()
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}