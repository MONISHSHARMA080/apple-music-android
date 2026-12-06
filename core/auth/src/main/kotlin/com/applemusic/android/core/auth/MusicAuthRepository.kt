package com.applemusic.android.core.auth

import android.content.Intent
import kotlinx.coroutines.flow.StateFlow

sealed interface MusicAuthState {
    data object SignedOut : MusicAuthState
    data object Authorizing : MusicAuthState
    data class Authorized(
        val developerToken: String,
        val musicUserToken: String,
    ) : MusicAuthState
    data class Error(val message: String) : MusicAuthState
}

interface MusicAuthRepository {
    val authState: StateFlow<MusicAuthState>
    fun createSignInIntent(): Intent?
    suspend fun handleSignInResult(resultData: Intent?)
    suspend fun signOut()
}
