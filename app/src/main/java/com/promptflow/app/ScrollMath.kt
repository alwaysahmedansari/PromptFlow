package com.promptflow.app
object ScrollMath {
 fun distance(speed: Float, density: Float, elapsedMs: Long): Double = speed.toDouble().coerceIn(10.0, 160.0) * density * elapsedMs.coerceIn(0L, 100L) / 1000.0
 fun position(requested: Int, size: Int, available: Int): Int = requested.coerceIn(0, (available - size).coerceAtLeast(0))
}
