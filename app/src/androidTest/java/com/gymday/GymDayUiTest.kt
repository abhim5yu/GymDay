package com.gymday

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import org.junit.Rule
import org.junit.Test

class GymDayUiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun titleIsDisplayed() {
        compose.setContent { MaterialTheme { Text("GYMDAY") } }
        compose.onNodeWithText("GYMDAY").assertIsDisplayed()
    }
}
