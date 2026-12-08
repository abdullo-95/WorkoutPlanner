package com.example.workoutplanner.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.workoutplanner.data.local.AppDatabase
import com.example.workoutplanner.data.local.UserProfileEntity
import com.example.workoutplanner.data.remote.FirestoreSyncService
import com.example.workoutplanner.data.repository.WorkoutRepository
import com.example.workoutplanner.domain.logic.InputValidator
import com.example.workoutplanner.domain.model.WorkoutGoal
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class AuthUiState(
    val isLoading: Boolean = false,
    val userId: String? = null,
    val userEmail: String? = null,
    val isGuest: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val pendingNickname: String = "",
    val pendingEmail: String = "",
    val pendingPassword: String = "",
    val showWelcomeDialog: Boolean = false,
    val welcomeNickname: String = ""
)

class AuthViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val remoteSync = FirestoreSyncService()
    private val db = AppDatabase.getInstance(application)
    private val repository = WorkoutRepository(
        db.workoutDao(),
        db.userProfileDao(),
        db.workoutProgramDao(),
        remoteSync
    )

    private val _uiState = MutableStateFlow(
        auth.currentUser?.let {
            AuthUiState(userId = it.uid, userEmail = it.email, isGuest = false)
        } ?: AuthUiState()
    )
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, infoMessage = null)
    }

    fun dismissWelcomeDialog() {
        _uiState.value = _uiState.value.copy(showWelcomeDialog = false)
    }

    fun signIn(email: String, password: String) {
        val emailCheck = InputValidator.validateEmail(email)
        if (!emailCheck.isValid) {
            _uiState.value = _uiState.value.copy(errorMessage = emailCheck.errorMessage, infoMessage = null)
            return
        }
        val passCheck = InputValidator.validatePassword(password)
        if (!passCheck.isValid) {
            _uiState.value = _uiState.value.copy(errorMessage = passCheck.errorMessage, infoMessage = null)
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, infoMessage = null)
            runCatching {
                auth.signInWithEmailAndPassword(email.trim(), password).await()
            }.onSuccess { result ->
                _uiState.value = AuthUiState(
                    userId = result.user?.uid,
                    userEmail = result.user?.email,
                    isGuest = false
                )
            }.onFailure { e ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.localizedMessage ?: "Ошибка входа"
                )
            }
        }
    }

    fun validateRegisterStep1(
        nickname: String,
        email: String,
        password: String,
        onNext: () -> Unit
    ) {
        val nickCheck = InputValidator.validateNickname(nickname)
        if (!nickCheck.isValid) {
            _uiState.value = _uiState.value.copy(errorMessage = nickCheck.errorMessage)
            return
        }
        val emailCheck = InputValidator.validateEmail(email)
        if (!emailCheck.isValid) {
            _uiState.value = _uiState.value.copy(errorMessage = emailCheck.errorMessage)
            return
        }
        val passCheck = InputValidator.validatePassword(password)
        if (!passCheck.isValid) {
            _uiState.value = _uiState.value.copy(errorMessage = passCheck.errorMessage)
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val availability = remoteSync.isNicknameAvailable(nickname)
            availability.onSuccess { isFree ->
                if (!isFree) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Этот никнейм уже занят. Выберите другой."
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        pendingNickname = nickname.trim(),
                        pendingEmail = email.trim(),
                        pendingPassword = password
                    )
                    onNext()
                }
            }.onFailure {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    pendingNickname = nickname.trim(),
                    pendingEmail = email.trim(),
                    pendingPassword = password
                )
                onNext()
            }
        }
    }

    fun completeRegistration(
        weightText: String,
        heightText: String,
        ageText: String,
        goal: WorkoutGoal
    ) {
        val check = InputValidator.validateProfile(weightText, heightText, ageText)
        if (!check.isValid) {
            _uiState.value = _uiState.value.copy(errorMessage = check.errorMessage)
            return
        }

        val current = _uiState.value
        viewModelScope.launch {
            _uiState.value = current.copy(isLoading = true, errorMessage = null)
            runCatching {
                val authResult = auth.createUserWithEmailAndPassword(
                    current.pendingEmail,
                    current.pendingPassword
                ).await()
                val uid = authResult.user?.uid ?: error("Не удалось получить ID пользователя")

                remoteSync.reserveNickname(current.pendingNickname, uid)

                val profile = UserProfileEntity(
                    userId = uid,
                    nickname = current.pendingNickname,
                    weightKg = weightText.replace(",", ".").toDouble(),
                    heightCm = heightText.replace(",", ".").toDouble(),
                    age = ageText.toInt(),
                    goal = goal.title
                )
                repository.saveProfile(profile)
                uid to authResult.user?.email
            }.onSuccess { (uid, email) ->
                _uiState.value = AuthUiState(
                    userId = uid,
                    userEmail = email,
                    isGuest = false,
                    showWelcomeDialog = true,
                    welcomeNickname = current.pendingNickname
                )
            }.onFailure { e ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.localizedMessage ?: "Ошибка регистрации"
                )
            }
        }
    }

    fun resetPassword(email: String) {
        val emailCheck = InputValidator.validateEmail(email)
        if (!emailCheck.isValid) {
            _uiState.value = _uiState.value.copy(errorMessage = emailCheck.errorMessage, infoMessage = null)
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null, infoMessage = null)
            runCatching {
                auth.sendPasswordResetEmail(email.trim()).await()
            }.onSuccess {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    infoMessage = "Письмо для сброса пароля отправлено на $email"
                )
            }.onFailure { e ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.localizedMessage ?: "Не удалось отправить письмо"
                )
            }
        }
    }

    fun continueAsGuest() {
        _uiState.value = AuthUiState(
            userId = "guest",
            userEmail = "Гостевой режим",
            isGuest = true
        )
    }

    fun signOut() {
        auth.signOut()
        _uiState.value = AuthUiState()
    }
}
