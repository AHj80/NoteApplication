package com.ahj.noteapplication.app.base

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.fragment.app.FragmentActivity
import com.ahj.noteapplication.app.navigation.SetUi
import com.ahj.noteapplication.core.common.ui.designSystem.NoteApplicationTheme
import dagger.hilt.android.AndroidEntryPoint


val LocalWindowClassSize = compositionLocalOf { WindowWidthSizeClass.Compact }

@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {

            val windowClassSize = calculateWindowSizeClass(this)

            CompositionLocalProvider(LocalWindowClassSize provides windowClassSize.widthSizeClass) {

                NoteApplicationTheme {
                    SetUi()
                }
            }
        }
    }
}