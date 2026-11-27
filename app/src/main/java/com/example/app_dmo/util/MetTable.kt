package com.example.app_dmo.util

import com.example.app_dmo.model.ActivityType
import com.example.app_dmo.model.EffortLevel

// ÚNICO lugar com os valores de MET usados no cálculo de calorias.
// Referência: 2024 Adult Compendium of Physical Activities (https://pacompendium.com),
// voltado a adultos de 19 a 59 anos. Entre parênteses: código da atividade no Compendium.
object MetTable {

    fun metFor(type: ActivityType, effort: EffortLevel): Double {
        return when (type) {
            ActivityType.WALKING -> when (effort) {
                EffortLevel.LIGHT -> 2.8     // (17152) 2,0 a 2,4 mph, ritmo lento
                EffortLevel.MODERATE -> 3.8  // (17190) 2,8 a 3,4 mph, ritmo moderado
                EffortLevel.HIGH -> 4.8      // (17200) 3,5 a 3,9 mph, ritmo acelerado
            }

            ActivityType.RUNNING -> when (effort) {
                EffortLevel.LIGHT -> 6.5     // (12028) 4,0 a 4,2 mph
                EffortLevel.MODERATE -> 8.5  // (12030) 5,0 a 5,2 mph
                EffortLevel.HIGH -> 11.0     // (12070) 7 mph
            }

            ActivityType.CYCLING -> when (effort) {
                EffortLevel.LIGHT -> 4.0     // (01010) menos de 10 mph, lazer
                EffortLevel.MODERATE -> 8.0  // (01030) 12 a 13,9 mph, esforço moderado
                EffortLevel.HIGH -> 10.0     // (01040) 14 a 15,9 mph, esforço vigoroso
            }
        }
    }
}
