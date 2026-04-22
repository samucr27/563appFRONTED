package com.example.a563app

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import com.example.a563app.R
import com.example.app563.view.fragment.EntrenadorFragment
import com.example.app563.view.fragment.EquipoFragment
import com.example.app563.view.fragment.EstadisticasFragment
import com.example.app563.view.fragment.JugadorFragment
import com.example.app563.view.fragment.PartidoFragment

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<CardView>(R.id.cardEntrenador)
            .setOnClickListener { abrirFragment(EntrenadorFragment()) }

        findViewById<CardView>(R.id.cardEquipo)
            .setOnClickListener { abrirFragment(EquipoFragment()) }

        findViewById<CardView>(R.id.cardEstadisticas)
            .setOnClickListener { abrirFragment(EstadisticasFragment()) }

        findViewById<CardView>(R.id.cardJugador)
            .setOnClickListener { abrirFragment(JugadorFragment()) }

        findViewById<CardView>(R.id.cardPartido)
            .setOnClickListener { abrirFragment(PartidoFragment()) }
    }

    private fun abrirFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(android.R.id.content, fragment)
            .addToBackStack(null)
            .commit()
    }
}