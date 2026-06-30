package com.hosseinmkarimi.practiceproject

import android.net.ConnectivityManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.hosseinmkarimi.practiceproject.ui.theme.PracticeProjectTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()

        val viewModel: MainActivityViewModel by viewModels<MainActivityViewModel>(factoryProducer = {
            viewModelFactory {
                initializer {
                    MainActivityViewModel(this@MainActivity.getSystemService(ConnectivityManager::class.java))
                }
            }
        })
        setContent {
            PracticeProjectTheme {
                val state = viewModel.state.collectAsStateWithLifecycle()
                MainScreen(
                    state.value,
                    signIn = {
                        viewModel.signInByGoogle(this.applicationContext)
                    }
                )
            }
        }
    }
}

@Composable
fun MainScreen(isNetworkConnected: Boolean = false, signIn: () -> Unit) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            AnimatedVisibility(visible = isNetworkConnected) {
                Box(Modifier
                    .fillMaxWidth()
                    .background(Color.Red)
                    .padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                    Text("Network is disconnected")
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding), contentAlignment = Alignment.Center
        ) {
            Button(onClick = signIn) {
                Text("sign in by google")
            }
        }
    }
}
