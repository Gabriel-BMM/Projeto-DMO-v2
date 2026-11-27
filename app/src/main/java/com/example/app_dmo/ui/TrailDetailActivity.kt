package com.example.app_dmo.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.app_dmo.R
import com.example.app_dmo.data.AppDatabase
import com.example.app_dmo.data.TrailDao
import com.example.app_dmo.data.UserSettingsDao
import com.example.app_dmo.databinding.ActivityTrailDetailBinding
import com.example.app_dmo.model.Trail
import com.example.app_dmo.util.ActivityCalculator
import com.example.app_dmo.util.DurationFormatter
import com.example.app_dmo.util.ImageHelper
import kotlin.math.roundToInt

// Tela de detalhes de uma atividade
class TrailDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTrailDetailBinding
    private lateinit var trailDao: TrailDao
    private lateinit var userSettingsDao: UserSettingsDao

    private var trailId = IntentKeys.NO_ID
    private var trail: Trail? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTrailDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val database = AppDatabase.getInstance(this)
        trailDao = database.trailDao()
        userSettingsDao = database.userSettingsDao()
        trailId = intent.getIntExtra(IntentKeys.TRAIL_ID, IntentKeys.NO_ID)

        setupListeners()
    }

    // Recarrega a atividade ao voltar da tela de edição, para mostrar os dados atualizados
    override fun onResume() {
        super.onResume()
        loadTrail()
    }

    private fun setupListeners() {
        binding.buttonOpenMaps.setOnClickListener {
            openMaps()
        }

        binding.buttonShare.setOnClickListener {
            shareTrail()
        }

        binding.buttonEdit.setOnClickListener {
            openEditScreen()
        }

        binding.buttonDelete.setOnClickListener {
            confirmDelete()
        }
    }

    private fun loadTrail() {
        val foundTrail = trailDao.getById(trailId)
        if (foundTrail == null) {
            finish()
            return
        }

        trail = foundTrail
        showTrail(foundTrail)
    }

    private fun showTrail(trail: Trail) {
        binding.textViewName.text = trail.name
        binding.textViewLocation.text = getString(R.string.trail_location_format, trail.location)
        binding.textViewDistance.text = getString(R.string.trail_distance_format, trail.distanceKm)
        binding.textViewAltitude.text = getString(R.string.trail_altitude_format, trail.maxAltitudeMeters)
        binding.textViewDescription.text = trail.description
        binding.textViewType.showActivityType(trail.activityType)
        binding.textViewDuration.text = getString(R.string.detail_duration_format, durationText(trail))
        binding.textViewSpeed.text = getString(R.string.detail_speed_format, speedText(trail))
        binding.textViewCalories.text = getString(R.string.detail_calories_format, caloriesText(trail))
        binding.textViewEffort.text = getString(R.string.detail_effort_format, effortText(trail))
        showMissingDataHint(trail)
        ImageHelper.showImage(binding.imageViewTrail, trail.imageUri)
    }

    private fun durationText(trail: Trail): String {
        val minutes = trail.durationMinutes ?: return getString(R.string.value_not_informed)
        return DurationFormatter.format(this, minutes)
    }

    private fun speedText(trail: Trail): String {
        val speed = ActivityCalculator.averageSpeedKmh(trail.distanceKm, trail.durationMinutes)
            ?: return getString(R.string.value_not_available)
        return getString(R.string.speed_format, speed)
    }

    // O peso é usado apenas no cálculo e nunca é mostrado nesta tela
    private fun calories(trail: Trail): Double? {
        return ActivityCalculator.estimatedCalories(
            trail.activityType,
            trail.effortLevel,
            userSettingsDao.getWeightKg(),
            trail.durationMinutes
        )
    }

    private fun caloriesText(trail: Trail): String {
        val calories = calories(trail) ?: return getString(R.string.value_not_available)
        return getString(R.string.calories_format, calories.roundToInt())
    }

    private fun effortText(trail: Trail): String {
        val effort = trail.effortLevel ?: return getString(R.string.value_not_informed)
        return getString(effort.labelRes)
    }

    // Explica o que falta quando não é possível fazer os cálculos
    private fun showMissingDataHint(trail: Trail) {
        val hintRes = when {
            trail.durationMinutes == null || trail.effortLevel == null -> R.string.hint_missing_activity_data
            userSettingsDao.getWeightKg() == null -> R.string.hint_missing_weight
            else -> null
        }

        if (hintRes == null) {
            binding.textViewMissingData.visibility = View.GONE
        } else {
            binding.textViewMissingData.setText(hintRes)
            binding.textViewMissingData.visibility = View.VISIBLE
        }
    }

    // Intent implícita 1: ACTION_VIEW + dados "geo:" abrem o endereço no aplicativo de mapas
    private fun openMaps() {
        val currentTrail = trail ?: return

        val mapsUri = Uri.parse("geo:0,0?q=" + Uri.encode(currentTrail.location))
        val mapsIntent = Intent(Intent.ACTION_VIEW, mapsUri)

        try {
            startActivity(mapsIntent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.error_maps_not_found, Toast.LENGTH_SHORT).show()
        }
    }

    // Intent implícita 2: ACTION_SEND + texto compartilham a atividade com outro aplicativo
    private fun shareTrail() {
        val currentTrail = trail ?: return

        val shareText = getString(
            R.string.share_text_format,
            currentTrail.name,
            getString(currentTrail.activityType.labelRes),
            currentTrail.location,
            currentTrail.distanceKm,
            durationText(currentTrail),
            speedText(currentTrail),
            caloriesText(currentTrail)
        )

        val shareIntent = Intent(Intent.ACTION_SEND)
        shareIntent.type = "text/plain"
        shareIntent.putExtra(Intent.EXTRA_TEXT, shareText)

        startActivity(Intent.createChooser(shareIntent, getString(R.string.share_chooser_title)))
    }

    // Intent explícita: abre o cadastro no modo de edição
    private fun openEditScreen() {
        val intent = Intent(this, CadastroActivity::class.java)
        intent.putExtra(IntentKeys.TRAIL_ID, trailId)
        startActivity(intent)
    }

    private fun confirmDelete() {
        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_delete_title)
            .setMessage(R.string.dialog_delete_message)
            .setPositiveButton(R.string.dialog_yes) { _, _ ->
                deleteTrail()
            }
            .setNegativeButton(R.string.dialog_cancel, null)
            .show()
    }

    private fun deleteTrail() {
        val currentTrail = trail ?: return

        trailDao.delete(currentTrail)
        Toast.makeText(this, R.string.toast_trail_deleted, Toast.LENGTH_SHORT).show()
        finish()
    }
}
