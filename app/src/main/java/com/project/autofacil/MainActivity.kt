package com.project.autofacil

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.project.autofacil.ViewModels.AutoViewModel
import com.project.autofacil.ViewModels.UsuarioViewModel
import com.project.autofacil.data.AppDatabase
import com.project.autofacil.navigation.appNavigation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val db = AppDatabase.getDatabase(applicationContext, CoroutineScope(Dispatchers.IO))

        val usuarioViewModel: UsuarioViewModel by viewModels {
            object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    @Suppress("UNCHECKED_CAST")
                    return UsuarioViewModel(db.usuarioDao()) as T
                }
            }
        }

        val autoViewModel: AutoViewModel by viewModels {
            object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    @Suppress("UNCHECKED_CAST")
                    return AutoViewModel(db.autoDao()) as T
                }
            }
        }

        setContent {
            // El tema se ha movido a AppNavigation
            appNavigation(
                usuarioViewModel = usuarioViewModel,
                autoViewModel = autoViewModel
            )
        }
    }
}
