package com.pontozf.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.pontozf.ui.Festa

private val EsquemaClaro = lightColorScheme(
    primary = AzulPrimario,
    onPrimary = Branco,
    primaryContainer = AzulContainer,
    onPrimaryContainer = AzulEscuro,
    secondary = AzulEscuro,
    onSecondary = Branco,
    tertiary = VerdeTrabalho,
    onTertiary = Branco,
    background = CinzaFundo,
    onBackground = TextoEscuro,
    surface = Branco,
    onSurface = TextoEscuro,
    surfaceVariant = AzulContainer,
    onSurfaceVariant = AzulEscuro
)

private val EsquemaEscuro = darkColorScheme(
    primary = AzulClaro,
    onPrimary = AzulEscuro,
    primaryContainer = AzulContainerEscuro,
    onPrimaryContainer = AzulClaro,
    secondary = AzulClaro,
    onSecondary = AzulEscuro,
    tertiary = VerdeClaro,
    onTertiary = FundoEscuro,
    background = FundoEscuro,
    onBackground = TextoClaro,
    surface = SuperficieEscura,
    onSurface = TextoClaro,
    surfaceVariant = AzulContainerEscuro,
    onSurfaceVariant = AzulClaro
)

// Estilos comemorativos (semana antes da festa, ver Festa). Partem dos
// esquemas acima e trocam só as cores de destaque e o fundo: o verde de
// "trabalhando" e o vermelho de saída continuam com o mesmo significado.

/** Natal: vermelho com verde-pinheiro; à noite, fundo verde-escuro. */
private val NatalClaro = EsquemaClaro.copy(
    primary = Color(0xFFC62828),
    onPrimary = Branco,
    primaryContainer = Color(0xFFFFDAD6),
    onPrimaryContainer = Color(0xFF410002),
    secondary = Color(0xFF1B5E20),
    onSecondary = Branco,
    background = Color(0xFFFFF8F6),
    surfaceVariant = Color(0xFFFFDAD6),
    onSurfaceVariant = Color(0xFF5D1A16)
)
private val NatalEscuro = EsquemaEscuro.copy(
    primary = Color(0xFFFFB4AB),
    onPrimary = Color(0xFF690005),
    primaryContainer = Color(0xFF93000A),
    onPrimaryContainer = Color(0xFFFFDAD6),
    secondary = Color(0xFFA5D6A7),
    onSecondary = Color(0xFF0A3912),
    background = Color(0xFF0F1512),
    surface = Color(0xFF18201B),
    surfaceVariant = Color(0xFF3B2A28),
    onSurfaceVariant = Color(0xFFFFDAD6)
)

/** Halloween: abóbora com roxo; à noite, fundo roxo quase preto. */
private val HalloweenClaro = EsquemaClaro.copy(
    primary = Color(0xFFC2410C),
    onPrimary = Branco,
    primaryContainer = Color(0xFFFFDBC8),
    onPrimaryContainer = Color(0xFF3A0B00),
    secondary = Color(0xFF6A1B9A),
    onSecondary = Branco,
    background = Color(0xFFFFF6EE),
    surfaceVariant = Color(0xFFFFDBC8),
    onSurfaceVariant = Color(0xFF55200A)
)
private val HalloweenEscuro = EsquemaEscuro.copy(
    primary = Color(0xFFFFB68E),
    onPrimary = Color(0xFF552000),
    primaryContainer = Color(0xFF7A3000),
    onPrimaryContainer = Color(0xFFFFDBC8),
    secondary = Color(0xFFD7B8FF),
    onSecondary = Color(0xFF3F0F6E),
    background = Color(0xFF16101C),
    surface = Color(0xFF221A2B),
    surfaceVariant = Color(0xFF3A2A47),
    onSurfaceVariant = Color(0xFFE9D5FF)
)

/** Páscoa: lilás com rosa, em tons pastel. */
private val PascoaClaro = EsquemaClaro.copy(
    primary = Color(0xFF7E57C2),
    onPrimary = Branco,
    primaryContainer = Color(0xFFEADDFF),
    onPrimaryContainer = Color(0xFF25005A),
    secondary = Color(0xFFA43C6E),
    onSecondary = Branco,
    background = Color(0xFFF8F4FF),
    surfaceVariant = Color(0xFFEADDFF),
    onSurfaceVariant = Color(0xFF3B2A5C)
)
private val PascoaEscuro = EsquemaEscuro.copy(
    primary = Color(0xFFD0BCFF),
    onPrimary = Color(0xFF381E72),
    primaryContainer = Color(0xFF4F378B),
    onPrimaryContainer = Color(0xFFEADDFF),
    secondary = Color(0xFFFFB0CF),
    onSecondary = Color(0xFF5E1138),
    background = Color(0xFF15121C),
    surface = Color(0xFF201B29),
    surfaceVariant = Color(0xFF3A3150),
    onSurfaceVariant = Color(0xFFEADDFF)
)

/** Festa em andamento (ou null num dia comum), para títulos, textos e animações. */
val LocalFesta = staticCompositionLocalOf<Festa?> { null }

@Composable
fun PontoZFTheme(
    temaEscuro: Boolean = isSystemInDarkTheme(),
    festa: Festa? = null,
    content: @Composable () -> Unit
) {
    val esquema = when (festa) {
        Festa.NATAL -> if (temaEscuro) NatalEscuro else NatalClaro
        Festa.HALLOWEEN -> if (temaEscuro) HalloweenEscuro else HalloweenClaro
        Festa.PASCOA -> if (temaEscuro) PascoaEscuro else PascoaClaro
        null -> if (temaEscuro) EsquemaEscuro else EsquemaClaro
    }
    CompositionLocalProvider(LocalFesta provides festa) {
        MaterialTheme(
            colorScheme = esquema,
            typography = Typography(),
            content = content
        )
    }
}
