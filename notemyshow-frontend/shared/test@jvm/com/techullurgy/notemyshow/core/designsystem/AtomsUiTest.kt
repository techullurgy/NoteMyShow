package com.techullurgy.notemyshow.core.designsystem

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runComposeUiTest
import com.techullurgy.notemyshow.common.dto.Certificate
import com.techullurgy.notemyshow.core.designsystem.atoms.CertificateBadge
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsChip
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsTextField
import com.techullurgy.notemyshow.core.designsystem.atoms.RatingBadge
import com.techullurgy.notemyshow.core.designsystem.atoms.Tag
import com.techullurgy.notemyshow.testutil.themed
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class AtomsUiTest {

    @Test
    fun textFieldForwardsTypedText() = runComposeUiTest {
        var typed = ""
        themed {
            var value by remember { mutableStateOf("") }
            NmsTextField(value, { value = it; typed = it }, label = "E-mail")
        }

        onNodeWithText("E-mail").performTextInput("a@b.co")

        assertEquals("a@b.co", typed)
    }

    @Test
    fun textFieldShowsErrorTextOnlyWhenGiven() = runComposeUiTest {
        var error by mutableStateOf<String?>(null)
        themed { NmsTextField("x", {}, label = "Name", error = error) }

        onNodeWithText("Required").assertDoesNotExist()
        error = "Required"
        waitForIdle()
        onNodeWithText("Required").assertIsDisplayed()
    }

    @Test
    fun passwordFieldTogglesReveal() = runComposeUiTest {
        themed { NmsTextField("secret", {}, label = "Password", isPassword = true) }

        // The raw input stays in InputText; what is shown (EditableText) is masked.
        onNodeWithText("••••••").assertIsDisplayed()
        onNodeWithContentDescription("Show password").performClick()
        onNodeWithText("••••••").assertDoesNotExist()
        onNodeWithContentDescription("Hide password").performClick()
        onNodeWithContentDescription("Show password").assertIsDisplayed()
        onNodeWithText("••••••").assertIsDisplayed()
    }

    @Test
    fun plainFieldHasNoPasswordToggle() = runComposeUiTest {
        themed { NmsTextField("visible", {}, label = "Name") }

        onNodeWithText("visible").assertIsDisplayed()
        onNodeWithContentDescription("Show password").assertDoesNotExist()
    }

    @Test
    fun chipReportsClicksInBothStates() = runComposeUiTest {
        val clicked = mutableListOf<String>()
        themed {
            Column {
                NmsChip("Tamil", selected = true, onClick = { clicked += "Tamil" })
                NmsChip("Hindi", selected = false, onClick = { clicked += "Hindi" })
            }
        }

        onNodeWithText("Tamil").performClick()
        onNodeWithText("Hindi").performClick()

        assertEquals(listOf("Tamil", "Hindi"), clicked)
    }

    @Test
    fun ratingIsTruncatedToOneDecimalNotRounded() = runComposeUiTest {
        themed {
            Column {
                RatingBadge(8.79)
                RatingBadge(7.0, votes = "1.2K")
                RatingBadge(0.0)
            }
        }

        onNodeWithText("8.7").assertIsDisplayed()
        onNodeWithText("8.8").assertDoesNotExist()
        onNodeWithText("7.0  •  1.2K").assertIsDisplayed()
        onNodeWithText("0.0").assertIsDisplayed()
    }

    @Test
    fun certificateAndTagRenderTheirText() = runComposeUiTest {
        themed {
            Column {
                CertificateBadge(Certificate.UA)
                Tag("IMAX")
            }
        }

        onNodeWithText("UA").assertIsDisplayed()
        onNodeWithText("IMAX").assertIsDisplayed()
    }

    @Test
    fun darkThemeRendersTheSameContent() = runComposeUiTest {
        themed(dark = true) { NmsChip("Dark", selected = true, onClick = {}) }

        onNodeWithText("Dark").assertIsDisplayed()
    }
}
