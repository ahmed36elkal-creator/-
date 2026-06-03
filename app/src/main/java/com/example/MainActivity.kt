package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.room.Room
import com.example.data.database.MithaqDatabase
import com.example.data.repository.MithaqRepository
import com.example.ui.screens.AuthView
import com.example.ui.screens.DeterminationMainView
import com.example.ui.screens.SponsorMainView
import com.example.ui.screens.SplashView
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MithaqViewModel

class MainActivity : ComponentActivity() {

    // Lazy initialization of database and dependent variables
    private val db by lazy {
        Room.databaseBuilder(
            applicationContext,
            MithaqDatabase::class.java,
            "mithaq_data.db"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    private val repository by lazy {
        MithaqRepository(db.mithaqDao())
    }

    private val viewModel by lazy {
        MithaqViewModel(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Edge-to-Edge compliance requirement
        enableEdgeToEdge()
        
        setContent {
            MyApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val screen by viewModel.currentScreen.collectAsStateWithLifecycle()
                    
                    // Controlled navigation switches
                    when (screen) {
                        MithaqViewModel.Screen.SPLASH -> {
                            SplashView(
                                viewModel = viewModel,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        MithaqViewModel.Screen.AUTH -> {
                            AuthView(
                                viewModel = viewModel,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        MithaqViewModel.Screen.SPONSOR_MAIN -> {
                            SponsorMainView(
                                viewModel = viewModel,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        MithaqViewModel.Screen.DETERMINATION_MAIN -> {
                            DeterminationMainView(
                                viewModel = viewModel,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }
                }
            }
        }
    }
}
