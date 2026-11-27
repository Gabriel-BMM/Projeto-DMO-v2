package com.example.app_dmo.ui

import android.content.res.ColorStateList
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.widget.TextViewCompat
import com.example.app_dmo.model.ActivityType

// Mostra o indicador da modalidade (ícone + nome + cor), usado na lista e nos detalhes
fun TextView.showActivityType(type: ActivityType) {
    val color = ContextCompat.getColor(context, type.colorRes)
    setText(type.labelRes)
    setTextColor(color)
    setCompoundDrawablesRelativeWithIntrinsicBounds(type.iconRes, 0, 0, 0)
    TextViewCompat.setCompoundDrawableTintList(this, ColorStateList.valueOf(color))
}
