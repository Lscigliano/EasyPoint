package com.pontozf.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pontozf.HorarioDia
import com.pontozf.MAXIMO_PONTOS_DIA
import com.pontozf.data.Ponto

/**
 * Tolerância de 10 minutos em torno do fim da jornada, nos dois sentidos:
 * - Saída até 10 min antes de completar a jornada conta como jornada completa
 *   (sem previsões, chip "Jornada concluída" e sem aviso de fim).
 * - Hora extra só conta a partir de 10 min além da jornada ([horaExtra]).
 * As previsões continuam mirando a jornada inteira.
 */
internal const val TOLERANCIA_SAIDA_MS = 10 * 60 * 1000L

/**
 * A jornada do dia ([jornadaMs], 0 na folga) está cumprida, considerando a
 * tolerância de saída.
 */
internal fun jornadaCumprida(trabalhadoMs: Long, jornadaMs: Long): Boolean =
    trabalhadoMs >= jornadaMs - TOLERANCIA_SAIDA_MS

/**
 * Hora extra do dia: só conta quando o trabalhado passa da jornada em pelo
 * menos 10 minutos (a tolerância de saída) e, daí em diante, conta inteira.
 * Ex.: jornada 07:45–12:00–13:15–17:30 → saindo 17:39 não há hora extra;
 * saindo 17:40, 10 min; saindo 17:45, 15 min. Na folga ([jornadaMs] 0) não
 * há jornada a cumprir: todo o trabalhado é hora extra.
 */
internal fun horaExtra(trabalhadoMs: Long, jornadaMs: Long): Long {
    if (jornadaMs == 0L) return trabalhadoMs
    val excesso = trabalhadoMs - jornadaMs
    return if (excesso >= TOLERANCIA_SAIDA_MS) excesso else 0L
}

internal sealed interface ItemLinha {
    data class Registro(val ponto: Ponto, val entrada: Boolean, val destaque: Boolean) : ItemLinha
    data class Trecho(val texto: String) : ItemLinha
    data class Previsao(val timestamp: Long, val rotulo: String, val entrada: Boolean) : ItemLinha
}

private fun formatarHm(ms: Long): String {
    val minutos = ms / 60_000
    return "%02dh %02dm".format(minutos / 60, minutos % 60)
}

/** Horas trabalhadas até [agora], incluindo o turno em aberto. */
internal fun trabalhadoComAndamento(pontosHoje: List<Ponto>, agora: Long): java.time.Duration {
    val ordenados = pontosHoje.sortedBy { it.timestamp }
    var total = totalTrabalhado(ordenados).toMillis()
    if (ordenados.size % 2 == 1) {
        total += (agora - ordenados.last().timestamp).coerceAtLeast(0)
    }
    return java.time.Duration.ofMillis(total)
}

/** Horário previsto para o fim da jornada, ou null se concluída/sem registros. */
internal fun previsaoFimDaJornada(pontosHoje: List<Ponto>, intervaloMs: Long, horario: HorarioDia?, agora: Long): Long? =
    montarLinhaDoTempo(pontosHoje, intervaloMs, horario, agora)
        .filterIsInstance<ItemLinha.Previsao>()
        .lastOrNull()
        ?.timestamp

/**
 * Monta a linha do tempo do dia: os pontos batidos, a duração de cada
 * turno/intervalo entre eles e as previsões (cinza) do restante da jornada.
 *
 * As previsões contam pela duração a partir dos pontos batidos: o turno da
 * manhã e a jornada vêm do horário do dia ([horario], configurado em Ajustes)
 * e o intervalo vem da opção "Ajuste de intervalo" ([intervaloMs]: 1h01, 1h15
 * ou 1h30). Na folga ([horario] null) não há previsões: tudo é hora extra.
 * Com os 4 pontos batidos o dia está encerrado e também não há previsões,
 * mesmo que a saída tenha sido antes de completar a jornada.
 *
 * [agora] serve para o intervalo que passou do configurado: o retorno previsto
 * vira o horário atual e o fim da jornada anda junto com o relógio.
 */
internal fun montarLinhaDoTempo(
    pontosHoje: List<Ponto>,
    intervaloMs: Long,
    horario: HorarioDia?,
    agora: Long
): List<ItemLinha> {
    val ordenados = pontosHoje.sortedBy { it.timestamp }
    if (ordenados.isEmpty()) return emptyList()

    val itens = mutableListOf<ItemLinha>()
    ordenados.forEachIndexed { i, ponto ->
        if (i > 0) {
            val duracao = ponto.timestamp - ordenados[i - 1].timestamp
            val nome = if (i % 2 == 1) "Turno" else "Intervalo"
            itens += ItemLinha.Trecho("$nome de ${formatarHm(duracao)}")
        }
        itens += ItemLinha.Registro(
            ponto = ponto,
            entrada = i % 2 == 0,
            destaque = i == ordenados.lastIndex
        )
    }

    if (horario == null) return itens

    // Dia encerrado (Entrada, Saída almoço, Retorno almoço e Saída batidos):
    // o 5º ponto é bloqueado, então não há retorno nem fim a prever. Sem isso,
    // uma saída antecipada virava "intervalo" e disparava os avisos de saída.
    if (ordenados.size >= MAXIMO_PONTOS_DIA) return itens

    val jornadaMs = horario.jornadaMs
    val turnoManhaMs = horario.turnoManhaMs
    val ultimo = ordenados.last()
    val trabalhado = totalTrabalhado(ordenados).toMillis()
    val trabalhando = ordenados.size % 2 == 1

    if (trabalhando && ordenados.size == 1) {
        // Início da jornada: prevê intervalo e fim do dia.
        val saidaPrevista = ultimo.timestamp + turnoManhaMs
        val retornoPrevisto = saidaPrevista + intervaloMs
        val restante = jornadaMs - turnoManhaMs
        itens += ItemLinha.Trecho("Turno de ${formatarHm(turnoManhaMs)}")
        itens += ItemLinha.Previsao(saidaPrevista, "Previsão de saída para o intervalo", entrada = false)
        itens += ItemLinha.Trecho("Intervalo de ${formatarHm(intervaloMs)}")
        itens += ItemLinha.Previsao(retornoPrevisto, "Previsão de retorno do intervalo", entrada = true)
        itens += ItemLinha.Trecho("Turno de ${formatarHm(restante)}")
        itens += ItemLinha.Previsao(retornoPrevisto + restante, "Previsão de fim da jornada", entrada = false)
    } else if (trabalhando) {
        // Voltou do intervalo: prevê só o fim da jornada.
        val restante = jornadaMs - trabalhado
        if (restante > 0) {
            itens += ItemLinha.Trecho("Turno de ${formatarHm(restante)}")
            itens += ItemLinha.Previsao(ultimo.timestamp + restante, "Previsão de fim da jornada", entrada = false)
        }
    } else {
        // Saiu (intervalo ou fim do dia): se ainda falta jornada além da
        // tolerância de saída, assume intervalo; senão, o dia está fechado.
        val restante = jornadaMs - trabalhado
        if (!jornadaCumprida(trabalhado, jornadaMs)) {
            // Intervalo passou do configurado: o retorno mais cedo possível é
            // agora, e o fim previsto anda junto em vez de ficar no passado.
            val retornoConfigurado = ultimo.timestamp + intervaloMs
            val estendido = agora > retornoConfigurado
            val retornoPrevisto = if (estendido) agora else retornoConfigurado
            itens += ItemLinha.Trecho("Intervalo de ${formatarHm(retornoPrevisto - ultimo.timestamp)}")
            itens += ItemLinha.Previsao(
                retornoPrevisto,
                if (estendido) "Previsão de retorno (se voltar agora)" else "Previsão de retorno do intervalo",
                entrada = true
            )
            itens += ItemLinha.Trecho("Turno de ${formatarHm(restante)}")
            itens += ItemLinha.Previsao(retornoPrevisto + restante, "Previsão de fim da jornada", entrada = false)
        }
    }
    return itens
}

@Composable
internal fun LinhaDoTempoDia(itens: List<ItemLinha>) {
    Column(Modifier.fillMaxWidth()) {
        itens.forEachIndexed { i, item ->
            val primeiro = i == 0
            val ultimo = i == itens.lastIndex
            when (item) {
                is ItemLinha.Registro -> NoRegistro(item, primeiro, ultimo)
                is ItemLinha.Trecho -> TrechoDuracao(item.texto)
                is ItemLinha.Previsao -> NoPrevisao(item, ultimo)
            }
        }
    }
}

/** Linha com a coluna da esquerda (linha vertical + nó opcional) e o conteúdo à direita. */
@Composable
private fun LinhaComTrilha(
    primeiro: Boolean,
    ultimo: Boolean,
    no: (@Composable () -> Unit)?,
    conteudo: @Composable RowScope.() -> Unit
) {
    val corLinha = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.15f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .width(48.dp)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier
                    .width(2.dp)
                    .weight(1f)
                    .background(if (primeiro) Color.Transparent else corLinha)
            )
            no?.invoke()
            Box(
                Modifier
                    .width(2.dp)
                    .weight(1f)
                    .background(if (ultimo) Color.Transparent else corLinha)
            )
        }
        conteudo()
    }
}

@Composable
private fun NoRegistro(
    item: ItemLinha.Registro,
    primeiro: Boolean,
    ultimo: Boolean
) {
    val cor = if (item.entrada) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
    LinhaComTrilha(
        primeiro = primeiro,
        ultimo = ultimo,
        no = {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .then(
                        if (item.destaque) {
                            Modifier.border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                        } else {
                            Modifier
                        }
                    )
                    .padding(5.dp)
                    .clip(CircleShape)
                    .background(cor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (item.entrada) {
                        Icons.AutoMirrored.Filled.ArrowForward
                    } else {
                        Icons.AutoMirrored.Filled.ArrowBack
                    },
                    contentDescription = if (item.entrada) "Entrada" else "Saída",
                    tint = cor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                item.ponto.timestamp.paraHora(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun NoPrevisao(item: ItemLinha.Previsao, ultimo: Boolean) {
    val corCinza = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
    LinhaComTrilha(
        primeiro = false,
        ultimo = ultimo,
        no = {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(corCinza.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (item.entrada) {
                        Icons.AutoMirrored.Filled.ArrowForward
                    } else {
                        Icons.AutoMirrored.Filled.ArrowBack
                    },
                    contentDescription = null,
                    tint = corCinza,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp, top = 10.dp, bottom = 10.dp)
        ) {
            Text(
                item.timestamp.paraHora(),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = corCinza
            )
            Text(
                item.rotulo,
                style = MaterialTheme.typography.bodySmall,
                color = corCinza
            )
        }
    }
}

@Composable
private fun TrechoDuracao(texto: String) {
    LinhaComTrilha(primeiro = false, ultimo = false, no = null) {
        Text(
            texto,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            modifier = Modifier.padding(start = 12.dp, top = 14.dp, bottom = 14.dp)
        )
    }
}
