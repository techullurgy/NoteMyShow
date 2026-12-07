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

@ComponentPreviews
@Composable
private fun ButtonsPreview() = ComponentPreview {
    NmsButton("Pay now", {}, Modifier.fillMaxWidth())
    NmsButton("Continue with mobile", {}, Modifier.fillMaxWidth(), leadingIcon = Icons.Filled.Phone)
    NmsButton("Pay now", {}, Modifier.fillMaxWidth(), enabled = false)
    NmsButton("Pay now", {}, Modifier.fillMaxWidth(), loading = true)
    NmsOutlinedButton("Continue with mobile OTP", {}, Modifier.fillMaxWidth(), leadingIcon = Icons.Filled.Phone)
    NmsTextButton("New here? Create an account", {})
    NmsTextButton("Disabled", {}, enabled = false)
}

@ComponentPreviews
@Composable
private fun ChipsPreview() = ComponentPreview {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        NmsChip("Tamil", selected = true, onClick = {})
        NmsChip("Hindi", selected = false, onClick = {})
        NmsChip("English", selected = false, onClick = {})
    }
}

@ComponentPreviews
@Composable
private fun TextFieldsPreview() = ComponentPreview {
    NmsTextField("", {}, "E-mail", Modifier.fillMaxWidth(), leadingIcon = Icons.Filled.Email)
    NmsTextField("asha@example.com", {}, "E-mail", Modifier.fillMaxWidth(), leadingIcon = Icons.Filled.Email)
    NmsTextField("asha@", {}, "E-mail", Modifier.fillMaxWidth(), leadingIcon = Icons.Filled.Email, error = "Enter a valid e-mail")
    NmsTextField("secret123", {}, "Password", Modifier.fillMaxWidth(), isPassword = true)
    NmsTextField("Locked", {}, "Disabled", Modifier.fillMaxWidth(), enabled = false)
}

@ComponentPreviews
@Composable
private fun BadgesPreview() = ComponentPreview {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        RatingBadge(8.76)
        RatingBadge(7.4, votes = "12.5K")
    }
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Certificate.entries.forEach { CertificateBadge(it) }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        Tag("IMAX")
        Tag("Dolby Atmos")
        Tag("Cancellable")
    }
}

@ComponentPreviews
@Composable
private fun PosterArtPreview() = ComponentPreview {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
        PosterArt(null, PreviewData.movie.title, Modifier.width(120.dp).aspectRatio(2f / 3f))
        PosterArt(null, PreviewData.movies[1].title, Modifier.width(120.dp).aspectRatio(2f / 3f), showTitle = false)
    }
}

@ComponentPreviews
@Composable
private fun SkeletonPreview() = ComponentPreview {
    Skeleton(Modifier.fillMaxWidth().height(96.dp))
    Skeleton(Modifier.width(160.dp).height(24.dp))
}

@ComponentPreviews
@Composable
private fun LogoPreview() = ComponentPreview {
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
        NmsAppIconTile(96.dp)
        NmsAppIconTile(40.dp)
        Image(NmsLogo.Mark, null, Modifier.size(96.dp).background(BrandColors.Ember))
    }
}
