package com.promptflow.app
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
@Composable fun SettingSliders(s: PromptSettings, change: (PromptSettings)->Unit) {
 Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
  Control("Scroll speed", "${s.speed.toInt()} dp/s",s.speed,10f..160f){change(s.copy(speed=it))}
  Control("Text size", "${s.font.toInt()} sp",s.font,16f..48f){change(s.copy(font=it))}
  Control("Background opacity", "${(s.opacity*100).toInt()}%",s.opacity,.25f..1f){change(s.copy(opacity=it))}
  Control("Window height", "${s.height.toInt()} dp",s.height,120f..360f){change(s.copy(height=it))}
 }
}
@Composable private fun Control(label:String, reading:String, value:Float, range:ClosedFloatingPointRange<Float>, change:(Float)->Unit) {
 Column { Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween){Text(label,style=MaterialTheme.typography.titleSmall);Text(reading,color=MaterialTheme.colorScheme.onSurfaceVariant)};Slider(value=value.coerceIn(range.start,range.endInclusive),onValueChange=change,valueRange=range) }
}
