package com.example.app_dmo.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.app_dmo.R
import com.example.app_dmo.data.AppDatabase
import com.example.app_dmo.data.TrailDao
import com.example.app_dmo.databinding.ActivityCadastroBinding
import com.example.app_dmo.model.Trail
import com.example.app_dmo.util.ImageHelper

// Tela de cadastro: serve para inserir uma trilha nova ou editar uma trilha existente
class CadastroActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCadastroBinding
    private lateinit var trailDao: TrailDao

    // Se for NO_ID estamos cadastrando; caso contrário, estamos editando a trilha com esse id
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

        trailDao = AppDatabase.getInstance(this).trailDao()
        trailId = intent.getIntExtra(IntentKeys.TRAIL_ID, IntentKeys.NO_ID)

        setupListeners()

        if (trailId == IntentKeys.NO_ID) {
            binding.textViewTitle.setText(R.string.title_new_trail)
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

        selectedImageUri = trail.imageUri
        ImageHelper.showImage(binding.imageViewTrail, selectedImageUri)
    }

    private fun saveTrail() {
        val name = binding.editTextName.text.toString().trim()
        val location = binding.editTextLocation.text.toString().trim()
        val description = binding.editTextDescription.text.toString().trim()

        // Aceita vírgula ou ponto como separador decimal
        val distanceText = binding.editTextDistance.text.toString().replace(',', '.')
        val distanceKm = distanceText.toDoubleOrNull() ?: 0.0
        val maxAltitude = binding.editTextAltitude.text.toString().toIntOrNull() ?: 0

        if (name.isEmpty()) {
            binding.editTextName.error = getString(R.string.error_name_required)
            return
        }

        if (location.isEmpty()) {
            binding.editTextLocation.error = getString(R.string.error_location_required)
            return
        }

        if (trailId == IntentKeys.NO_ID) {
            // id = 0 faz o Room gerar um id novo automaticamente
            val newTrail = Trail(
                id = 0,
                name = name,
                location = location,
                description = description,
                distanceKm = distanceKm,
                maxAltitudeMeters = maxAltitude,
                imageUri = selectedImageUri
            )
            trailDao.insert(newTrail)
        } else {
            val updatedTrail = Trail(
                id = trailId,
                name = name,
                location = location,
                description = description,
                distanceKm = distanceKm,
                maxAltitudeMeters = maxAltitude,
                imageUri = selectedImageUri
            )
            trailDao.update(updatedTrail)
        }

        Toast.makeText(this, R.string.toast_trail_saved, Toast.LENGTH_SHORT).show()
        finish()
    }

    companion object {
        private const val KEY_SELECTED_IMAGE_URI = "selected_image_uri"
    }
}
