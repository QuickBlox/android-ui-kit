/*
 * Created by Injoit on 13.01.2023.
 * Copyright © 2023 Quickblox. All rights reserved.
 */
package com.quickblox.android_ui_kit.presentation.base

import android.os.Build
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.ColorUtils
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

abstract class BaseActivity : AppCompatActivity() {

    //TODO: On API < 35: window.statusBarColor sets the color directly.
    // On API 35+: window.statusBarColor is ignored (edge-to-edge enforced),
    // so we add an overlay View behind the transparent status bar.
    @Suppress("DEPRECATION")
    protected fun applyStatusBarColor(color: Int) {
        window.statusBarColor = color

        updateStatusBarIconsColor(color)
        addStatusBar(color)
    }

    private fun updateStatusBarIconsColor(color: Int) {
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        val isLight = ColorUtils.calculateLuminance(color) > 0.5
        controller.isAppearanceLightStatusBars = isLight
    }

    private fun addStatusBar(color: Int) {
        val contentView = findViewById<ViewGroup>(android.R.id.content)
        if (contentView != null) {
            val statusBarOverlay = View(this)
            statusBarOverlay.setBackgroundColor(color)
            contentView.addView(
                statusBarOverlay, ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0
                )
            )

            ViewCompat.setOnApplyWindowInsetsListener(statusBarOverlay) { view, windowInsets ->
                val insets = windowInsets.getInsets(WindowInsetsCompat.Type.statusBars())
                val params = view.layoutParams
                params.height = insets.top
                view.layoutParams = params
                windowInsets
            }
        }
    }

    protected fun applySystemBarInsets() {
        if (Build.VERSION.SDK_INT < 35) {
            return
        }
        val contentView = findViewById<ViewGroup>(android.R.id.content)
        if (contentView != null && contentView.childCount > 0) {
            val rootView = contentView.getChildAt(0)

            ViewCompat.setOnApplyWindowInsetsListener(rootView) { view, windowInsets ->
                val systemBarInsets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars())
                val imeInsets = windowInsets.getInsets(WindowInsetsCompat.Type.ime())
                val bottomInset = maxOf(systemBarInsets.bottom, imeInsets.bottom)
                view.setPadding(systemBarInsets.left, systemBarInsets.top, systemBarInsets.right, bottomInset)
                WindowInsetsCompat.CONSUMED
            }
        }
    }
}
