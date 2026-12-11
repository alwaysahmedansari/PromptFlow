package com.promptflow.app
import org.junit.Assert.*
import org.junit.Test
class ScrollMathTest {
 @Test fun speedAccumulates() { assertEquals(3.0, ScrollMath.distance(60f, 1f, 50), 0.001) }
 @Test fun longFrameIsCapped() { assertEquals(6.0, ScrollMath.distance(60f, 1f, 1000), 0.001) }
 @Test fun positionStaysOnScreen() { assertEquals(0, ScrollMath.position(-40, 100, 200)); assertEquals(0, ScrollMath.position(40, 300, 200)); assertEquals(100, ScrollMath.position(140, 100, 200)) }
}
