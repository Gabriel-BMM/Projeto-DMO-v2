package com.example.app_dmo.ui

import com.example.app_dmo.R
import com.example.app_dmo.model.ActivityType
import com.example.app_dmo.model.EffortLevel

// Liga cada modalidade e nível de esforço aos recursos visuais (texto, ícone e cor)

val ActivityType.labelRes: Int
    get() = when (this) {
        ActivityType.WALKING -> R.string.activity_type_walking
        ActivityType.RUNNING -> R.string.activity_type_running
        ActivityType.CYCLING -> R.string.activity_type_cycling
    }

val ActivityType.iconRes: Int
    get() = when (this) {
        ActivityType.WALKING -> R.drawable.ic_walking
        ActivityType.RUNNING -> R.drawable.ic_running
        ActivityType.CYCLING -> R.drawable.ic_cycling
    }

val ActivityType.colorRes: Int
    get() = when (this) {
        ActivityType.WALKING -> R.color.activity_walking
        ActivityType.RUNNING -> R.color.activity_running
        ActivityType.CYCLING -> R.color.activity_cycling
    }

val EffortLevel.labelRes: Int
    get() = when (this) {
        EffortLevel.LIGHT -> R.string.effort_light
        EffortLevel.MODERATE -> R.string.effort_moderate
        EffortLevel.HIGH -> R.string.effort_high
    }
