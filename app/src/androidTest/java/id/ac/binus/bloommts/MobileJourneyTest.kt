package id.ac.binus.bloommts

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class MobileJourneyTest {
    @get:Rule val ui = createEmptyComposeRule()

    private fun find(text: String, partial: Boolean = false): SemanticsNodeInteraction {
        val matcher = hasText(text, substring = partial)
        try {
            ui.waitUntil(30_000) { ui.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }
        } catch (failure: Throwable) {
            ui.onAllNodes(isRoot()).printToLog("BloomJourney")
            throw AssertionError("Missing screen text: $text", failure)
        }
        return ui.onAllNodes(matcher).onFirst()
    }

    private fun tap(text: String) = find(text).performClick()

    @Test fun personalizesSavesAndReloads() {
        assumeTrue(BuildConfig.BLOOM_API_BASE_URL == "http://127.0.0.1:3000")
        val auth = FirebaseAuth.getInstance()
        check(com.google.firebase.FirebaseApp.getInstance().options.projectId == "demo-bloom")
        auth.useEmulator("127.0.0.1", 9099)
        val email = "journey-" + UUID.randomUUID() + "@example.invalid"
        val password = UUID.randomUUID().toString()
        Tasks.await(auth.createUserWithEmailAndPassword(email, password), 30, TimeUnit.SECONDS)
        try {
            ActivityScenario.launch(MainActivity::class.java).use {
                find("What should we call you?")
                ui.onNode(hasSetTextAction()).performTextReplacement("Sky")
                tap("Continue")
                tap("Not yet")
                tap("Get Started")
                find("Hello, Sky!", true)
                tap("Calendar")
                find("Log period").performScrollTo().performClick()
                find("Save as ongoing").performScrollTo().performClick()
                find("Period Day")
                find("Edit period").performScrollTo().performClick()
                find("Save as ongoing")
                ui.onNodeWithTag("period-day-" + java.time.LocalDate.now()).performScrollTo().performClick()
                find("Save period").performScrollTo().performClick()
                ui.waitUntil(30_000) { ui.onAllNodesWithText("Save period").fetchSemanticsNodes().isEmpty() }
                find("Add Daily Log").performScrollTo().performClick()
                find("Daily Log")
                find("Light").performScrollTo().performClick()
                find("Calm").performScrollTo().performClick()
                find("Cramps").performScrollTo().performClick()
                ui.onNode(hasSetTextAction()).performTextReplacement("Morning check")
                find("Save Log").performScrollTo().performClick()
                find("Morning check").performScrollTo().assertIsDisplayed()
                tap("Learn")
                find("Bloom test lesson").performClick()
                find("Server content", true)
                find("Server summary")
                find("Self-Care")
                find("View Source").performScrollTo().assertIsDisplayed()
                ui.onNodeWithContentDescription("Back").performClick()
                tap("Me")
                find(email)
                tap("Edit Profile")
                find("Save Changes")
                ui.onAllNodes(hasSetTextAction()).onFirst().performTextReplacement("River")
                find("Save Changes").performScrollTo().performClick()
                ui.waitUntil(30_000) { ui.onAllNodesWithText("Save Changes").fetchSemanticsNodes().isEmpty() }
                find("River")
                find("Log Out").performScrollTo().performClick()
                find("Log out?")
                ui.onAllNodesWithText("Log Out").onLast().performClick()
                find("Sign in with Google")
                check(auth.currentUser == null)
            }
            Tasks.await(auth.signInWithEmailAndPassword(email, password), 30, TimeUnit.SECONDS)
            ActivityScenario.launch(MainActivity::class.java).use {
                find("Hello, River!", true)
                tap("Calendar")
                find("Period Day")
                find("Calm", true)
                find("Cramps", true)
                find("Morning check").performScrollTo().assertIsDisplayed()
                find("Edit Daily Log").performScrollTo().performClick()
                find("Save Log")
                ui.onNode(hasSetTextAction()).performTextReplacement("Evening check")
                find("Save Log").performScrollTo().performClick()
                find("Evening check").performScrollTo().assertIsDisplayed()
                find("Delete period").performScrollTo().performClick()
                find("Delete period?")
                tap("Delete")
                find("Regular Day")
                find("Evening check").performScrollTo().assertIsDisplayed()
                find("Delete daily log").performScrollTo().performClick()
                find("Delete daily log?")
                tap("Cancel")
                find("Delete daily log").performScrollTo().performClick()
                tap("Delete")
                find("Add Daily Log")
                ui.onNodeWithText("Evening check").assertDoesNotExist()
            }
        } finally {
            auth.signOut()
        }
    }
}
