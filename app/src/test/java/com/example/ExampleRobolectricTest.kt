package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.auth.PhoneSessionStore
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [23])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `app identity and version 6_0_1 are configured`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("SYED VEO KING", context.getString(R.string.app_name))
        assertEquals("6.0.1", BuildConfig.VERSION_NAME)
        assertEquals(601, BuildConfig.VERSION_CODE)
    }

    @Test
    @Config(sdk = [23])
    fun `android 6_0_1 launches splash then auth without crash`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        PhoneSessionStore.clearSession(context)

        composeTestRule.onNodeWithTag("royal_splash_screen").assertIsDisplayed()
        composeTestRule.mainClock.advanceTimeBy(2200L)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("phone_number_input").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [23])
    fun `android 6_0_1 full navigation flow works without crash or blank screen`() {
        composeTestRule.mainClock.advanceTimeBy(2200L)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("phone_number_input").performTextInput("03001234567")
        composeTestRule.onNodeWithTag("phone_login_button").performClick()
        composeTestRule.waitUntil(timeoutMillis = 6000L) {
            composeTestRule.onAllNodes(hasTestTag("royal_brand_header"))
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeTestRule.onNodeWithTag("royal_brand_header").assertIsDisplayed()
        composeTestRule.onNodeWithTag("generate_video_button").performScrollTo().assertIsDisplayed()

        // Navigate across Templates, My Videos, Plans, and Menu without crash
        composeTestRule.onNodeWithTag("bottom_tab_templates").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("bottom_tab_my_videos").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("bottom_tab_plans").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("bottom_tab_menu").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("menu_admin_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("about_developer_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("about_back_button").assertIsDisplayed()
    }

    @Test
    @Config(sdk = [33])
    fun `android 13 launches splash cleanly without crash`() {
        composeTestRule.onNodeWithTag("royal_splash_screen").assertIsDisplayed()
    }
}
