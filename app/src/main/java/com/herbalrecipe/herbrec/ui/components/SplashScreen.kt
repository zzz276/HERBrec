package com.herbalrecipe.herbrec.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.tooling.preview.Preview
import com.herbalrecipe.herbrec.ui.theme.GreenSupport
import com.herbalrecipe.herbrec.ui.theme.GreenText
import com.herbalrecipe.herbrec.ui.theme.HERBrecTheme
import com.herbalrecipe.herbrec.ui.theme.SplashTitleStyle

@Composable
fun SplashScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(GreenSupport, GreenText)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "HERBrec",
            style = SplashTitleStyle
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    HERBrecTheme {
        SplashScreen()
    }
}
