package com.fernando.gonzalez.upiicsa.sneakerlogger

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import coil3.ImageLoader
import coil3.compose.setSingletonImageLoaderFactory
import coil3.request.crossfade
import com.fernando.gonzalez.upiicsa.sneakerlogger.ui.navigation.SneakerNavHost
import com.fernando.gonzalez.upiicsa.sneakerlogger.ui.theme.SneakerLoggerTheme

@Composable
@Preview
fun App() {
    setSingletonImageLoaderFactory { context ->
        ImageLoader.Builder(context).crossfade(true).build()
    }
    SneakerLoggerTheme {
        Surface {
            SneakerNavHost()
        }
    }
}
