package com.example.app_dmo.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.app_dmo.R
import com.example.app_dmo.adapter.TrailAdapter
import com.example.app_dmo.data.AppDatabase
import com.example.app_dmo.data.TrailDao
import com.example.app_dmo.data.UserSettingsDao
import com.example.app_dmo.databinding.ActivityMainBinding
import com.example.app_dmo.model.ActivityType
import com.example.app_dmo.model.Trail

// Tela principal: lista as atividades salvas no banco de dados
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var trailDao: TrailDao
    private lateinit var userSettingsDao: UserSettingsDao
    private lateinit var adapter: TrailAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val database = AppDatabase.getInstance(this)
        trailDao = database.trailDao()
        userSettingsDao = database.userSettingsDao()

        setupRecyclerView()
        setupListeners()
    }

    // Recarrega a lista sempre que a tela volta a aparecer (ex.: depois de cadastrar uma atividade)
    override fun onResume() {
        super.onResume()
        loadTrails()
    }

    private fun setupRecyclerView() {
        adapter = TrailAdapter(emptyList()) { trail ->
            openTrailDetail(trail)
        }
        binding.recyclerViewTrails.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewTrails.adapter = adapter
    }

    private fun setupListeners() {
        binding.buttonAddTrail.setOnClickListener {
            chooseActivityType()
        }

        binding.buttonWeight.setOnClickListener {
            WeightDialog.show(this, userSettingsDao) {
                Toast.makeText(this, R.string.toast_weight_saved, Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Ao tocar em "Adicionar atividade", o usuário escolhe primeiro a modalidade
    private fun chooseActivityType() {
        val types = ActivityType.entries
        val labels = types.map { getString(it.labelRes) }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_choose_activity_title)
            .setItems(labels) { _, position ->
                openNewActivity(types[position])
            }
            .setNegativeButton(R.string.dialog_cancel, null)
            .show()
    }

    private fun openNewActivity(type: ActivityType) {
        val intent = Intent(this, CadastroActivity::class.java)
        intent.putExtra(IntentKeys.ACTIVITY_TYPE, type.name)
        startActivity(intent)
    }

    private fun loadTrails() {
        val trails = trailDao.getAll()
        adapter.updateList(trails)

        if (trails.isEmpty()) {
            binding.textViewEmptyList.visibility = View.VISIBLE
        } else {
            binding.textViewEmptyList.visibility = View.GONE
        }
    }

    // Intent explícita: abre a tela de detalhes enviando o id da atividade escolhida
    private fun openTrailDetail(trail: Trail) {
        val intent = Intent(this, TrailDetailActivity::class.java)
        intent.putExtra(IntentKeys.TRAIL_ID, trail.id)
        startActivity(intent)
    }
}
