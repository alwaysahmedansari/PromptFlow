package com.promptflow.app
import java.util.UUID

data class Script(val id: String = UUID.randomUUID().toString(), val title: String = "", val body: String = "", val updated: Long = System.currentTimeMillis())
data class PromptSettings(val speed: Float = 42f, val font: Float = 25f, val opacity: Float = .86f, val height: Float = 210f, val theme: Int = 0)
