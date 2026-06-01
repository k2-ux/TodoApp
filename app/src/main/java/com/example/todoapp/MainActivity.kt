package com.example.todoapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.todoapp.data.AppDatabase
import com.example.todoapp.theme.TodoAppTheme
import com.example.todoapp.ui.dailychores.DailyChoresViewModel
import com.example.todoapp.ui.specialtasks.SpecialTasksViewModel
import com.example.todoapp.ui.weather.WeatherViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = AppDatabase.getInstance(this)
        val apiKey = BuildConfig.WEATHER_API_KEY

        setContent {
            TodoAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val specialTasksVm: SpecialTasksViewModel = viewModel {
                        SpecialTasksViewModel(db.specialTaskDao())
                    }
                    val dailyChoresVm: DailyChoresViewModel = viewModel {
                        DailyChoresViewModel(db.dailyChoreDao())
                    }
                    val weatherVm: WeatherViewModel = viewModel {
                        WeatherViewModel(applicationContext, apiKey)
                    }

                    MainNavigation(
                        specialTasksVm = specialTasksVm,
                        dailyChoresVm  = dailyChoresVm,
                        weatherVm      = weatherVm
                    )
                }
            }
        }
    }
}
