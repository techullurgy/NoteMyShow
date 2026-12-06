package com.techullurgy.notemyshow.core.designsystem

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsButton
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsOutlinedButton
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsTextButton
import com.techullurgy.notemyshow.testutil.themed
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ButtonsUiTest {

    @Test
    fun primaryButtonClicksWhenEnabled() = runComposeUiTest {
        var clicks = 0
        themed { NmsButton("Pay now", { clicks++ }) }

        onNodeWithText("Pay now").assertIsEnabled().performClick()

        assertEquals(1, clicks)
    }

    @Test
    fun disabledPrimaryButtonIgnoresClicks() = runComposeUiTest {
        var clicks = 0
        themed { NmsButton("Pay now", { clicks++ }, enabled = false) }

        onNodeWithText("Pay now").assertIsNotEnabled().performClick()

        assertEquals(0, clicks)
    }

    @Test
    fun loadingButtonHidesLabelAndIgnoresClicks() = runComposeUiTest {
        var clicks = 0
        themed { NmsButton("Pay now", { clicks++ }, loading = true) }

        onNodeWithText("Pay now").assertDoesNotExist()
        assertEquals(0, clicks)
    }

    @Test
    fun outlinedAndTextButtonsForwardClicks() = runComposeUiTest {
        var outlined = 0
        var text = 0
        themed {
            androidx.compose.foundation.layout.Column {
                NmsOutlinedButton("Use OTP", { outlined++ })
                NmsTextButton("Register", { text++ })
                NmsTextButton("Disabled", { text += 10 }, enabled = false)
            }
        }

        onNodeWithText("Use OTP").performClick()
        onNodeWithText("Register").performClick()
        onNodeWithText("Disabled").assertIsNotEnabled().performClick()

        assertEquals(1, outlined)
        assertEquals(1, text)
    }
}
