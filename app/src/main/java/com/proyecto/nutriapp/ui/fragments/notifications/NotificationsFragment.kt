package com.proyecto.nutriapp.ui.fragments.notifications

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.firebase.auth.FirebaseAuth
import com.proyecto.nutriapp.R
import com.proyecto.nutriapp.core.Constants
import com.proyecto.nutriapp.core.GlideLoader
import com.proyecto.nutriapp.firestore.FireStoreClass
import com.proyecto.nutriapp.models.User
import com.proyecto.nutriapp.ui.activities.LoginActivity
import com.proyecto.nutriapp.ui.activities.MensajesActivity
import com.proyecto.nutriapp.ui.activities.ProgresoActivity
import com.proyecto.nutriapp.ui.activities.UserProfileActivity
import com.proyecto.nutriapp.workers.ReminderWorker
import java.util.concurrent.TimeUnit

class NotificationsFragment : Fragment(), View.OnClickListener {

    private lateinit var ivUserPhoto: ImageView
    private lateinit var tvName: TextView
    private lateinit var tvGender: TextView
    private lateinit var tvEmail: TextView
    private lateinit var btnEditProfile: Button
    private lateinit var btnLogout: Button
    private lateinit var btnDeleteAccount: Button
    private lateinit var btnMensajesNutricionista: Button
    private lateinit var btnProgresoDiario: Button
    private lateinit var switchNotifications: SwitchMaterial

    private lateinit var mUserDetails: User

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_notifications, container, false)

        // Inicialización de componentes de perfil
        ivUserPhoto = view.findViewById(R.id.imageViewUserPhoto)
        tvName = view.findViewById(R.id.textViewName)
        tvGender = view.findViewById(R.id.textViewGender)
        tvEmail = view.findViewById(R.id.textViewEmail)

        // Inicialización de botones
        btnEditProfile = view.findViewById(R.id.buttonEditProfile)
        btnLogout = view.findViewById(R.id.buttonLogout)
        btnDeleteAccount = view.findViewById(R.id.buttonDeleteAccount)
        btnMensajesNutricionista = view.findViewById(R.id.buttonMensajesNutricionista)
        btnProgresoDiario = view.findViewById(R.id.buttonProgresoDiario)
        switchNotifications = view.findViewById(R.id.switchNotifications)

        // Asignación de Listeners
        btnEditProfile.setOnClickListener(this)
        btnLogout.setOnClickListener(this)
        btnDeleteAccount.setOnClickListener(this)
        btnMensajesNutricionista.setOnClickListener(this)
        btnProgresoDiario.setOnClickListener(this)

        configurarSwitchNotificaciones()

        // Obtener datos actualizados de Firestore
        FireStoreClass().getUserDetails(this)

        return view
    }

    private fun configurarSwitchNotificaciones() {
        val prefs = requireActivity().getSharedPreferences(
            "NutriAppGlobalPrefs",
            Context.MODE_PRIVATE
        )

        val isEnabled = prefs.getBoolean("notifications_enabled", true)
        switchNotifications.isChecked = isEnabled

        switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("notifications_enabled", isChecked).apply()

            if (isChecked) {
                enableHourlyReminders()
                Toast.makeText(requireContext(), "Recordatorios activados 💧", Toast.LENGTH_SHORT).show()
            } else {
                disableHourlyReminders()
                Toast.makeText(requireContext(), "Recordatorios desactivados 🚫", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun userDetailsSuccess(user: User) {
        mUserDetails = user

        // Carga de datos básicos en la UI
        if (isAdded) { // Verificación de seguridad para fragmentos
            GlideLoader(requireContext()).loadUserPicture(user.image, ivUserPhoto)
            tvName.text = "${user.firstname} ${user.lastname}"
            tvGender.text = user.gender
            tvEmail.text = user.email
        }
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.buttonEditProfile -> {
                val intent = Intent(requireActivity(), UserProfileActivity::class.java)
                intent.putExtra(Constants.ExtraUserDetails, mUserDetails)
                startActivity(intent)
            }

            R.id.buttonLogout -> {
                FirebaseAuth.getInstance().signOut()
                val intent = Intent(requireContext(), LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }

            R.id.buttonMensajesNutricionista -> {
                startActivity(Intent(requireActivity(), MensajesActivity::class.java))
            }

            R.id.buttonProgresoDiario -> {
                startActivity(Intent(requireActivity(), ProgresoActivity::class.java))
            }

            R.id.buttonDeleteAccount -> {
                androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle("Eliminar perfil")
                    .setMessage("¿Estás seguro de que deseas eliminar tu cuenta? Esta acción no se puede deshacer.")
                    .setPositiveButton("Eliminar") { _, _ -> deleteUserAccount() }
                    .setNegativeButton("Cancelar", null)
                    .show()
            }
        }
    }

    private fun enableHourlyReminders() {
        val workRequest = PeriodicWorkRequestBuilder<ReminderWorker>(3, TimeUnit.HOURS).build()
        WorkManager.getInstance(requireContext()).enqueueUniquePeriodicWork(
            "nutriapp_hourly_reminder",
            androidx.work.ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }

    private fun disableHourlyReminders() {
        WorkManager.getInstance(requireContext()).cancelUniqueWork("nutriapp_hourly_reminder")
    }

    private fun deleteUserAccount() {
        val user = FirebaseAuth.getInstance().currentUser
        user?.let { currentUser ->
            val userId = currentUser.uid
            val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()
            val storage = com.google.firebase.storage.FirebaseStorage.getInstance()

            firestore.collection("users").document(userId).get()
                .addOnSuccessListener { document ->
                    val imageUrl = document.getString("image")
                    firestore.collection("users").document(userId).delete()
                        .addOnSuccessListener {
                            if (!imageUrl.isNullOrEmpty()) {
                                val imageRef = storage.getReferenceFromUrl(imageUrl)
                                imageRef.delete()
                            }
                            currentUser.delete().addOnSuccessListener {
                                Toast.makeText(requireContext(), "Cuenta eliminada.", Toast.LENGTH_LONG).show()
                                FirebaseAuth.getInstance().signOut()
                                startActivity(Intent(requireContext(), LoginActivity::class.java))
                                requireActivity().finish()
                            }
                        }
                }
        }
    }
}