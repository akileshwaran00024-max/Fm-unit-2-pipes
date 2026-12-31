package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertTrue("Expected non-blank app_name", appName.isNotBlank())
    }

    @Test
    fun `study guide asset exists and is complete html`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val html = context.assets.open("ce25c12_unit2.html").bufferedReader().use { it.readText() }
        assertTrue("Expected DOCTYPE html", html.startsWith("<!DOCTYPE html>"))
        assertTrue("Expected closing html tag", html.trimEnd().endsWith("</html>"))
    }

    @Test
    fun `main screen renders top bar actions and webview`() {
        composeTestRule.onNodeWithTag("sections_menu_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("export_html_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("print_pdf_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("study_guide_webview").assertIsDisplayed()
    }
}
