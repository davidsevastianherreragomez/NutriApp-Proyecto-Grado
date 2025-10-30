package com.proyecto.nutriapp.firestore

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import com.proyecto.nutriapp.core.Constants
import com.proyecto.nutriapp.core.BaseActivity
import com.proyecto.nutriapp.models.User
import com.proyecto.nutriapp.ui.activities.LoginActivity
import com.proyecto.nutriapp.ui.activities.RegisterActivity
import com.proyecto.nutriapp.ui.activities.SettingsActivity
import com.proyecto.nutriapp.ui.activities.UserProfileActivity

class   FireStoreClass {

    // Instancia principal de Firestore
    private val mFireStore = FirebaseFirestore.getInstance()

    /**
     * Registrar un nuevo usuario en Firestore
     */
    fun registerUser(activity: RegisterActivity, userInfo: User) {
        mFireStore.collection(Constants.USERS)
            .document(userInfo.id)
            .set(userInfo, SetOptions.merge())
            .addOnSuccessListener {
                activity.userRegistrationSuccess()
            }
            .addOnFailureListener { e ->
                activity.hideProgressDialog()
                Log.e(
                    activity.javaClass.simpleName,
                    "Error mientras registras al usuario.",
                    e
                )
            }
    }

    /**
     * Obtener el ID del usuario autenticado actualmente
     */
    fun getCurrentUserID(): String {
        val currentUser = FirebaseAuth.getInstance().currentUser
        return currentUser?.uid ?: ""
    }

    /**
     * Obtener los detalles del usuario desde Firestore
     */
    fun getUserDetails(activityOrFragment: Any) {
        val uid = getCurrentUserID()
        Log.d("FIRESTORE_DEBUG", "getUserDetails() -> uid=$uid, collection=${Constants.USERS}")

        mFireStore.collection(Constants.USERS)
            .document(uid)
            .get()
            .addOnSuccessListener { document ->
                Log.d("FIRESTORE_DEBUG", "Documento existe: ${document.exists()} | id=${document.id}")

                if (!document.exists()) {
                    Log.e("FIRESTORE_DEBUG", "No existe documento para uid=$uid en '${Constants.USERS}'")
                    if (activityOrFragment is BaseActivity) activityOrFragment.hideProgressDialog()
                    return@addOnSuccessListener
                }

                val user = document.toObject(User::class.java)
                Log.d("FIRESTORE_DEBUG", "Usuario obtenido: ${user?.email} | profileCompleted=${user?.profileCompleted}")

                if (user == null) {
                    Log.e("FIRESTORE_DEBUG", "No se pudo convertir el documento a User")
                    if (activityOrFragment is BaseActivity) activityOrFragment.hideProgressDialog()
                    return@addOnSuccessListener
                }

                val sharedPreferences = (activityOrFragment as? Context)?.getSharedPreferences(
                    Constants.My_Shopp_Preferences, Context.MODE_PRIVATE
                )
                sharedPreferences?.edit()
                    ?.putString(Constants.LoggedInUsername, "${user.firstname} ${user.lastname}")
                    ?.apply()

                when (activityOrFragment) {
                    is com.proyecto.nutriapp.ui.activities.LoginActivity -> {
                        activityOrFragment.userLoggedInSuccess(user)
                    }
                    is com.proyecto.nutriapp.ui.activities.SettingsActivity -> {
                        activityOrFragment.userDetailsSuccess(user)
                    }
                    is com.proyecto.nutriapp.ui.fragments.notifications.NotificationsFragment -> {
                        activityOrFragment.userDetailsSuccess(user)
                    }
                    is com.proyecto.nutriapp.ui.fragments.home.HomeFragment -> {
                        activityOrFragment.userDetailsSuccess(user)
                    }
                }
            }
            .addOnFailureListener { e ->
                Log.e("FIRESTORE_DEBUG", "Fallo al obtener el usuario", e)
                if (activityOrFragment is BaseActivity) activityOrFragment.hideProgressDialog()
            }
    }


    /**
     * Actualizar los datos del perfil del usuario
     */
    fun updateUserProfileData(activity: Activity, userHashMap: HashMap<String, Any>) {
        mFireStore.collection(Constants.USERS)
            .document(getCurrentUserID())
            .update(userHashMap)
            .addOnSuccessListener {
                when (activity) {
                    is UserProfileActivity -> {
                        activity.userProfileUpdateSuccess()
                    }
                }
            }
            .addOnFailureListener { e ->
                when (activity) {
                    is UserProfileActivity -> {
                        activity.hideProgressDialog()
                    }
                }
                Log.e(
                    activity.javaClass.simpleName,
                    "Error mientras actualizaba el perfil",
                    e
                )
            }
    }

    /**
     * 🔹 Subir imagen a Firebase Storage y obtener URL
     */
    fun uploadImageToCloudStorage(activity: Activity, imageFileUri: Uri?) {
        val sRef: StorageReference = FirebaseStorage.getInstance().reference.child(
            Constants.UserProfileImage +
                    System.currentTimeMillis() + "." +
                    Constants.getFileExtension(activity, imageFileUri)
        )

        sRef.putFile(imageFileUri!!)
            .addOnSuccessListener { taskSnapshot ->
                taskSnapshot.metadata!!.reference!!.downloadUrl
                    .addOnSuccessListener { uri ->
                        when (activity) {
                            is UserProfileActivity -> {
                                activity.imageUploadSuccess(uri.toString())
                            }
                        }
                    }
            }
            .addOnFailureListener { e ->
                when (activity) {
                    is UserProfileActivity -> {
                        activity.hideProgressDialog()
                    }
                }
                Log.e(
                    activity.javaClass.simpleName,
                    "Error mientras actualizaba la imagen",
                    e
                )
            }
    }

    fun addRecipe(categoria: String, recetaData: HashMap<String, Any>) {
        FirebaseFirestore.getInstance()
            .collection(categoria)
            .add(recetaData)
    }

    fun editRecipe(categoria: String, recetaId: String, updatedData: HashMap<String, Any>) {
        FirebaseFirestore.getInstance()
            .collection(categoria)
            .document(recetaId)
            .update(updatedData)
    }

    fun deleteRecipe(categoria: String, recetaId: String) {
        FirebaseFirestore.getInstance()
            .collection(categoria)
            .document(recetaId)
            .delete()
    }

}
