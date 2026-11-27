package com.example.nudgev1

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TourTest {

    @get:Rule
    val compose = createComposeRule()

    private val steps = appTourSteps("Jose")
    private var step by mutableIntStateOf(0)
    private var finished = false

    private fun showTour() {
        compose.setContent {
            NudgeTheme(ThemeMode.LIGHT) {
                CompositionLocalProvider(LocalTour provides TourState()) {
                    if (!finished) {
                        TourOverlay(
                            steps = steps,
                            step = step,
                            onNext = { if (step == steps.lastIndex) finished = true else step++ },
                            onBack = { if (step > 0) step-- },
                            onSkip = { finished = true }
                        )
                    }
                }
            }
        }
    }

    @Test
    fun startsWithAPersonalWelcome() {
        showTour()
        compose.onNodeWithText("Welcome to Nudge, Jose!").assertIsDisplayed()
        compose.onNodeWithText("Skip").assertIsDisplayed()
    }

    @Test
    fun nextWalksThroughEveryStepThenFinishes() {
        showTour()
        repeat(steps.lastIndex) {
            compose.onNodeWithText(steps[step].title).assertIsDisplayed()
            compose.onNodeWithText("Next").performClick()
            compose.waitForIdle()
        }
        assertEquals(steps.lastIndex, step)
        compose.onNodeWithText("Your space").assertIsDisplayed()
        compose.onNodeWithText("Skip").assertDoesNotExist()
        compose.onNodeWithText("Let's go").performClick()
        compose.waitForIdle()
        assertTrue(finished)
    }

    @Test
    fun skipEndsTheTourRightAway() {
        showTour()
        compose.onNodeWithText("Next").performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Skip").performClick()
        compose.waitForIdle()
        assertTrue(finished)
        assertEquals(1, step)
    }

    @Test
    fun tourCoversTheMainFeatures() {
        val titles = steps.map { it.title }
        listOf("Add a task", "All your tasks", "Your schedule", "Meet Nudgy", "Focus timer", "Your space")
            .forEach { assertTrue("missing step: $it", it in titles) }
    }
}
