package com.example.app_dmo.util

import com.example.app_dmo.model.ActivityType
import com.example.app_dmo.model.EffortLevel

// Cálculos e validações em Kotlin puro (sem Android), para poderem ser testados no computador
object ActivityCalculator {

    const val MAX_HOURS = 999
    const val MIN_WEIGHT_KG = 20.0
    const val MAX_WEIGHT_KG = 350.0

    private const val MINUTES_PER_HOUR = 60

    // Velocidade média (km/h) = distância (km) / tempo (h).
    // Retorna null se faltar algum dado, o que também evita divisão por zero.
    fun averageSpeedKmh(distanceKm: Double, durationMinutes: Int?): Double? {
        if (durationMinutes == null || durationMinutes <= 0 || distanceKm <= 0.0) {
            return null
        }
        val hours = durationMinutes / 60.0
        return distanceKm / hours
    }

    // Calorias (estimativa) = MET x peso (kg) x duração (h)
    fun estimatedCalories(
        type: ActivityType,
        effort: EffortLevel?,
        weightKg: Double?,
        durationMinutes: Int?
    ): Double? {
        if (effort == null || weightKg == null || weightKg <= 0.0) {
            return null
        }
        if (durationMinutes == null || durationMinutes <= 0) {
            return null
        }
        val hours = durationMinutes / 60.0
        return MetTable.metFor(type, effort) * weightKg * hours
    }

    // Converte os campos de horas e minutos em minutos totais. Campo vazio vale zero.
    // Retorna null se houver valor inválido, negativo, minutos acima de 59 ou tempo total zero.
    fun parseDurationMinutes(hoursText: String, minutesText: String): Int? {
        val hours = parseDurationPart(hoursText, MAX_HOURS) ?: return null
        val minutes = parseDurationPart(minutesText, MINUTES_PER_HOUR - 1) ?: return null
        val total = hours * MINUTES_PER_HOUR + minutes
        return if (total > 0) total else null
    }

    private fun parseDurationPart(text: String, maximum: Int): Int? {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) {
            return 0
        }
        val value = trimmed.toIntOrNull() ?: return null
        return if (value in 0..maximum) value else null
    }

    // Aceita vírgula ou ponto. A distância precisa ser um número maior que zero.
    fun parseDistanceKm(text: String): Double? {
        val value = parseDecimal(text) ?: return null
        return if (value > 0.0) value else null
    }

    fun parseWeightKg(text: String): Double? {
        val value = parseDecimal(text) ?: return null
        return if (value in MIN_WEIGHT_KG..MAX_WEIGHT_KG) value else null
    }

    private fun parseDecimal(text: String): Double? {
        val value = text.trim().replace(',', '.').toDoubleOrNull() ?: return null
        return if (value.isNaN() || value.isInfinite()) null else value
    }
}
