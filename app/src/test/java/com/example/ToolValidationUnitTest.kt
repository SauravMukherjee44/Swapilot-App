package com.example

import com.example.core.agent.AllowlistedTools
import com.example.core.agent.StructuredPlan
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ToolValidationUnitTest {

    @Test
    fun `test allowlisted tools contains required tools`() {
        assertTrue(AllowlistedTools.ALL_TOOLS.contains("create_invoice"))
        assertTrue(AllowlistedTools.ALL_TOOLS.contains("check_inventory"))
        assertTrue(AllowlistedTools.ALL_TOOLS.contains("summarise_sales"))
        assertTrue(AllowlistedTools.ALL_TOOLS.contains("list_follow_ups"))
        assertTrue(AllowlistedTools.ALL_TOOLS.contains("create_follow_up"))
        assertTrue(AllowlistedTools.ALL_TOOLS.contains("search_knowledge"))
        assertTrue(AllowlistedTools.ALL_TOOLS.contains("create_task"))
        assertTrue(AllowlistedTools.ALL_TOOLS.contains("update_stock"))
        assertTrue(AllowlistedTools.ALL_TOOLS.contains("navigate_to_screen"))
        assertTrue(AllowlistedTools.ALL_TOOLS.contains("generate_business_briefing"))
    }

    @Test
    fun `test data-changing tools classification`() {
        assertTrue(AllowlistedTools.isDataChanging("create_invoice"))
        assertTrue(AllowlistedTools.isDataChanging("create_follow_up"))
        assertTrue(AllowlistedTools.isDataChanging("create_task"))
        assertTrue(AllowlistedTools.isDataChanging("update_stock"))

        assertFalse(AllowlistedTools.isDataChanging("check_inventory"))
        assertFalse(AllowlistedTools.isDataChanging("summarise_sales"))
        assertFalse(AllowlistedTools.isDataChanging("search_knowledge"))
    }

    @Test
    fun `test structured plan JSON parsing`() {
        val json = """
            {
              "reply": "Prepared invoice for review.",
              "intent": "create_invoice",
              "requiresConfirmation": true,
              "actions": [
                {
                  "tool": "create_invoice",
                  "arguments": {
                    "customerName": "Rahul Sharma",
                    "amount": 2450.0
                  }
                }
              ]
            }
        """.trimIndent()

        val plan = StructuredPlan.parseFromJson(json)
        assertEquals("Prepared invoice for review.", plan.reply)
        assertEquals("create_invoice", plan.intent)
        assertTrue(plan.requiresConfirmation)
        assertEquals(1, plan.actions.size)
        assertEquals("create_invoice", plan.actions[0].tool)
        assertEquals("Rahul Sharma", plan.actions[0].arguments["customerName"])
    }
}
