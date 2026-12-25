package com.example.organizadorgeladeira

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.organizadorgeladeira.ui.screens.AppCozinha
import com.example.organizadorgeladeira.ui.theme.CoresApp
import com.example.organizadorgeladeira.ui.theme.OrganizadorGeladeiraTheme
import com.example.organizadorgeladeira.util.NotificacaoValidadeWorker

class MainActivity : ComponentActivity() {

    private val pedirPermissaoNotificacao = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* se conceder ou negar, o app segue funcionando normalmente */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pedirPermissaoNotificacao.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        NotificacaoValidadeWorker.agendar(this)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.BLACK),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.BLACK)
        )
        setContent {
            OrganizadorGeladeiraTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = CoresApp.Fundo
                ) {
                    AppCozinha()
                }
            }
        }
    }
}
