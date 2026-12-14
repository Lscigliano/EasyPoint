package com.pontozf.ui

import android.provider.Settings
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/** Quantos dias antes da festa o estilo comemorativo começa (até o próprio dia). */
private const val DIAS_ANTES_DA_FESTA = 7L

/**
 * Datas comemorativas com estilo próprio — cores (ver PontoZFTheme), título,
 * contagem regressiva abaixo do relógio e emojis flutuando na aba Hoje — do
 * 7º dia antes da festa até o próprio dia. Ex.: Natal de 18 a 25/12.
 */
enum class Festa(
    /** Emoji do título e da contagem regressiva. */
    val emoji: String,
    /** "Amanhã é Natal!" */
    val nome: String,
    /** "Faltam 3 dias para o Natal" */
    val paraAFesta: String,
    /** Mensagem do próprio dia. */
    val saudacao: String,
    /** Emojis que flutuam na aba Hoje. */
    val particulas: List<String>,
    /** As partículas sobem (fantasmas, morcegos) em vez de cair (neve, flores). */
    val sobe: Boolean
) {
    NATAL("🎄", "Natal", "para o Natal", "🎅 Feliz Natal!", listOf("❄️", "❄️", "❄️", "✨"), sobe = false),
    HALLOWEEN("🎃", "Halloween", "para o Halloween", "👻 Feliz Halloween!", listOf("🦇", "👻", "🦇", "🎃"), sobe = true),
    PASCOA("🐰", "Páscoa", "para a Páscoa", "🐣 Feliz Páscoa!", listOf("🥚", "🌷", "🥚", "🐣"), sobe = false);

    /** Dia da festa no [ano]. */
    fun data(ano: Int): LocalDate = when (this) {
        NATAL -> LocalDate.of(ano, 12, 25)
        HALLOWEEN -> LocalDate.of(ano, 10, 31)
        PASCOA -> domingoDePascoa(ano)
    }

    /** Contagem regressiva para [hoje], ou null fora da semana da festa. */
    fun mensagem(hoje: LocalDate): String? {
        val dias = ChronoUnit.DAYS.between(hoje, data(hoje.year))
        return when {
            dias < 0 || dias > DIAS_ANTES_DA_FESTA -> null
            dias == 0L -> saudacao
            dias == 1L -> "$emoji Amanhã é $nome!"
            else -> "$emoji Faltam $dias dias $paraAFesta"
        }
    }

    companion object {
        /** A festa cuja semana inclui [hoje], ou null num dia comum. */
        fun doDia(hoje: LocalDate): Festa? = entries.firstOrNull { it.mensagem(hoje) != null }
    }
}

/** Domingo de Páscoa no calendário gregoriano (algoritmo de Meeus/Jones/Butcher). */
internal fun domingoDePascoa(ano: Int): LocalDate {
    val a = ano % 19
    val b = ano / 100
    val c = ano % 100
    val d = b / 4
    val e = b % 4
    val f = (b + 8) / 25
    val g = (b - f + 1) / 3
    val h = (19 * a + b - d - g + 15) % 30
    val i = c / 4
    val k = c % 4
    val l = (32 + 2 * e + 2 * i - h - k) % 7
    val m = (a + 11 * h + 22 * l) / 451
    val n = h + l - 7 * m + 114
    return LocalDate.of(ano, n / 31, n % 31 + 1)
}

/** Data de hoje que acompanha a virada do dia com o app aberto (confere a cada minuto). */
@Composable
fun rememberDataDeHoje(): State<LocalDate> {
    val hoje = remember { mutableStateOf(LocalDate.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000)
            hoje.value = LocalDate.now()
        }
    }
    return hoje
}

private class Particula(
    val emoji: String,
    /** Posição horizontal, em fração da largura. */
    val x: Float,
    /** Ponto de partida no ciclo (0..1), para não saírem todas juntas. */
    val fase: Float,
    /** Travessias da tela por segundo. */
    val velocidade: Float,
    /** Fase do balanço lateral, em radianos. */
    val balanco: Float,
    val tamanho: TextUnit
)

private const val QUANTIDADE_PARTICULAS = 16

/**
 * Emojis da festa flutuando pela tela: neve caindo no Natal, morcegos e
 * fantasmas subindo no Halloween, ovos e flores caindo na Páscoa. Fica atrás
 * do conteúdo e não intercepta toques. Não aparece com "Remover animações"
 * ligado no Android.
 */
@Composable
internal fun ParticulasFestivas(festa: Festa, modifier: Modifier = Modifier) {
    val contexto = LocalContext.current
    val animacoesLigadas = remember {
        Settings.Global.getFloat(contexto.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) > 0f
    }
    if (!animacoesLigadas) return

    val particulas = remember(festa) {
        val sorteio = Random(festa.ordinal)
        List(QUANTIDADE_PARTICULAS) { i ->
            Particula(
                emoji = festa.particulas[i % festa.particulas.size],
                x = sorteio.nextFloat(),
                fase = sorteio.nextFloat(),
                velocidade = 0.03f + sorteio.nextFloat() * 0.04f,
                balanco = sorteio.nextFloat() * 2f * PI.toFloat(),
                tamanho = (14 + sorteio.nextInt(12)).sp
            )
        }
    }

    // Tempo em segundos, lido só na fase de desenho: anima sem recompor a tela.
    var segundos by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val inicio = withFrameNanos { it }
        while (true) {
            withFrameNanos { segundos = (it - inicio) / 1_000_000_000f }
        }
    }

    BoxWithConstraints(modifier.clipToBounds()) {
        val largura = constraints.maxWidth.toFloat()
        val altura = constraints.maxHeight.toFloat()
        particulas.forEach { p ->
            Text(
                p.emoji,
                fontSize = p.tamanho,
                modifier = Modifier.graphicsLayer {
                    val margem = 48.dp.toPx()
                    val ciclo = (p.fase + segundos * p.velocidade) % 1f
                    val progresso = if (festa.sobe) 1f - ciclo else ciclo
                    translationY = progresso * (altura + 2 * margem) - margem
                    translationX = p.x * largura + sin(segundos * 0.8f + p.balanco) * 20.dp.toPx()
                    rotationZ = sin(segundos * 0.6f + p.balanco) * 25f
                    alpha = 0.5f
                }
            )
        }
    }
}
