package com.example.app_dmo.ui

import android.content.Context
import android.view.LayoutInflater
import androidx.appcompat.app.AlertDialog
import com.example.app_dmo.R
import com.example.app_dmo.data.UserSettingsDao
import com.example.app_dmo.databinding.DialogWeightBinding
import com.example.app_dmo.model.UserSettings
import com.example.app_dmo.util.ActivityCalculator

// Janela para informar ou atualizar o peso, usada na tela principal e no cadastro
object WeightDialog {

    fun show(context: Context, userSettingsDao: UserSettingsDao, onSaved: () -> Unit = {}) {
        val binding = DialogWeightBinding.inflate(LayoutInflater.from(context))
        userSettingsDao.getWeightKg()?.let { binding.editTextWeight.setText(it.toString()) }

        val dialog = AlertDialog.Builder(context)
            .setTitle(R.string.dialog_weight_title)
            .setView(binding.root)
            .setPositiveButton(R.string.button_save, null)
            .setNegativeButton(R.string.dialog_cancel, null)
            .create()

        // O clique é definido depois de abrir para a janela não fechar quando o valor for inválido
        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val weightKg = ActivityCalculator.parseWeightKg(binding.editTextWeight.text.toString())
                if (weightKg == null) {
                    binding.editTextWeight.error = context.getString(R.string.error_weight_invalid)
                } else {
                    userSettingsDao.save(UserSettings(weightKg = weightKg))
                    dialog.dismiss()
                    onSaved()
                }
            }
        }

        dialog.show()
    }
}
