package com.promptflow.app
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
private val Light = lightColorScheme(primary=Color(0xFF1A73E8), onPrimary=Color.White, primaryContainer=Color(0xFFD3E3FD), onPrimaryContainer=Color(0xFF0842A0), background=Color(0xFFFFFFFF), surface=Color(0xFFFFFFFF), surfaceVariant=Color(0xFFF1F3F4), onSurface=Color(0xFF202124), onSurfaceVariant=Color(0xFF5F6368), outline=Color(0xFF74777B))
private val Dark = darkColorScheme(primary=Color(0xFFA8C7FA), onPrimary=Color(0xFF062E6F), primaryContainer=Color(0xFF174EA6), onPrimaryContainer=Color(0xFFD3E3FD), background=Color(0xFF141618), surface=Color(0xFF141618), surfaceVariant=Color(0xFF282C31), onSurface=Color(0xFFE8EAED), onSurfaceVariant=Color(0xFFBDC1C6))
@Composable fun PromptTheme(mode: Int, content: @Composable () -> Unit) { MaterialTheme(colorScheme=if(mode==2 || (mode==0 && isSystemInDarkTheme())) Dark else Light, content=content) }
