package com.techullurgy.notemyshow.core.designsystem.atoms

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** Brand icons not present in material-icons-core. */
object NmsIcons {

    val Seat: ImageVector by lazy {
        ImageVector.Builder("Seat", 24.dp, 24.dp, 24f, 24f).path(fill = SolidColor(Color.Black)) {
            moveTo(6f, 4f); lineTo(18f, 4f); curveTo(19.1f, 4f, 20f, 4.9f, 20f, 6f); lineTo(20f, 13f)
            lineTo(4f, 13f); lineTo(4f, 6f); curveTo(4f, 4.9f, 4.9f, 4f, 6f, 4f); close()
            moveTo(2f, 11f); lineTo(4f, 11f); lineTo(4f, 18f); lineTo(2f, 18f); close()
            moveTo(20f, 11f); lineTo(22f, 11f); lineTo(22f, 18f); lineTo(20f, 18f); close()
            moveTo(4f, 14.5f); lineTo(20f, 14.5f); lineTo(20f, 18f); lineTo(4f, 18f); close()
            moveTo(5f, 18f); lineTo(7f, 18f); lineTo(7f, 21f); lineTo(5f, 21f); close()
            moveTo(17f, 18f); lineTo(19f, 18f); lineTo(19f, 21f); lineTo(17f, 21f); close()
        }.build()
    }

    val Ticket: ImageVector by lazy {
        ImageVector.Builder("Ticket", 24.dp, 24.dp, 24f, 24f).path(fill = SolidColor(Color.Black)) {
            moveTo(3f, 6f); lineTo(21f, 6f); lineTo(21f, 10f)
            curveTo(19.9f, 10f, 19f, 10.9f, 19f, 12f); curveTo(19f, 13.1f, 19.9f, 14f, 21f, 14f)
            lineTo(21f, 18f); lineTo(3f, 18f); lineTo(3f, 14f)
            curveTo(4.1f, 14f, 5f, 13.1f, 5f, 12f); curveTo(5f, 10.9f, 4.1f, 10f, 3f, 10f); close()
        }.build()
    }

    val Clapper: ImageVector by lazy {
        ImageVector.Builder("Clapper", 24.dp, 24.dp, 24f, 24f).path(fill = SolidColor(Color.Black)) {
            moveTo(3f, 9f); lineTo(21f, 9f); lineTo(21f, 19f); curveTo(21f, 20.1f, 20.1f, 21f, 19f, 21f)
            lineTo(5f, 21f); curveTo(3.9f, 21f, 3f, 20.1f, 3f, 19f); close()
            moveTo(3.2f, 7.4f); lineTo(19.6f, 3f); lineTo(20.2f, 5.2f); lineTo(3.8f, 9.6f); close()
        }.build()
    }

    val Screen: ImageVector by lazy {
        ImageVector.Builder("Screen", 24.dp, 24.dp, 24f, 24f).path(fill = SolidColor(Color.Black)) {
            moveTo(3f, 5f); lineTo(21f, 5f); lineTo(21f, 16f); lineTo(3f, 16f); close()
            moveTo(9f, 18f); lineTo(15f, 18f); lineTo(15f, 20f); lineTo(9f, 20f); close()
        }.build()
    }
}
