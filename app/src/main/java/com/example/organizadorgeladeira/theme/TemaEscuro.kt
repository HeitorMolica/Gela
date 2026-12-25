package com.example.organizadorgeladeira.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.organizadorgeladeira.R



val InterFont = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold)
)

val JetBrainsMonoFont = FontFamily(
    Font(R.font.jetbrains_mono_medium, FontWeight.Medium),
    Font(R.font.jetbrains_mono_semibold, FontWeight.SemiBold)
)

object CoresApp {
    // Base neutra
    val Fundo = Color(0xFF000000)           // Void Black
    val Superficie = Color(0xFF1C1C1E)      // Graphite Card
    val CardFundo = Color(0xFF1C1C1E)       // Graphite Card
    val BotaoCaixa = Color(0xFF262629)      // Steel Container
    val BordaSutil = Color(0xFF2C2C2E)      // Subtle Line
    val TextoPrincipal = Color(0xFFF5F5F7)  // Pure White
    val TextoSecundario = Color(0xFF8E8E93) // Muted Silver

    // Destaque principal
    val AzulPrincipal = Color(0xFF1E88E5)   // Precision Blue
    val AzulTitulo = Color(0xFF4DA3FF)      // Electric Sky

    // Semânticas (badges e estados)
    val CongeladoTexto = Color(0xFF38BDF8)
    val CongeladoFundo = Color(0xFF0C2D3D)

    val AbertoTexto = Color(0xFF2DD4BF)
    val AbertoFundo = Color(0xFF0E2E2B)

    val AmareloAlerta = Color(0xFFF59E0B)   // Prestes a vencer
    val AmareloFundo = Color(0xFF332408)

    val VermelhoErro = Color(0xFFF43F5E)    // Vencido / Erro
    val VermelhoFundo = Color(0xFF351018)

    val FavoritoTexto = Color(0xFFFBBF24)
    val FavoritoFundo = Color(0xFF33280B)

    val SucessoTexto = Color(0xFF10B981)    // Fechado / Sucesso
    val SucessoFundo = Color(0xFF0A291F)
}

private val TipografiaGela = Typography(
    headlineSmall = TextStyle(
        fontFamily = InterFont,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        color = CoresApp.TextoPrincipal
    ),
    titleLarge = TextStyle(
        fontFamily = InterFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        color = CoresApp.TextoPrincipal
    ),
    titleMedium = TextStyle(
        fontFamily = InterFont,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        color = CoresApp.TextoPrincipal
    ),
    titleSmall = TextStyle(
        fontFamily = InterFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        color = CoresApp.TextoPrincipal
    ),
    bodyLarge = TextStyle(
        fontFamily = InterFont,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        color = CoresApp.TextoPrincipal
    ),
    bodyMedium = TextStyle(
        fontFamily = InterFont,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        color = CoresApp.TextoPrincipal
    ),
    bodySmall = TextStyle(
        fontFamily = InterFont,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        color = CoresApp.TextoSecundario
    ),
    labelSmall = TextStyle(
        fontFamily = InterFont,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        color = CoresApp.TextoSecundario
    )
)

private val EsquemaEscuro = darkColorScheme(
    primary = CoresApp.AzulPrincipal,
    onPrimary = Color.White,
    secondary = CoresApp.AzulTitulo,
    background = CoresApp.Fundo,
    onBackground = CoresApp.TextoPrincipal,
    surface = CoresApp.Superficie,
    onSurface = CoresApp.TextoPrincipal,
    surfaceVariant = CoresApp.BotaoCaixa,
    onSurfaceVariant = CoresApp.TextoSecundario,
    outline = CoresApp.BordaSutil,
    error = CoresApp.VermelhoErro,
    errorContainer = CoresApp.VermelhoFundo,
    onErrorContainer = CoresApp.VermelhoErro
)

@Composable
fun OrganizadorGeladeiraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EsquemaEscuro,
        typography = TipografiaGela,
        content = content
    )
}
