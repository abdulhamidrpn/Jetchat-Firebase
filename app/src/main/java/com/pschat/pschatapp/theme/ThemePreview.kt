package com.pschat.pschatapp.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

/**
 * A composable that displays a preview of the Material 3 expressive design elements
 * including typography, colors, and components.
 */
@Composable
fun ThemePreview(
    isExpressiveDesign: Boolean = true
) {
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Material 3 Expressive Design",
            style = MaterialTheme.typography.headlineMedium
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Typography Preview
        TypographyPreview()
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Color Palette Preview
        ColorPalette()
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Components Preview
        ComponentsPreview(isExpressiveDesign)
    }
}

@Composable
private fun TypographyPreview() {
    Column {
        Text(
            text = "Typography",
            style = MaterialTheme.typography.titleLarge
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Display Large",
            style = MaterialTheme.typography.displayLarge
        )
        
        Text(
            text = "Display Medium",
            style = MaterialTheme.typography.displayMedium
        )
        
        Text(
            text = "Display Small",
            style = MaterialTheme.typography.displaySmall
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Headline Large",
            style = MaterialTheme.typography.headlineLarge
        )
        
        Text(
            text = "Headline Medium",
            style = MaterialTheme.typography.headlineMedium
        )
        
        Text(
            text = "Headline Small",
            style = MaterialTheme.typography.headlineSmall
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Title Large",
            style = MaterialTheme.typography.titleLarge
        )
        
        Text(
            text = "Title Medium",
            style = MaterialTheme.typography.titleMedium
        )
        
        Text(
            text = "Title Small",
            style = MaterialTheme.typography.titleSmall
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Body Large - The quick brown fox jumps over the lazy dog.",
            style = MaterialTheme.typography.bodyLarge
        )
        
        Text(
            text = "Body Medium - The quick brown fox jumps over the lazy dog.",
            style = MaterialTheme.typography.bodyMedium
        )
        
        Text(
            text = "Body Small - The quick brown fox jumps over the lazy dog.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun ColorPalette() {
    Column {
        Text(
            text = "Color Palette",
            style = MaterialTheme.typography.titleLarge
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ColorSwatch("Primary", MaterialTheme.colorScheme.primary)
            ColorSwatch("Secondary", MaterialTheme.colorScheme.secondary)
            ColorSwatch("Tertiary", MaterialTheme.colorScheme.tertiary)
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ColorSwatch("Surface", MaterialTheme.colorScheme.surface)
            ColorSwatch("SurfaceVariant", MaterialTheme.colorScheme.surfaceVariant)
            ColorSwatch("Background", MaterialTheme.colorScheme.background)
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ColorSwatch("Error", MaterialTheme.colorScheme.error)
            ColorSwatch("PrimaryContainer", MaterialTheme.colorScheme.primaryContainer)
            ColorSwatch("SecondaryContainer", MaterialTheme.colorScheme.secondaryContainer)
        }
    }
}

@Composable
private fun ColorSwatch(name: String, color: androidx.compose.ui.graphics.Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
private fun ComponentsPreview(isExpressiveDesign: Boolean) {
    Column {
        Text(
            text = "Components",
            style = MaterialTheme.typography.titleLarge
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Buttons
        Text(
            text = "Buttons",
            style = MaterialTheme.typography.titleMedium
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(onClick = { }) {
                Text("Button")
            }
            
            ElevatedButton(onClick = { }) {
                Text("Elevated")
            }
            
            FilledTonalButton(onClick = { }) {
                Text("Tonal")
            }
            
            OutlinedButton(onClick = { }) {
                Text("Outlined")
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Cards
        Text(
            text = "Cards",
            style = MaterialTheme.typography.titleMedium
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Standard Card
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(100.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Standard Card",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            
            // Elevated Card
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(100.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = if (isExpressiveDesign) 8.dp else 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Elevated Card",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

@Preview(name = "Light Theme - Standard")
@Composable
fun ThemePreviewStandard() {
    JetchatTheme(isExpressiveDesign = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ThemePreview(isExpressiveDesign = false)
        }
    }
}

@Preview(name = "Light Theme - Expressive")
@Composable
fun ThemePreviewExpressive() {
    JetchatTheme(isExpressiveDesign = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ThemePreview(isExpressiveDesign = true)
        }
    }
}

@Preview(name = "Dark Theme - Standard")
@Composable
fun ThemePreviewDarkStandard() {
    JetchatTheme(isDarkTheme = true, isExpressiveDesign = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ThemePreview(isExpressiveDesign = false)
        }
    }
}

@Preview(name = "Dark Theme - Expressive")
@Composable
fun ThemePreviewDarkExpressive() {
    JetchatTheme(isDarkTheme = true, isExpressiveDesign = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            ThemePreview(isExpressiveDesign = true)
        }
    }
}