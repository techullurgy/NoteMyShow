package com.techullurgy.notemyshow.core.designsystem.preview

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Phone
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.techullurgy.notemyshow.common.dto.Certificate
import com.techullurgy.notemyshow.core.designsystem.atoms.CertificateBadge
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsAppIconTile
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsButton
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsLogo
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsChip
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsOutlinedButton
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsTextButton
import com.techullurgy.notemyshow.core.designsystem.atoms.NmsTextField
import com.techullurgy.notemyshow.core.designsystem.atoms.PosterArt
import com.techullurgy.notemyshow.core.designsystem.atoms.RatingBadge
import com.techullurgy.notemyshow.core.designsystem.atoms.Skeleton
import com.techullurgy.notemyshow.core.designsystem.atoms.Tag
import com.techullurgy.notemyshow.core.designsystem.theme.BrandColors
import com.techullurgy.notemyshow.core.designsystem.theme.Spacing
import androidx.compose.ui.tooling.preview.PreviewParameter

// Atoms: one image per state, each in the light and dark theme and with large text.

internal class ButtonCases : CaseProvider<Sample>(
    "Primary" sample { NmsButton("Pay now", {}, Modifier.fillMaxWidth()) },
    "Primary with icon" sample { NmsButton("Continue with mobile", {}, Modifier.fillMaxWidth(), leadingIcon = Icons.Filled.Phone) },
    "Primary disabled" sample { NmsButton("Pay now", {}, Modifier.fillMaxWidth(), enabled = false) },
    "Primary loading" sample { NmsButton("Pay now", {}, Modifier.fillMaxWidth(), loading = true) },
    "Outlined" sample { NmsOutlinedButton("Continue with mobile OTP", {}, Modifier.fillMaxWidth(), leadingIcon = Icons.Filled.Phone) },
    "Text" sample { NmsTextButton("New here? Create an account", {}) },
    "Text disabled" sample { NmsTextButton("Disabled", {}, enabled = false) },
)

@ComponentPreviews
@Composable
private fun ButtonsPreview(@PreviewParameter(ButtonCases::class) case: PreviewCase<Sample>) = ComponentCase(case)

internal class ChipCases : CaseProvider<Sample>(
    "Selected" sample { NmsChip("Tamil", selected = true, onClick = {}) },
    "Unselected" sample { NmsChip("Hindi", selected = false, onClick = {}) },
    "Group" sample {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            NmsChip("Tamil", selected = true, onClick = {})
            NmsChip("Hindi", selected = false, onClick = {})
            NmsChip("English", selected = false, onClick = {})
        }
    },
)

@ComponentPreviews
@Composable
private fun ChipsPreview(@PreviewParameter(ChipCases::class) case: PreviewCase<Sample>) = ComponentCase(case)

internal class TextFieldCases : CaseProvider<Sample>(
    "Empty" sample { NmsTextField("", {}, "E-mail", Modifier.fillMaxWidth(), leadingIcon = Icons.Filled.Email) },
    "Filled" sample { NmsTextField("asha@example.com", {}, "E-mail", Modifier.fillMaxWidth(), leadingIcon = Icons.Filled.Email) },
    "Error" sample {
        NmsTextField("asha@", {}, "E-mail", Modifier.fillMaxWidth(), leadingIcon = Icons.Filled.Email, error = "Enter a valid e-mail")
    },
    "Password" sample { NmsTextField("secret123", {}, "Password", Modifier.fillMaxWidth(), isPassword = true) },
    "Disabled" sample { NmsTextField("Locked", {}, "Disabled", Modifier.fillMaxWidth(), enabled = false) },
)

@ComponentPreviews
@Composable
private fun TextFieldsPreview(@PreviewParameter(TextFieldCases::class) case: PreviewCase<Sample>) = ComponentCase(case)

internal class BadgeCases : CaseProvider<Sample>(
    "Rating" sample { RatingBadge(8.76) },
    "Rating with votes" sample { RatingBadge(7.4, votes = "12.5K") },
    "Certificates" sample {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) { Certificate.entries.forEach { CertificateBadge(it) } }
    },
    "Tags" sample {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            Tag("IMAX")
            Tag("Dolby Atmos")
            Tag("Cancellable")
        }
    },
)

@ComponentPreviews
@Composable
private fun BadgesPreview(@PreviewParameter(BadgeCases::class) case: PreviewCase<Sample>) = ComponentCase(case)

internal class PosterArtCases : CaseProvider<Sample>(
    "With title" sample { PosterArt(null, PreviewData.movie.title, Modifier.width(120.dp).aspectRatio(2f / 3f)) },
    "Without title" sample { PosterArt(null, PreviewData.movies[1].title, Modifier.width(120.dp).aspectRatio(2f / 3f), showTitle = false) },
)

@ComponentPreviews
@Composable
private fun PosterArtPreview(@PreviewParameter(PosterArtCases::class) case: PreviewCase<Sample>) = ComponentCase(case)

internal class SkeletonCases : CaseProvider<Sample>(
    "Block" sample { Skeleton(Modifier.fillMaxWidth().height(96.dp)) },
    "Line" sample { Skeleton(Modifier.width(160.dp).height(24.dp)) },
)

@ComponentPreviews
@Composable
private fun SkeletonPreview(@PreviewParameter(SkeletonCases::class) case: PreviewCase<Sample>) = ComponentCase(case)

internal class LogoCases : CaseProvider<Sample>(
    "App icon, large" sample { NmsAppIconTile(96.dp) },
    "App icon, small" sample { NmsAppIconTile(40.dp) },
    "Mark on Ember" sample { Image(NmsLogo.Mark, null, Modifier.size(96.dp).background(BrandColors.Ember)) },
)

@ComponentPreviews
@Composable
private fun LogoPreview(@PreviewParameter(LogoCases::class) case: PreviewCase<Sample>) = ComponentCase(case)
