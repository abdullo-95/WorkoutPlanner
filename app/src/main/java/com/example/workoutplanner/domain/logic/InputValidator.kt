package com.example.workoutplanner.domain.logic

data class ValidationResult(
    val isValid: Boolean,
    val errorMessage: String? = null
)

object InputValidator {

    fun validateNickname(nickname: String): ValidationResult {
        val trimmed = nickname.trim()
        if (trimmed.length < 3) {
            return ValidationResult(false, "Никнейм должен быть от 3 символов")
        }
        if (trimmed.length > 20) {
            return ValidationResult(false, "Никнейм не должен превышать 20 символов")
        }
        val regex = "^[A-Za-zА-Яа-я0-9_.-]+$".toRegex()
        if (!regex.matches(trimmed)) {
            return ValidationResult(false, "Допустимы только буквы, цифры и _ . -")
        }
        return ValidationResult(true)
    }

    fun validateEmail(email: String): ValidationResult {
        val trimmed = email.trim()
        if (trimmed.isEmpty()) {
            return ValidationResult(false, "Введите Email")
        }
        val emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$".toRegex()
        if (!emailRegex.matches(trimmed)) {
            return ValidationResult(false, "Некорректный формат Email")
        }
        return ValidationResult(true)
    }

    fun validatePassword(password: String): ValidationResult {
        if (password.isBlank()) {
            return ValidationResult(false, "Введите пароль")
        }
        if (password.length < 6) {
            return ValidationResult(false, "Пароль должен содержать минимум 6 символов")
        }
        return ValidationResult(true)
    }

    fun validateProfile(weightText: String, heightText: String, ageText: String): ValidationResult {
        val weight = weightText.replace(",", ".").toDoubleOrNull()
        val height = heightText.replace(",", ".").toDoubleOrNull()
        val age = ageText.toIntOrNull()

        if (weight == null || weight <= 0.0 || weight > 350.0) {
            return ValidationResult(false, "Вес должен быть от 1 до 350 кг")
        }
        if (height == null || height <= 0.0 || height > 260.0) {
            return ValidationResult(false, "Рост должен быть от 1 до 260 см")
        }
        if (age == null || age < 5 || age > 120) {
            return ValidationResult(false, "Возраст должен быть от 5 до 120 лет")
        }
        return ValidationResult(true)
    }

    fun validateDuration(durationText: String): ValidationResult {
        val duration = durationText.toIntOrNull()
        if (duration == null || duration <= 0 || duration > 600) {
            return ValidationResult(false, "Длительность должна быть от 1 до 600 минут")
        }
        return ValidationResult(true)
    }
}
