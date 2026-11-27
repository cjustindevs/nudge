package com.example.nudgev1

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NavBarTest {

    @get:Rule
    val compose = createComposeRule()

    private var current by mutableStateOf("home")
    private var addTapped = false

    private fun showBar() {
        compose.setContent {
            NudgeTheme(ThemeMode.LIGHT) {
                NudgeBottomBar(
                    current = current,
                    showAdd = current in setOf("home", "tasks", "calendar"),
                    onNavigate = { current = it },
                    onAdd = { addTapped = true }
                )
            }
        }
    }

    @Test
    fun allFiveTabsAreShown() {
        showBar()
        listOf("Home", "Tasks", "Schedule", "Nudgy", "Me").forEach {
            compose.onNodeWithContentDescription(it).assertIsDisplayed()
        }
    }

    @Test
    fun tappingATabSelectsItsScreen() {
        showBar()
        mapOf("Tasks" to "tasks", "Schedule" to "calendar", "Nudgy" to "study", "Me" to "me", "Home" to "home")
            .forEach { (label, route) ->
                compose.onNodeWithContentDescription(label).performClick()
                compose.waitForIdle()
                assertEquals(route, current)
            }
    }

    @Test
    fun addButtonOpensNewTask() {
        showBar()
        compose.onNodeWithContentDescription("New task").performClick()
        compose.waitForIdle()
        assertTrue(addTapped)
    }

    @Test
    fun addButtonHiddenOnNudgyAndMe() {
        showBar()
        compose.onNodeWithContentDescription("Nudgy").performClick()
        compose.waitForIdle()
        compose.onNodeWithContentDescription("New task").assertDoesNotExist()
        compose.onNodeWithContentDescription("Me").performClick()
        compose.waitForIdle()
        compose.onNodeWithContentDescription("New task").assertDoesNotExist()
        compose.onNodeWithContentDescription("Tasks").performClick()
        compose.waitForIdle()
        compose.onNodeWithContentDescription("New task").assertIsDisplayed()
    }
}
