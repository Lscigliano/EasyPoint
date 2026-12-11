package com.pontozf

import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val FormatoHorario = DateTimeFormatter.ofPattern("HH:mm")

/**
 * Horário de um dia de trabalho: Entrada, Saída almoço, Retorno almoço e Saída.
 *
 * Define a jornada do dia (soma dos dois turnos) e a duração do turno da
 * manhã. As previsões contam pela duração a partir da entrada batida (entrou
 * 07:50 num dia de 8h30 → fim previsto 17:35), e o intervalo usado nelas vem
 * da opção "Ajuste de intervalo" em Ajustes, não do almoço daqui.
 */
data class HorarioDia(
    val entrada: LocalTime,
    val saidaAlmoco: LocalTime,
    val retornoAlmoco: LocalTime,
    val saida: LocalTime
) {
    val horarios: List<LocalTime> get() = listOf(entrada, saidaAlmoco, retornoAlmoco, saida)

    val turnoManhaMs: Long get() = Duration.between(entrada, saidaAlmoco).toMillis()

    val jornadaMs: Long get() = turnoManhaMs + Duration.between(retornoAlmoco, saida).toMillis()

    /** Os 4 horários em ordem crescente, dentro do mesmo dia. */
    val valido: Boolean get() = horarios.zipWithNext().all { (a, b) -> b.isAfter(a) }

    companion object {
        /** Monta a partir dos 4 horários na ordem Entrada, Saída almoço, Retorno, Saída. */
        fun de(horarios: List<LocalTime>): HorarioDia? =
            if (horarios.size == 4) HorarioDia(horarios[0], horarios[1], horarios[2], horarios[3]) else null
    }
}

/**
 * Horário de trabalho da semana: um [HorarioDia] por dia da semana, ou null
 * na folga.
 *
 * Quem nunca personalizou em Ajustes segue o [PADRAO]. Assim, mudar o padrão
 * numa versão nova do app atualiza todo mundo que não personalizou; quem
 * personalizou mantém o seu até tocar em "Restaurar padrão".
 */
data class HorarioSemanal(val dias: Map<DayOfWeek, HorarioDia?>) {

    fun doDia(dia: DayOfWeek): HorarioDia? = dias[dia]

    fun doDia(data: LocalDate): HorarioDia? = dias[data.dayOfWeek]

    fun comDia(dia: DayOfWeek, horario: HorarioDia?): HorarioSemanal = HorarioSemanal(dias + (dia to horario))

    /** Soma das jornadas da semana (meta semanal). */
    val metaSemanalMs: Long get() = dias.values.sumOf { it?.jornadaMs ?: 0L }

    /** Texto salvo no DataStore: 7 dias (segunda a domingo) separados por ";", "-" na folga. */
    fun codificar(): String = DayOfWeek.values().joinToString(";") { dia ->
        dias[dia]?.horarios?.joinToString(",") { it.format(FormatoHorario) } ?: "-"
    }

    companion object {
        private val SEGUNDA_A_QUINTA = HorarioDia(
            LocalTime.of(7, 45), LocalTime.of(12, 0), LocalTime.of(13, 15), LocalTime.of(17, 30)
        )
        private val SEXTA = HorarioDia(
            LocalTime.of(7, 45), LocalTime.of(12, 0), LocalTime.of(13, 15), LocalTime.of(17, 0)
        )

        /** Horário sugerido ao transformar uma folga em dia de trabalho. */
        val DIA_PADRAO: HorarioDia = SEGUNDA_A_QUINTA

        /**
         * Horário padrão: segunda a quinta 07:45–12:00–13:15–17:30 (8h30),
         * sexta 07:45–12:00–13:15–17:00 (8h), sábado e domingo de folga — 42h
         * na semana.
         */
        val PADRAO = HorarioSemanal(
            mapOf<DayOfWeek, HorarioDia?>(
                DayOfWeek.MONDAY to SEGUNDA_A_QUINTA,
                DayOfWeek.TUESDAY to SEGUNDA_A_QUINTA,
                DayOfWeek.WEDNESDAY to SEGUNDA_A_QUINTA,
                DayOfWeek.THURSDAY to SEGUNDA_A_QUINTA,
                DayOfWeek.FRIDAY to SEXTA,
                DayOfWeek.SATURDAY to null,
                DayOfWeek.SUNDAY to null
            )
        )

        /** Lê o texto de [codificar]; null se estiver corrompido (aí vale o padrão). */
        fun decodificar(texto: String): HorarioSemanal? = try {
            val partes = texto.split(";")
            if (partes.size != 7) {
                null
            } else {
                val dias = DayOfWeek.values().zip(partes).associate { (dia, parte) ->
                    dia to (if (parte == "-") null else lerDia(parte))
                }
                HorarioSemanal(dias)
            }
        } catch (_: Exception) {
            null
        }

        private fun lerDia(parte: String): HorarioDia {
            val horario = HorarioDia.de(parte.split(",").map { LocalTime.parse(it) })
                ?: throw IllegalArgumentException("Horário incompleto: $parte")
            require(horario.valido) { "Horários fora de ordem: $parte" }
            return horario
        }
    }
}

/** Duração curta para textos: 8h30, 8h, 42h, 1h15. */
fun rotuloDuracao(ms: Long): String {
    val minutos = ms / 60_000
    return if (minutos % 60 == 0L) "${minutos / 60}h" else "%dh%02d".format(minutos / 60, minutos % 60)
}
