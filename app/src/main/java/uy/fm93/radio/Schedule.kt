package uy.fm93.radio

import java.time.DayOfWeek
import java.time.LocalTime

data class Program(
    val start: LocalTime,
    val end: LocalTime,
    val name: String,
    val description: String,
)

/**
 * Programación según https://fm93.uy/programacion.html.
 * La web no publica la grilla completa; si hay programas nuevos o fines de semana
 * con horarios propios, agregarlos en [forDay].
 *
 * Grandes Canciones (lunes a viernes, 14:00 a 17:00) se emite dentro de La Tarde de la 93.
 */
object Schedule {
    private val trasnoche = Program(LocalTime.MIDNIGHT, LocalTime.of(7, 0), "La Trasnoche de la 93", "Música para la madrugada")
    private val manana = Program(LocalTime.of(7, 0), LocalTime.of(12, 0), "La Mañana de la 93", "Para arrancar el día con buena música")
    private val noche = Program(LocalTime.of(19, 0), LocalTime.MAX, "La Noche de la 93", "Una selección que acompaña la llegada de la noche")

    private val weekday = listOf(
        trasnoche,
        manana,
        Program(LocalTime.of(12, 0), LocalTime.of(14, 0), "La Tarde de la 93", "Música todos los días"),
        Program(LocalTime.of(14, 0), LocalTime.of(17, 0), "Grandes Canciones", "Con Iván Rodríguez"),
        Program(LocalTime.of(17, 0), LocalTime.of(19, 0), "La Tarde de la 93", "Música todos los días"),
        noche,
    )

    private val weekend = listOf(
        trasnoche,
        manana,
        Program(LocalTime.of(12, 0), LocalTime.of(19, 0), "La Tarde de la 93", "Música todos los días"),
        noche,
    )

    fun forDay(day: DayOfWeek): List<Program> =
        if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) weekend else weekday

    fun current(now: LocalTime, day: DayOfWeek): Program? =
        forDay(day).firstOrNull { now >= it.start && now < it.end }

    /** Los próximos [count] programas de hoy después del actual. */
    fun next(now: LocalTime, day: DayOfWeek, count: Int): List<Program> =
        forDay(day).filter { it.start > now }.take(count)
}
