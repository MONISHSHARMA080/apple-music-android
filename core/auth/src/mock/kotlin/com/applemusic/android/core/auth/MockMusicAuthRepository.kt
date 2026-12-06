package com.applemusic.android.core.auth

import android.content.Intent
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Singleton
class MockMusicAuthRepository @Inject constructor() : MusicAuthRepository {
    private val _authState = MutableStateFlow<MusicAuthState>(
        MusicAuthState.Authorized(
            developerToken = "mock-developer-token",
            musicUserToken = "mock-music-user-token",
        ),
    )
    override val authState: StateFlow<MusicAuthState> = _authState.asStateFlow()

    override fun createSignInIntent(): Intent? = null

    override suspend fun handleSignInResult(resultData: Intent?) {
        _authState.value = MusicAuthState.Authorized(
            developerToken = "mock-developer-token",
            musicUserToken = "mock-music-user-token",
        )
    }

    override suspend fun signOut() {
        _authState.value = MusicAuthState.SignedOut
    }
}
