package com.example.myapplication.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.theme.MyApplicationTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ImeFieldGroupTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun setContent(
        imeHeight: () -> Dp,
        focusRequester: FocusRequester,
    ) {
        composeRule.setContent {
            MyApplicationTheme {
                val viewport = (600.dp - imeHeight()).coerceAtLeast(0.dp)
                CompositionLocalProvider(LocalImeHeight provides imeHeight()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(viewport)
                            .testTag("viewport"),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                        ) {
                            Spacer(Modifier.height(300.dp))
                            ImeAwareFieldGroup(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    AppOutlinedTextField(
                                        value = "",
                                        onValueChange = {},
                                        singleLine = true,
                                        modifier = Modifier
                                            .weight(1f)
                                            .focusRequester(focusRequester)
                                            .testTag("ime_field"),
                                    )
                                    Button(
                                        onClick = {},
                                        modifier = Modifier.testTag("ime_button"),
                                    ) {
                                        Text("Add")
                                    }
                                }
                            }
                            Spacer(Modifier.height(300.dp))
                        }
                    }
                }
            }
        }
    }

    private fun isDisplayed(tag: String): Boolean = runCatching {
        composeRule.onNodeWithTag(tag, useUnmergedTree = true).assertIsDisplayed()
    }.isSuccess

    private fun boundsInsideViewport(tag: String): Boolean {
        val viewport = composeRule
            .onNodeWithTag("viewport", useUnmergedTree = true)
            .fetchSemanticsNode()
            .boundsInRoot
        val bounds = composeRule
            .onNodeWithTag(tag, useUnmergedTree = true)
            .fetchSemanticsNode()
            .boundsInRoot
        return bounds.height > 0f &&
            bounds.top >= viewport.top - 1f &&
            bounds.bottom <= viewport.bottom + 1f
    }

    private fun assertGroupInsideViewport() {
        assertTrue("field is not displayed", isDisplayed("ime_field"))
        assertTrue("button is not displayed", isDisplayed("ime_button"))
        assertTrue("field is outside viewport", boundsInsideViewport("ime_field"))
        assertTrue("button is outside viewport", boundsInsideViewport("ime_button"))
    }

    @Test
    fun focusedGroupScrollsIntoViewWhenImeHeightGrows() {
        var imeHeight by mutableStateOf(0.dp)
        val focusRequester = FocusRequester()
        setContent({ imeHeight }, focusRequester)

        composeRule.runOnIdle { focusRequester.requestFocus() }
        composeRule.waitForIdle()
        assertGroupInsideViewport()

        composeRule.runOnIdle { imeHeight = 450.dp }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            isDisplayed("ime_field") &&
                isDisplayed("ime_button") &&
                boundsInsideViewport("ime_field") &&
                boundsInsideViewport("ime_button")
        }
        assertGroupInsideViewport()
    }

    @Test
    fun groupScrollsWhenImeAlreadyOpenAndFieldReceivesFocus() {
        var imeHeight by mutableStateOf(450.dp)
        val focusRequester = FocusRequester()
        setContent({ imeHeight }, focusRequester)

        composeRule.runOnIdle { focusRequester.requestFocus() }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            isDisplayed("ime_field") &&
                isDisplayed("ime_button") &&
                boundsInsideViewport("ime_field") &&
                boundsInsideViewport("ime_button")
        }
        assertGroupInsideViewport()
    }
}
