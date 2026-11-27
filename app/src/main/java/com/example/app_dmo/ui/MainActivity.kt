package com.example.app_dmo.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.app_dmo.adapter.TrailAdapter
import com.example.app_dmo.data.AppDatabase
import com.example.app_dmo.data.TrailDao
import com.example.app_dmo.databinding.ActivityMainBinding
import com.example.app_dmo.model.Trail

// Tela principal: lista as trilhas salvas no banco de dados
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var trailDao: TrailDao
    private lateinit var adapter: TrailAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        trailDao = AppDatabase.getInstance(this).trailDao()

        setupRecyclerView()
        setupListeners()
    }

    // Recarrega a lista sempre que a tela volta a aparecer (ex.: depois de cadastrar uma trilha)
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
            startActivity(Intent(this, CadastroActivity::class.java))
        }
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

    // Intent explícita: abre a tela de detalhes enviando o id da trilha escolhida
    private fun openTrailDetail(trail: Trail) {
        val intent = Intent(this, TrailDetailActivity::class.java)
        intent.putExtra(IntentKeys.TRAIL_ID, trail.id)
        startActivity(intent)
    }
}
