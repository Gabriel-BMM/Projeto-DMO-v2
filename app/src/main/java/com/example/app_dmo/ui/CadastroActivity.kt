package com.example.app_dmo.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.app_dmo.R
import com.example.app_dmo.data.AppDatabase
import com.example.app_dmo.data.TrailDao
import com.example.app_dmo.data.UserSettingsDao
import com.example.app_dmo.databinding.ActivityCadastroBinding
import com.example.app_dmo.model.ActivityType
import com.example.app_dmo.model.EffortLevel
import com.example.app_dmo.model.Trail
import com.example.app_dmo.util.ActivityCalculator
import com.example.app_dmo.util.ImageHelper

// Tela de cadastro: serve para inserir uma atividade nova ou editar uma existente
class CadastroActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCadastroBinding
    private lateinit var trailDao: TrailDao
    private lateinit var userSettingsDao: UserSettingsDao

    // Se for NO_ID estamos cadastrando; caso contrário, estamos editando a atividade com esse id
    private var trailId = IntentKeys.NO_ID

    // URI da imagem escolhida, guardada como texto
    private var selectedImageUri: String? = null

    // Abre a galeria para o usuário escolher uma imagem
    private val imagePicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            // Pede ao sistema para manter a permissão de leitura, assim a imagem
            // continua acessível mesmo depois que o app for fechado
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (e: SecurityException) {
                // Se não for possível manter a permissão, a imagem padrão será mostrada depois
            }
            selectedImageUri = uri.toString()
            ImageHelper.showImage(binding.imageViewTrail, selectedImageUri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCadastroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val database = AppDatabase.getInstance(this)
        trailDao = database.trailDao()
        userSettingsDao = database.userSettingsDao()
        trailId = intent.getIntExtra(IntentKeys.TRAIL_ID, IntentKeys.NO_ID)

        setupListeners()

        if (trailId == IntentKeys.NO_ID) {
            binding.textViewTitle.setText(R.string.title_new_trail)
            preselectActivityType()
            ImageHelper.showImage(binding.imageViewTrail, null)
        } else {
            binding.textViewTitle.setText(R.string.title_edit_trail)
            fillFormWithTrail()
        }

        // Ao girar a tela, a Activity é recriada: recupera a imagem que já tinha sido escolhida
        if (savedInstanceState != null) {
            selectedImageUri = savedInstanceState.getString(KEY_SELECTED_IMAGE_URI)
            ImageHelper.showImage(binding.imageViewTrail, selectedImageUri)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_SELECTED_IMAGE_URI, selectedImageUri)
    }

    private fun setupListeners() {
        binding.buttonChooseImage.setOnClickListener {
            imagePicker.launch(arrayOf("image/*"))
        }

        binding.buttonSave.setOnClickListener {
            saveTrail()
        }
    }

    // Marca a modalidade escolhida na tela principal. Ao girar a tela,
    // o próprio Android restaura as opções marcadas.
    private fun preselectActivityType() {
        val typeName = intent.getStringExtra(IntentKeys.ACTIVITY_TYPE)
        val type = ActivityType.entries.find { it.name == typeName } ?: return
        binding.radioGroupType.check(radioIdFor(type))
    }

    private fun radioIdFor(type: ActivityType): Int {
        return when (type) {
            ActivityType.WALKING -> R.id.radioWalking
            ActivityType.RUNNING -> R.id.radioRunning
            ActivityType.CYCLING -> R.id.radioCycling
        }
    }

    private fun radioIdFor(effort: EffortLevel): Int {
        return when (effort) {
            EffortLevel.LIGHT -> R.id.radioEffortLight
            EffortLevel.MODERATE -> R.id.radioEffortModerate
            EffortLevel.HIGH -> R.id.radioEffortHigh
        }
    }

    private fun selectedActivityType(): ActivityType? {
        val checkedId = binding.radioGroupType.checkedRadioButtonId
        return ActivityType.entries.find { radioIdFor(it) == checkedId }
    }

    private fun selectedEffortLevel(): EffortLevel? {
        val checkedId = binding.radioGroupEffort.checkedRadioButtonId
        return EffortLevel.entries.find { radioIdFor(it) == checkedId }
    }

    // Modo edição: preenche o formulário com os dados que já estão salvos
    private fun fillFormWithTrail() {
        val trail = trailDao.getById(trailId)
        if (trail == null) {
            finish()
            return
        }

        binding.editTextName.setText(trail.name)
        binding.editTextLocation.setText(trail.location)
        binding.editTextDescription.setText(trail.description)
        binding.editTextDistance.setText(trail.distanceKm.toString())
        binding.editTextAltitude.setText(trail.maxAltitudeMeters.toString())
        binding.radioGroupType.check(radioIdFor(trail.activityType))

        // Registros antigos não têm tempo nem esforço: os campos ficam vazios para preencher
        trail.durationMinutes?.let { totalMinutes ->
            binding.editTextHours.setText((totalMinutes / 60).toString())
            binding.editTextMinutes.setText((totalMinutes % 60).toString())
        }
        trail.effortLevel?.let { binding.radioGroupEffort.check(radioIdFor(it)) }

        selectedImageUri = trail.imageUri
        ImageHelper.showImage(binding.imageViewTrail, selectedImageUri)
    }

    // Valida o formulário e, se estiver tudo certo, salva a atividade
    private fun saveTrail() {
        val type = selectedActivityType()
        val name = binding.editTextName.text.toString().trim()
        val location = binding.editTextLocation.text.toString().trim()
        val description = binding.editTextDescription.text.toString().trim()
        val distanceKm = ActivityCalculator.parseDistanceKm(binding.editTextDistance.text.toString())
        val durationMinutes = ActivityCalculator.parseDurationMinutes(
            binding.editTextHours.text.toString(),
            binding.editTextMinutes.text.toString()
        )
        val effort = selectedEffortLevel()
        // A altitude é opcional
        val maxAltitude = binding.editTextAltitude.text.toString().toIntOrNull() ?: 0

        if (type == null) {
            showMessage(R.string.error_type_required)
            return
        }

        if (name.isEmpty()) {
            showFieldError(binding.editTextName, R.string.error_name_required)
            return
        }

        if (location.isEmpty()) {
            showFieldError(binding.editTextLocation, R.string.error_location_required)
            return
        }

        if (distanceKm == null) {
            showFieldError(binding.editTextDistance, R.string.error_distance_invalid)
            return
        }

        if (durationMinutes == null) {
            showFieldError(binding.editTextMinutes, R.string.error_duration_invalid)
            return
        }

        if (effort == null) {
            showMessage(R.string.error_effort_required)
            return
        }

        // id = 0 faz o Room gerar um id novo automaticamente
        val trail = Trail(
            id = if (trailId == IntentKeys.NO_ID) 0 else trailId,
            name = name,
            location = location,
            description = description,
            distanceKm = distanceKm,
            maxAltitudeMeters = maxAltitude,
            imageUri = selectedImageUri,
            activityType = type,
            durationMinutes = durationMinutes,
            effortLevel = effort
        )

        // O peso só é pedido se ainda não estiver salvo. Ele é necessário para as calorias.
        if (userSettingsDao.getWeightKg() == null) {
            WeightDialog.show(this, userSettingsDao) {
                persistTrail(trail)
            }
        } else {
            persistTrail(trail)
        }
    }

    private fun persistTrail(trail: Trail) {
        if (trailId == IntentKeys.NO_ID) {
            trailDao.insert(trail)
        } else {
            trailDao.update(trail)
        }

        showMessage(R.string.toast_trail_saved)
        finish()
    }

    // Marca o campo com erro e rola o formulário até ele
    private fun showFieldError(field: EditText, messageRes: Int) {
        field.error = getString(messageRes)
        field.requestFocus()
    }

    private fun showMessage(messageRes: Int) {
        Toast.makeText(this, messageRes, Toast.LENGTH_SHORT).show()
    }

    companion object {
        private const val KEY_SELECTED_IMAGE_URI = "selected_image_uri"
    }
}
