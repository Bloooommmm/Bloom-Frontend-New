package id.ac.binus.bloommts.data.repository

import id.ac.binus.bloommts.data.model.*
import java.time.LocalDate
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class ApiModelsTest {
    private val date = LocalDate.of(2026, 2, 1)

    @Test fun datesAreCalendarDaysRegardlessOfDeviceTimeZone() {
        val json = JSONObject().put("id", "p").put("startDate", "2026-02-01T00:00:00.000Z")
            .put("endDate", JSONObject.NULL)
        assertEquals(PeriodRecord("p", date), json.period())
    }

    @Test fun profilePayloadDoesNotIncludeIdentityOrCompletion() {
        val user = UserProfile("id", "Sky", "a@example.invalid", date, true, 5, true)
        val data = user.payload()
        assertEquals(setOf("nickname", "hasStartedPeriod", "lastPeriodStart", "usualPeriodLength"), data.keys().asSequence().toSet())
        assertEquals(user, data.put("id", user.id).put("email", user.email).put("onboardingCompleted", true).profile())
    }

    @Test fun lessonMetadataOverridesSlugAndPreservesTheFirstParagraph() {
        val data = JSONObject().put("slug", "cramps").put("title", "Title").put("id", "1")
            .put("content", "## Heading\nBody").put("category", "MY_CYCLE")
            .put("description", "Summary").put("sourceUrl", "https://example.org/")
        assertEquals(LearnArticle("1", "Title", "Summary", LearnCategory.MY_CYCLE,
            "Heading\nBody", "https://example.org/"), data.lesson())
        val old = data.put("description", JSONObject.NULL).put("category", "UNKNOWN")
            .put("sourceUrl", "javascript:alert(1)").lesson()
        assertEquals("Heading", old.description)
        assertEquals("Body", old.content)
        assertEquals("", old.sourceUrl)
        assertEquals(LearnCategory.BODY_FEELINGS, old.category)
    }

    @Test fun emptyAndFullLogsRoundTrip() {
        for (log in listOf(DailyLog(date), DailyLog(date, Flow.LIGHT),
            DailyLog(date, Flow.MEDIUM, Mood.entries.toSet(), Symptom.entries.toSet(), "test"))) {
            assertEquals(log, log.payload().log())
        }
        assertTrue(DailyLog(date, Flow.LIGHT).hasDailyLog)
    }
}
