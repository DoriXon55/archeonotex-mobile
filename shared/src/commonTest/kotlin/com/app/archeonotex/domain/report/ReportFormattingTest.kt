@file:OptIn(ExperimentalTime::class)

package com.app.archeonotex.domain.report

import kotlinx.datetime.TimeZone
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.ExperimentalTime
import kotlin.time.Instant


class ReportFormattingTest {

    @Test
    fun f1ConsecutivePhotoNumbersAreJoinedIntoRanges() {
        assertEquals(EMPTY, formatPhotoRefs(emptyList()))
        assertEquals("fot. 3", formatPhotoRefs(listOf(3)))
        assertEquals("fot. 1, 2", formatPhotoRefs(listOf(1, 2)))
        assertEquals("fot. 1–3, 5, 7, 8", formatPhotoRefs(listOf(1, 2, 3, 5, 7, 8)))
        assertEquals("fot. 1–3, 5", formatPhotoRefs(listOf(5, 3, 1, 2)))
    }

    @Test
    fun f2AzpNumberIsAreaSlashNumberOrDashWhenThereIsNoArea() {
        assertEquals("17-45/80", formatAzp("17-45", "80"))
        assertEquals("17-45", formatAzp(" 17-45 ", null))
        assertEquals(EMPTY, formatAzp(null, "80"))
        assertEquals(EMPTY, formatAzp(" ", "80"))
    }

    @Test
    fun f3CoordinatesHaveFiveDecimalsAndHemisphereLetters() {
        assertEquals("50,06470° N, 19,94500° E", formatCoordinates(50.0647, 19.945))
        assertEquals("33,50000° S, 70,25000° W", formatCoordinates(-33.5, -70.25))
        assertEquals(EMPTY, formatCoordinates(null, 19.945))
    }

    @Test
    fun f4DatesAreShownInThePhoneTimeZone() {
        val warsaw = TimeZone.of("Europe/Warsaw")
        val lateEvening = Instant.parse("2026-11-01T23:30:00Z") // w Polsce to już 2 listopada, 0:30

        assertEquals("02.11.2026", lateEvening.toDateText(warsaw))
        assertEquals("01.11.2026", lateEvening.toDateText(TimeZone.UTC))
        assertEquals("02.11.2026 00:30", lateEvening.toDateTimeText(warsaw))
        assertEquals("02.11.2026", formatPeriod(lateEvening, lateEvening, warsaw))
        assertEquals("01.11.2026 – 02.11.2026", formatPeriod(Instant.parse("2026-11-01T08:00:00Z"), lateEvening, warsaw))
    }
}