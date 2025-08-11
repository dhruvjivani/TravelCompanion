package com.conestoga.travelcompanion.ui

import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import com.conestoga.travelcompanion.R

fun AppCompatActivity.setupToolbar(toolbar: Toolbar, title: String, showBackButton: Boolean = true) {
    setSupportActionBar(toolbar)
    findViewById<com.google.android.material.appbar.AppBarLayout>(R.id.appbar)?.bringToFront()
    supportActionBar?.title = title
    if (showBackButton) {
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
    }
}
