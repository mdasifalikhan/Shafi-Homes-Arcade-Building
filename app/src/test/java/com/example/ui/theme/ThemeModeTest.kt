package com.example.ui.theme

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.SocietyRole
import com.example.data.model.UserProfile
import com.example.ui.screens.ProfileSheet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ThemeModeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `theme preferences defaults to system and persists dark and light choices`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = ThemePreferences(context)
        assertEquals(AppThemeMode.SYSTEM, prefs.getThemeMode())

        prefs.setThemeMode(AppThemeMode.DARK)
        assertEquals(AppThemeMode.DARK, ThemePreferences(context).getThemeMode())

        prefs.setThemeMode(AppThemeMode.LIGHT)
        assertEquals(AppThemeMode.LIGHT, ThemePreferences(context).getThemeMode())
    }

    @Test
    fun `civic nest theme switches color scheme and LocalIsDarkTheme`() {
        var observedBg = AlabasterBg
        var observedIsDark = false

        composeTestRule.setContent {
            var dark by remember { mutableStateOf(false) }
            CivicNestTheme(darkTheme = dark) {
                observedBg = MaterialTheme.colorScheme.background
                observedIsDark = LocalIsDarkTheme.current
                androidx.compose.material3.Button(
                    onClick = { dark = !dark },
                    modifier = Modifier.testTag("toggle_theme_btn")
                ) {
                    androidx.compose.material3.Text("Toggle")
                }
            }
        }

        composeTestRule.waitForIdle()
        assertEquals(AlabasterBg, observedBg)
        assertFalse(observedIsDark)

        composeTestRule.onNodeWithTag("toggle_theme_btn").performClick()
        composeTestRule.waitForIdle()
        assertEquals(ObsidianBg, observedBg)
        assertTrue(observedIsDark)
    }

    @Test
    fun `profile sheet displays theme mode chips and updates selection`() {
        var selectedMode = AppThemeMode.SYSTEM

        composeTestRule.setContent {
            var currentMode by remember { mutableStateOf(AppThemeMode.SYSTEM) }
            CivicNestTheme(darkTheme = currentMode == AppThemeMode.DARK) {
                ProfileSheet(
                    profile = UserProfile(
                        societyName = "Shafi Homes Arcade",
                        residentName = "Mohammad Asif",
                        unitLabel = "Tower A - 302",
                        activeRole = SocietyRole.RESIDENT.name
                    ),
                    themeMode = currentMode,
                    onSelectThemeMode = { mode ->
                        currentMode = mode
                        selectedMode = mode
                    },
                    onDismiss = {},
                    onSaveProfile = { _, _, _, _, _ -> },
                    onOpenPrivacyPolicy = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_theme_section").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("theme_mode_system").assertIsSelected()

        composeTestRule.onNodeWithTag("theme_mode_dark").performClick()
        composeTestRule.waitForIdle()
        assertEquals(AppThemeMode.DARK, selectedMode)
        composeTestRule.onNodeWithTag("theme_mode_dark").assertIsSelected()

        composeTestRule.onNodeWithTag("theme_mode_light").performClick()
        composeTestRule.waitForIdle()
        assertEquals(AppThemeMode.LIGHT, selectedMode)
        composeTestRule.onNodeWithTag("theme_mode_light").assertIsSelected()
    }
}
