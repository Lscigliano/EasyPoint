package com.pontozf.ui

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pontozf.data.Ponto
import kotlinx.coroutines.delay
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

private val FormatoDataCurta = DateTimeFormatter.ofPattern("dd/MM/yyyy (EEE)", LocalePtBr)
private val FormatoMes = DateTimeFormatter.ofPattern("MMMM 'de' yyyy", LocalePtBr)
private val FormatoDiaMes = DateTimeFormatter.ofPattern("dd/MM", LocalePtBr)

/**
 * Monta o texto do mês e abre o menu de compartilhar do Android
 * (WhatsApp, e-mail, salvar em arquivo etc.).
 */
private fun exportarMes(contexto: Context, mes: YearMonth, porDia: Map<LocalDate, List<Ponto>>) {
    val nomeMes = mes.format(FormatoMes).replaceFirstChar { it.uppercase(LocalePtBr) }
    val texto = buildString {
        appendLine("Zé Point — $nomeMes")
        appendLine()
        porDia.toSortedMap(compareBy { it }).forEach { (data, pontosDoDia) ->
            val horarios = pontosDoDia.sortedBy { it.timestamp }
                .joinToString(" | ") { it.timestamp.paraHora() }
            appendLine("${data.format(FormatoDiaMes)}: $horarios (${totalTrabalhado(pontosDoDia).formatar()})")
        }
        val totalDoMes = porDia.values
            .fold(java.time.Duration.ZERO) { acc, dia -> acc + totalTrabalhado(dia) }
        appendLine()
        appendLine("Total do mês: ${totalDoMes.formatar()}")
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Zé Point — $nomeMes")
        putExtra(Intent.EXTRA_TEXT, texto)
    }
    contexto.startActivity(Intent.createChooser(intent, "Exportar $nomeMes"))
}

/**
 * Lista de todos os pontos agrupados por mês, do mais recente ao mais antigo.
 * Meses sem nenhum registro não aparecem (ex.: férias).
 */
@Composable
fun ConteudoHistorico(pontos: List<Ponto>, metaSemanalMs: Long, modifier: Modifier = Modifier) {
    val contexto = LocalContext.current

    // Atualiza a contagem da semana a cada 30s, para somar o turno em aberto hoje.
    var agora by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            agora = System.currentTimeMillis()
            delay(30_000)
        }
    }

    // Semana atual de segunda a domingo; hoje conta também o turno em andamento.
    val hoje = agora.paraDataLocal()
    val inicioSemana = hoje.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val fimSemana = inicioSemana.plusDays(6)
    val diasDaSemana = pontos
        .groupBy { it.timestamp.paraDataLocal() }
        .filterKeys { !it.isBefore(inicioSemana) && !it.isAfter(fimSemana) }
    val totalDaSemana = diasDaSemana.entries.fold(Duration.ZERO) { acc, (data, doDia) ->
        acc + (if (data == hoje) trabalhadoComAndamento(doDia, agora) else totalTrabalhado(doDia))
    }

    val porMes = pontos
        .groupBy { YearMonth.from(it.timestamp.paraDataLocal()) }
        .toSortedMap(compareByDescending { it })

    if (porMes.isEmpty()) {
        Column(
            modifier = modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                Icons.Default.History,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Nenhum ponto registrado ainda.",
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp)
    ) {
        item(key = "semana") {
            CartaoSemana(
                inicio = inicioSemana,
                fim = fimSemana,
                total = totalDaSemana,
                metaMs = metaSemanalMs,
                diasRegistrados = diasDaSemana.size
            )
        }

        porMes.forEach { (mes, pontosDoMes) ->
            val porDia = pontosDoMes
                .groupBy { it.timestamp.paraDataLocal() }
                .toSortedMap(compareByDescending { it })
            val totalDoMes = porDia.values
                .fold(java.time.Duration.ZERO) { acc, dia -> acc + totalTrabalhado(dia) }

            item(key = "mes-$mes") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            mes.format(FormatoMes).replaceFirstChar { it.uppercase(LocalePtBr) },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            if (porDia.size == 1) "1 dia registrado" else "${porDia.size} dias registrados",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                    }
                    Text(
                        totalDoMes.formatar(),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(onClick = { exportarMes(contexto, mes, porDia) }) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = "Exportar mês",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            porDia.forEach { (data, pontosDoDia) ->
                item(key = "dia-$data") {
                    CartaoDia(data = data, pontosDoDia = pontosDoDia.sortedBy { it.timestamp })
                }
            }
        }
    }
}

/**
 * Horas trabalhadas na semana atual, comparadas com a meta da semana
 * ([metaMs]: soma das jornadas do horário de trabalho, 42h no padrão).
 */
@Composable
private fun CartaoSemana(inicio: LocalDate, fim: LocalDate, total: Duration, metaMs: Long, diasRegistrados: Int) {
    val corSuave = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
    val acimaDaMetaMs = total.toMillis() - metaMs
    val dias = when (diasRegistrados) {
        0 -> "Nenhum dia registrado ainda"
        1 -> "1 dia registrado"
        else -> "$diasRegistrados dias registrados"
    }
    val resumo = if (acimaDaMetaMs > 0) {
        "$dias • ${Duration.ofMillis(acimaDaMetaMs).formatar()} acima da meta"
    } else {
        dias
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Semana atual",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "${inicio.format(FormatoDiaMes)} a ${fim.format(FormatoDiaMes)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = corSuave
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    total.formatar(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "de ${Duration.ofMillis(metaMs).formatar()}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = corSuave,
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = {
                    if (metaMs > 0) (total.toMillis().toFloat() / metaMs).coerceIn(0f, 1f) else 1f
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Text(resumo, style = MaterialTheme.typography.bodySmall, color = corSuave)
        }
    }
}

@Composable
private fun CartaoDia(data: LocalDate, pontosDoDia: List<Ponto>) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    data.format(FormatoDataCurta).replaceFirstChar { it.uppercase(LocalePtBr) },
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    totalTrabalhado(pontosDoDia).formatar(),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                pontosDoDia.joinToString("  •  ") { it.timestamp.paraHora() },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}
