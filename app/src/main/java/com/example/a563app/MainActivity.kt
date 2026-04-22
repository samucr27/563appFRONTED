package com.example.a563app

import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.fragment.app.Fragment
import com.example.a563app.view.fragment.*

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        supportFragmentManager.addOnBackStackChangedListener {
            if (supportFragmentManager.backStackEntryCount == 0) {
                findViewById<View>(R.id.main_menu).visibility = View.VISIBLE
            }
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (supportFragmentManager.backStackEntryCount > 0) {
                    supportFragmentManager.popBackStack()
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })

        findViewById<CardView>(R.id.cardEntrenador).setOnClickListener { abrirFragment(EntrenadorFragment()) }
        findViewById<CardView>(R.id.cardEquipo).setOnClickListener { abrirFragment(EquipoFragment()) }
        findViewById<CardView>(R.id.cardEstadisticas).setOnClickListener { abrirFragment(EstadisticasFragment()) }
        findViewById<CardView>(R.id.cardJugador).setOnClickListener { abrirFragment(JugadorFragment()) }
        findViewById<CardView>(R.id.cardPartido).setOnClickListener { abrirFragment(PartidoFragment()) }
    }

    private fun abrirFragment(fragment: Fragment) {
        findViewById<View>(R.id.main_menu).visibility = View.GONE

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }
}