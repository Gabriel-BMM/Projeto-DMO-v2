package com.example.app_dmo.model

// Modalidade da atividade. O Room salva o NOME do valor (ex.: "WALKING") como texto,
// por isso não renomeie estes valores sem criar uma migração.
enum class ActivityType {
    WALKING,
    RUNNING,
    CYCLING
}
