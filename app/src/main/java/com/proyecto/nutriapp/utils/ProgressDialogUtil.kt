package com.proyecto.nutriapp.utils

import android.app.Dialog
import android.content.Context
import com.proyecto.nutriapp.R

object ProgressDialogUtil {

    private var dialog: Dialog? = null

    fun show(context: Context, message: String = "Cargando...") {
        hide()
        dialog = Dialog(context)
        dialog!!.setContentView(R.layout.dialog_progress)
        dialog!!.setCancelable(false)

        // Cambiar texto dinámicamente si se pasa uno
        val textView = dialog!!.findViewById<android.widget.TextView>(R.id.tv_progress)
        textView.text = message

        dialog!!.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog!!.show()
    }

    fun hide() {
        dialog?.dismiss()
        dialog = null
    }
}
