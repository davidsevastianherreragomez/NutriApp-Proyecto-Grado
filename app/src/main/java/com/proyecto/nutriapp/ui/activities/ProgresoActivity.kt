package com.proyecto.nutriapp.ui.activities

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import com.google.firebase.firestore.FirebaseFirestore
import com.proyecto.nutriapp.core.BaseActivity
import com.proyecto.nutriapp.databinding.ActivityProgresoBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class ProgresoActivity : BaseActivity() {

    private lateinit var binding: ActivityProgresoBinding
    private val fechas = mutableListOf<String>()
    private lateinit var adapter: ArrayAdapter<String>

    private var metaCaloriasDia = 2000.0
    private var metaProteinasDia = 50.0
    private var semanaOffset = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProgresoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Usamos un layout de item más limpio para la lista
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, fechas)
        binding.listViewFechas.adapter = adapter

        cargarProgresoDeHoy()
        cargarHistorialFechas()

        // Cargamos datos del usuario y luego la estadística
        cargarDatosUsuario {
            cargarEstadisticaSemanal()
        }

        binding.listViewFechas.setOnItemClickListener { _, _, position, _ ->
            cargarProgresoPorFecha(fechas[position])
        }

        binding.btnSemanaAnterior.setOnClickListener {
            semanaOffset--
            cargarEstadisticaSemanal()
        }

        binding.btnSemanaSiguiente.setOnClickListener {
            if (semanaOffset < 0) {
                semanaOffset++
                cargarEstadisticaSemanal()
            } else {
                Toast.makeText(this, "Ya estás en la semana actual", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun cargarProgresoDeHoy() {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val fechaHoy = sdf.format(Date())
        // El XML ahora tiene un formato más descriptivo
        binding.txtFechaSeleccionada.text = "Hoy: $fechaHoy"
        cargarProgresoPorFecha(fechaHoy)
    }

    private fun cargarDatosUsuario(onComplete: () -> Unit) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        FirebaseFirestore.getInstance().collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                val peso = doc.getDouble("peso") ?: 0.0
                val enfermedades = doc.get("enfermedades") as? List<String> ?: emptyList()

                metaProteinasDia = if (peso > 0) peso * 0.8 else 50.0
                metaCaloriasDia = calcularMetaCalorias(enfermedades)
                onComplete()
            }
            .addOnFailureListener {
                onComplete()
            }
    }

    private fun calcularMetaCalorias(enfermedades: List<String>): Double {
        return when {
            enfermedades.contains("Obesidad") -> 1600.0
            enfermedades.contains("Diabetes") -> 1800.0
            enfermedades.contains("Oncologicos") -> 2200.0
            else -> 2000.0
        }
    }

    private fun cargarHistorialFechas() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        FirebaseDatabase.getInstance().getReference("consumo_diario").child(uid)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    fechas.clear()
                    for (fechaSnap in snapshot.children) {
                        fechaSnap.key?.let { fechas.add(it) }
                    }
                    fechas.sortDescending()
                    adapter.notifyDataSetChanged()
                }
                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private fun cargarProgresoPorFecha(fecha: String) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        showProgressDialog()

        FirebaseDatabase.getInstance().getReference("consumo_diario").child(uid).child(fecha)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    hideProgressDialog()
                    var totalCal = 0.0
                    var totalProt = 0.0
                    val detalle = StringBuilder()

                    for (recetaSnap in snapshot.children) {
                        val nombre = recetaSnap.child("nombreReceta").getValue(String::class.java) ?: "Receta"
                        val cal = recetaSnap.child("calorias").getValue(Double::class.java) ?: 0.0
                        val prot = recetaSnap.child("proteinas").getValue(Double::class.java) ?: 0.0

                        totalCal += cal
                        totalProt += prot
                        detalle.append("• $nombre\n  ${String.format("%.1f", cal)} kcal | ${String.format("%.1f", prot)}g prot.\n\n")
                    }

                    binding.txtFechaSeleccionada.text = "Mostrando: $fecha"

                    // Se muestra: "Consumido / Meta"
                    binding.txtCaloriasDia.text = "${totalCal.toInt()} / ${metaCaloriasDia.toInt()} kcal"
                    binding.txtProteinasDia.text = "${String.format("%.1f", totalProt)} / ${String.format("%.1f", metaProteinasDia)} g"

                    // Cambiar color si se excede la meta
                    if (totalCal > metaCaloriasDia) {
                        binding.txtCaloriasDia.setTextColor(android.graphics.Color.RED)
                    } else {
                        binding.txtCaloriasDia.setTextColor(android.graphics.Color.parseColor("#1A1C1E"))
                    }

                    binding.txtDetalleConsumo.text = if (detalle.isEmpty())
                        "No hay registros para esta fecha." else detalle.toString().trim()
                }
                override fun onCancelled(error: DatabaseError) { hideProgressDialog() }
            })
    }

    private fun cargarEstadisticaSemanal() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val formato = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val formatoCorto = SimpleDateFormat("dd MMM", Locale.getDefault())

        val cal = Calendar.getInstance().apply {
            add(Calendar.WEEK_OF_YEAR, semanaOffset)
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        }

        val fechasSemana = mutableListOf<String>()
        val etiquetasSemana = mutableListOf<String>()

        for (i in 0..6) {
            fechasSemana.add(formato.format(cal.time))
            etiquetasSemana.add(formatoCorto.format(cal.time))
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }

        binding.txtSemanaActual.text = "${etiquetasSemana.first()} - ${etiquetasSemana.last()}"

        FirebaseDatabase.getInstance().getReference("consumo_diario").child(uid)
            .addListenerForSingleValueEvent(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val datosSemana = mutableListOf<Pair<String, Pair<Double, Double>>>()
                    var calTotal = 0.0
                    var protTotal = 0.0

                    for (f in fechasSemana) {
                        var cDia = 0.0
                        var pDia = 0.0
                        snapshot.child(f).children.forEach {
                            cDia += it.child("calorias").getValue(Double::class.java) ?: 0.0
                            pDia += it.child("proteinas").getValue(Double::class.java) ?: 0.0
                        }
                        calTotal += cDia
                        protTotal += pDia
                        datosSemana.add(f to (cDia to pDia))
                    }

                    binding.txtResumenSemanal.text = "Total semanal:\n🔥 ${calTotal.toInt()} kcal\n💪 ${String.format("%.1f", protTotal)} g proteína"
                    dibujarGraficaSemanal(datosSemana)
                }
                override fun onCancelled(error: DatabaseError) {}
            })
    }

    private fun dibujarGraficaSemanal(datos: List<Pair<String, Pair<Double, Double>>>) {
        binding.layoutGraficaSemanal.removeAllViews()
        val diasLabels = listOf("Lun", "Mar", "Mie", "Jue", "Vie", "Sab", "Dom")

        val contenedorBarras = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.BOTTOM
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
        }

        datos.forEachIndexed { i, item ->
            contenedorBarras.addView(crearBarraVerticalDia(diasLabels[i], item.first, item.second.first, item.second.second))
        }

        binding.layoutGraficaSemanal.addView(contenedorBarras)

        // Leyenda simplificada para el nuevo diseño
        val leyenda = TextView(this).apply {
            text = "Rojo: Calorías | Azul: Proteínas"
            textSize = 10f
            setTextColor(Color.GRAY)
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 0)
        }
        binding.layoutGraficaSemanal.addView(leyenda)
    }

    private fun crearBarraVerticalDia(dia: String, fecha: String, cal: Double, prot: Double): LinearLayout {
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f)
        }

        // Calculamos alturas relativas (máximo 140dp para que quepa bien en la tarjeta)
        val hCal = ((cal / metaCaloriasDia).coerceAtMost(1.2) * 120).toInt().coerceAtLeast(4)
        val hProt = ((prot / metaProteinasDia).coerceAtMost(1.2) * 120).toInt().coerceAtLeast(4)

        val layoutBarras = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.BOTTOM
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, 140)
        }

        val bCal = View(this).apply {
            setBackgroundColor(Color.parseColor("#E53935"))
            layoutParams = LinearLayout.LayoutParams(12, hCal).apply { setMargins(2, 0, 2, 0) }
        }

        val bProt = View(this).apply {
            setBackgroundColor(Color.parseColor("#1976D2"))
            layoutParams = LinearLayout.LayoutParams(12, hProt).apply { setMargins(2, 0, 2, 0) }
        }

        layoutBarras.addView(bCal)
        layoutBarras.addView(bProt)

        val tvDia = TextView(this).apply {
            text = dia
            textSize = 10f
            setTextColor(Color.BLACK)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        col.addView(layoutBarras)
        col.addView(tvDia)
        return col
    }
}