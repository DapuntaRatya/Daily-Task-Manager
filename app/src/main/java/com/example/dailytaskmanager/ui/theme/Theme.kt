// app/src/main/java/com/example/dailytaskmanager/ui/theme/Theme.kt
package com.example.dailytaskmanager.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DailyTaskColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer,

    secondary = Secondary,
    onSecondary = OnSecondary,
    secondaryContainer = SecondaryContainer,
    onSecondaryContainer = OnSecondaryContainer,

    background = Background,
    onBackground = OnBackground,

    surface = Surface,
    onSurface = OnSurface,

    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = OnSurfaceVariant,

    outline = Outline,
    outlineVariant = OutlineVariant,

    error = Danger,
    errorContainer = DangerContainer
)

@Composable
fun DailyTaskManagerTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DailyTaskColorScheme,
        typography = Typography,
        content = content
    )
}