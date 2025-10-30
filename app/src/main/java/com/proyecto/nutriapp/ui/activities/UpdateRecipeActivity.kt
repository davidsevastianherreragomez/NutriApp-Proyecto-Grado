package com.proyecto.nutriapp.ui.activities

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import com.bumptech.glide.Glide
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.proyecto.nutriapp.R
import com.proyecto.nutriapp.core.BaseActivity
import com.proyecto.nutriapp.databinding.ActivityUpdateRecipeBinding
import com.proyecto.nutriapp.models.Receta
import java.util.*

class UpdateRecipeActivity : BaseActivity() {

    private lateinit var binding: ActivityUpdateRecipeBinding
    private var recetaId: String? = null
    private var selectedImageUri: Uri? = null
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUpdateRecipeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.hide()

        recetaId = intent.getStringExtra("recetaId")

        if (recetaId != null) {
            cargarReceta(recetaId!!)
        }

        binding.imageViewReceta.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK)
            intent.type = "image/*"
            startActivityForResult(intent, 101)
        }

        binding.buttonActualizar.setOnClickListener {
            if (validarCampos()) {
                if (selectedImageUri != null) {
                    subirImagenYActualizar()
                } else {
                    actualizarReceta(null)
                }
            }
        }
    }

    /** 📄 Cargar la receta existente desde Firestore */
    private fun cargarReceta(id: String) {
        showProgressDialog()
        db.collection("recetas").document(id)
            .get()
            .addOnSuccessListener { doc ->
                hideProgressDialog()
                val receta = doc.toObject(Receta::class.java)
                receta?.let {
                    binding.editTextNombre.setText(it.nombre)
                    binding.editTextDescripcion.setText(it.descripcion)
                    binding.editTextIngredientes.setText(it.ingredientes)
                    Glide.with(this)
                        .load(it.imagenUrl)
                        .placeholder(R.drawable.ic_food)
                        .into(binding.imageViewReceta)
                }
            }
            .addOnFailureListener {
                hideProgressDialog()
                Toast.makeText(this, "Error al cargar receta", Toast.LENGTH_SHORT).show()
            }
    }

    /** 📤 Subir nueva imagen si se cambió */
    private fun subirImagenYActualizar() {
        val fileRef = FirebaseStorage.getInstance().reference
            .child("recetas/${UUID.randomUUID()}.jpg")

        selectedImageUri?.let { uri ->
            showProgressDialog()
            val uploadTask = fileRef.putFile(uri)
            uploadTask.addOnSuccessListener {
                fileRef.downloadUrl.addOnSuccessListener { uriDescargada ->
                    actualizarReceta(uriDescargada.toString())
                }
            }.addOnFailureListener {
                hideProgressDialog()
                Toast.makeText(this, "Error al subir imagen", Toast.LENGTH_SHORT).show()
            }
        }
    }

    /** 🔄 Actualizar los campos en Firestore */
    private fun actualizarReceta(nuevaImagenUrl: String?) {
        val id = recetaId ?: return

        val datosActualizados = hashMapOf<String, Any>(
            "nombre" to binding.editTextNombre.text.toString(),
            "descripcion" to binding.editTextDescripcion.text.toString(),
            "ingredientes" to binding.editTextIngredientes.text.toString()
        )

        if (!nuevaImagenUrl.isNullOrEmpty()) {
            datosActualizados["imagenUrl"] = nuevaImagenUrl
        }

        db.collection("recetas").document(id)
            .update(datosActualizados)
            .addOnSuccessListener {
                hideProgressDialog()
                Toast.makeText(this, "Receta actualizada correctamente", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener {
                hideProgressDialog()
                Toast.makeText(this, "Error al actualizar: ${it.message}", Toast.LENGTH_SHORT).show()
            }
    }

    /** 📷 Selección de imagen */
    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 101 && resultCode == Activity.RESULT_OK) {
            selectedImageUri = data?.data
            binding.imageViewReceta.setImageURI(selectedImageUri)
        }
    }

    /** ✅ Validación básica */
    private fun validarCampos(): Boolean {
        return when {
            binding.editTextNombre.text.isNullOrEmpty() -> {
                binding.editTextNombre.error = "Ingrese un nombre"
                false
            }
            binding.editTextDescripcion.text.isNullOrEmpty() -> {
                binding.editTextDescripcion.error = "Ingrese una descripción"
                false
            }
            binding.editTextIngredientes.text.isNullOrEmpty() -> {
                binding.editTextIngredientes.error = "Ingrese los ingredientes"
                false
            }
            else -> true
        }
    }
}
