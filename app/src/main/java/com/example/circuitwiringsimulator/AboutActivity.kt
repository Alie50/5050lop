package com.example.circuitwiringsimulator

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class AboutActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)

        val txtAbout: TextView = findViewById(R.id.txtAbout)
        txtAbout.text = getString(R.string.about_text)
    }
}
