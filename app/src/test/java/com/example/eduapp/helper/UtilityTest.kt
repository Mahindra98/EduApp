package com.example.eduapp.helper

import org.junit.Assert.assertEquals
import org.junit.Test

class UtilityTest {

    @Test
    fun testExtractAnswerFromPath_standard() {
        val path = "1/level01_pic05_6.jpg"
        val result = extractAnswerFromPath(path)
        assertEquals("6", result)
    }

    @Test
    fun testExtractAnswerFromPath_multipleDigits() {
        val path = "2/level02_pic01_31.jpg"
        val result = extractAnswerFromPath(path)
        assertEquals("31", result)
    }

    @Test
    fun testExtractAnswerFromPath_null() {
        val result = extractAnswerFromPath(null)
        assertEquals("", result)
    }

    @Test
    fun testExtractAnswerFromPath_differentExtension() {
        val path = "1/level01_pic01_0.png"
        val result = extractAnswerFromPath(path)
        assertEquals("0", result)
    }
}
