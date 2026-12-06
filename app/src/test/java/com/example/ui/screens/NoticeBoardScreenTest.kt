package com.example.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import com.example.data.model.Notice
import com.example.data.model.NoticeCategory
import com.example.data.model.SocietyRole
import com.example.data.model.UserProfile
import com.example.ui.SocietyDashboardState
import com.example.ui.theme.CivicNestTheme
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
class NoticeBoardScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val residentProfile = UserProfile(
        societyName = "Shafi Homes Arcade",
        residentName = "Zubair Ahmed",
        unitLabel = "Tower A - 101",
        activeRole = SocietyRole.RESIDENT.name
    )

    private val committeeProfile = UserProfile(
        societyName = "Shafi Homes Arcade",
        residentName = "Tariq Mahmood",
        unitLabel = "Tower A - 401",
        activeRole = SocietyRole.MANAGER.name
    )

    private val sampleNotices = listOf(
        Notice(
            id = "n_committee",
            title = "Water Tank Cleaning",
            content = "Tank cleaning on Saturday from 10 AM to 2 PM.",
            category = NoticeCategory.MAINTENANCE.name,
            author = "Managing Committee",
            authorUnit = "Society Office",
            authorRole = SocietyRole.MANAGER.name,
            isPinned = true,
            createdAtMillis = 1794000000000L
        ),
        Notice(
            id = "n_zubair",
            title = "Lost Bicycle Helmet",
            content = "Blue kids helmet left near Tower A lobby.",
            category = NoticeCategory.GENERAL.name,
            author = "Zubair Ahmed",
            authorUnit = "Tower A - 101",
            authorRole = SocietyRole.RESIDENT.name,
            isPinned = false,
            createdAtMillis = 1794001000000L
        )
    )

    @Test
    fun `resident can post notice with name and unit without login and delete only own notice`() {
        var postedTitle = ""
        var postedContent = ""
        var postedAuthor = ""
        var postedUnit = ""
        var postedPinned = true
        var deletedId = ""

        composeTestRule.setContent {
            CivicNestTheme {
                NoticeBoardScreen(
                    state = SocietyDashboardState(
                        profile = residentProfile,
                        notices = sampleNotices
                    ),
                    onPostNotice = { title, content, _, author, unit, pinned, _ ->
                        postedTitle = title
                        postedContent = content
                        postedAuthor = author
                        postedUnit = unit
                        postedPinned = pinned
                    },
                    onDeleteNotice = { id -> deletedId = id }
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("notice_board_identity_bar").assertIsDisplayed()
        composeTestRule.onNodeWithText("Posting as Zubair Ahmed (Tower A - 101)").assertIsDisplayed()

        // Resident sees delete icon ONLY on own notice, and NO pin icons
        composeTestRule.onNodeWithTag("delete_notice_n_committee").assertDoesNotExist()
        composeTestRule.onNodeWithTag("pin_notice_n_committee").assertDoesNotExist()
        composeTestRule.onNodeWithTag("notice_board_list")
            .performScrollToNode(hasTestTag("notice_card_n_zubair"))
        composeTestRule.onNodeWithTag("delete_notice_n_zubair").assertIsDisplayed()
        composeTestRule.onNodeWithTag("pin_notice_n_zubair").assertDoesNotExist()

        // Resident deletes own notice via confirmation dialog
        composeTestRule.onNodeWithTag("delete_notice_n_zubair").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("confirm_delete_notice_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals("n_zubair", deletedId)

        // Resident opens Post Notice sheet: cannot pin, pre-filled with own Name & Flat
        composeTestRule.onNodeWithTag("fab_post_notice").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("notice_pin_switch").assertDoesNotExist()
        composeTestRule.onNodeWithTag("notice_pin_restricted_info").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("notice_title_input").performTextInput("Evening Cricket Match")
        composeTestRule.onNodeWithTag("notice_content_input").performTextInput("Friendly society match at 5 PM in the courtyard.")
        composeTestRule.onNodeWithTag("submit_notice_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        assertEquals("Evening Cricket Match", postedTitle)
        assertEquals("Friendly society match at 5 PM in the courtyard.", postedContent)
        assertEquals("Zubair Ahmed", postedAuthor)
        assertEquals("Tower A - 101", postedUnit)
        assertFalse(postedPinned)
    }

    @Test
    fun `resident changing author name validates fields and surfaces save-as-profile option`() {
        var capturedSaveAsProfile = false
        var capturedAuthor = ""
        var capturedUnit = ""

        composeTestRule.setContent {
            CivicNestTheme {
                NoticeBoardScreen(
                    state = SocietyDashboardState(
                        profile = residentProfile,
                        notices = emptyList()
                    ),
                    onPostNotice = { _, _, _, author, unit, _, saveAsProfile ->
                        capturedAuthor = author
                        capturedUnit = unit
                        capturedSaveAsProfile = saveAsProfile
                    },
                    onDeleteNotice = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("fab_post_notice").performClick()
        composeTestRule.waitForIdle()

        // Blank unit validation
        composeTestRule.onNodeWithTag("notice_title_input").performTextInput("Diwali Meetup")
        composeTestRule.onNodeWithTag("notice_content_input").performTextInput("Celebration at rooftop terrace this Friday.")
        composeTestRule.onNodeWithTag("notice_author_name_input").performTextClearance()
        composeTestRule.onNodeWithTag("notice_author_name_input").performTextInput("Imran Khan")
        composeTestRule.onNodeWithTag("notice_author_unit_input").performTextClearance()
        composeTestRule.onNodeWithTag("submit_notice_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("notice_validation_error").performScrollTo().assertIsDisplayed()

        // Fill valid flat number and submit
        composeTestRule.onNodeWithTag("notice_author_unit_input").performTextInput("Tower B - 204")
        composeTestRule.onNodeWithTag("notice_save_profile_checkbox").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("submit_notice_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        assertEquals("Imran Khan", capturedAuthor)
        assertEquals("Tower B - 204", capturedUnit)
        assertTrue(capturedSaveAsProfile)
    }

    @Test
    fun `committee member can pin unpin and delete any notice`() {
        var toggledNoticeId = ""
        var toggledPinValue = false
        var submittedPinned = false

        composeTestRule.setContent {
            CivicNestTheme {
                NoticeBoardScreen(
                    state = SocietyDashboardState(
                        profile = committeeProfile,
                        notices = sampleNotices
                    ),
                    onPostNotice = { _, _, _, _, _, pinned, _ ->
                        submittedPinned = pinned
                    },
                    onDeleteNotice = {},
                    onTogglePinNotice = { id, pinned ->
                        toggledNoticeId = id
                        toggledPinValue = pinned
                    }
                )
            }
        }

        composeTestRule.waitForIdle()
        // Committee sees pin and delete buttons on ALL notices
        composeTestRule.onNodeWithTag("pin_notice_n_committee").assertIsDisplayed()
        composeTestRule.onNodeWithTag("delete_notice_n_committee").assertIsDisplayed()
        composeTestRule.onNodeWithTag("notice_board_list")
            .performScrollToNode(hasTestTag("notice_card_n_zubair"))
        composeTestRule.onNodeWithTag("pin_notice_n_zubair").assertIsDisplayed()
        composeTestRule.onNodeWithTag("delete_notice_n_zubair").assertIsDisplayed()

        composeTestRule.onNodeWithTag("pin_notice_n_zubair").performClick()
        composeTestRule.waitForIdle()
        assertEquals("n_zubair", toggledNoticeId)
        assertTrue(toggledPinValue)

        // Committee can toggle pin switch inside NewNoticeSheet
        composeTestRule.onNodeWithTag("fab_post_notice").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("notice_title_input").performTextInput("Lift Maintenance")
        composeTestRule.onNodeWithTag("notice_content_input").performTextInput("Tower B lift inspection tomorrow at 11 AM.")
        composeTestRule.onNodeWithTag("notice_pin_switch").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("submit_notice_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertTrue(submittedPinned)
    }
}
