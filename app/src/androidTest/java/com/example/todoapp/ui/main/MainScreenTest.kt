package com.example.todoapp.ui.main

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.material3.Text
import org.junit.Rule
import org.junit.Test

class MainScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun text_isDisplayed() {
        composeTestRule.setContent {
            Text("Daily Chores")
        }
        composeTestRule.onNodeWithText("Daily Chores").assertIsDisplayed()
    }
}
