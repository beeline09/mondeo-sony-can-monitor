package ru.mondeosonycan.adg.protocol

import java.util.Locale

/** Bodies of the frames sent to the cluster. The line ending is added by the transport. */
internal object Frames {

    private const val TEXT_LIMIT = 19

    fun modeOff() = "M0"

    fun modeCd() = "M2"

    fun modeRadio() = "M1"

    fun modeAux() = "M4"

    fun radioMode(band: RadioBand) = "RM${band.code}"

    /** Traffic announcement is also switched on while a navigation is running. */
    fun radioTrafficAnnouncement(enabled: Boolean) = "RT${if (enabled) 1 else 0}"

    fun radioStation(number: Int) = "RC$number"

    /** Below 76 MHz the cluster is told "76.00", as the original app did. */
    fun radioFrequency(frequency: Double) = if (frequency >= RadioState.FM_BAND_MIN_FREQUENCY) {
        "RFF$frequency"
    } else {
        "RFF76.00"
    }

    fun radioFrequencyMw(frequency: Int) = "RFA$frequency"

    fun mp3Track(number: Int) = "CN$number"

    fun mp3Tracks(count: Int) = "CC$count"

    /** Text frames carry up to 19 characters; an empty value is sent as the bare prefix. */
    fun mp3Text(prefix: String, value: String): String {
        val text = value.toConversText()
        return if (text.isBlank()) prefix else prefix + text.take(TEXT_LIMIT)
    }

    fun navigationEnabled(enabled: Boolean) = if (enabled) "NE1" else "NE0"

    fun navigationText(text: String) = if (text.isBlank()) "NT" else "NT$text"

    fun navigationArrow(index: Int) = "NA$index"

    fun navigationDistance(kilometers: Double) = "NB$kilometers"

    fun navigationFullDistance(value: Int) = "ND$value"

    fun navigationMode(showDistanceToAction: Boolean) = "NM${if (showDistanceToAction) 0 else 1}"

    /** RDS line of the cluster: the text, or the frequency in FM-AST below 76 MHz when there is nothing to show. */
    fun radioRds(band: RadioBand, frequency: Double, text: String): String = when {
        band == RadioBand.FM_AST && frequency < RadioState.FM_BAND_MIN_FREQUENCY && text.isBlank() ->
            String.format(Locale.US, "RR%.02fМГц", frequency)
        text.length > 1 -> "RR${text.toConversText()}"
        else -> "RR"
    }
}
