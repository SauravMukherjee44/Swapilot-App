package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.core.agent.AgentAction
import com.example.core.agent.StructuredPlan
import com.example.feature.operate.ActionPreviewCard
import com.example.ui.theme.SwaPilotTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ActionConfirmationUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `test action preview card displays details and triggers confirmation callback`() {
        var confirmed = false
        var cancelled = false

        val samplePlan = StructuredPlan(
            reply = "I prepared an invoice for Rahul Sharma for ₹2,450 for review.",
            intent = "create_invoice",
            requiresConfirmation = true,
            actions = listOf(
                AgentAction("create_invoice", mapOf("customerName" to "Rahul Sharma", "amount" to 2450.0))
            )
        )

        composeTestRule.setContent {
            SwaPilotTheme {
                ActionPreviewCard(
                    plan = samplePlan,
                    onConfirm = { confirmed = true },
                    onCancel = { cancelled = true }
                )
            }
        }

        // Verify confirmation card elements exist
        composeTestRule.onNodeWithText("ACTION PREVIEW & CONFIRMATION REQUIRED").assertExists()
        composeTestRule.onNodeWithText("I prepared an invoice for Rahul Sharma for ₹2,450 for review.").assertExists()

        // Perform click on CONFIRM ACTION
        composeTestRule.onNodeWithTag("confirm_action_button").performClick()
        assertTrue("Expected confirm callback to be triggered", confirmed)
    }
}
