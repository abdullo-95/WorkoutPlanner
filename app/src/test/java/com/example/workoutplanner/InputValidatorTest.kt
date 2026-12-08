package com.example.workoutplanner

import com.example.workoutplanner.domain.logic.InputValidator
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class InputValidatorTest {

    @Test
    fun `short nickname fails validation`() {
        assertFalse(InputValidator.validateNickname("ab").isValid)
    }

    @Test
    fun `valid nickname passes validation`() {
        assertTrue(InputValidator.validateNickname("Alex_Fit99").isValid)
    }

    @Test
    fun `negative weight fails validation`() {
        assertFalse(InputValidator.validateProfile("-60", "175", "22").isValid)
    }
}
