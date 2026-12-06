package com.applemusic.android.core.auth

import android.content.Context
import android.content.Intent
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.apple.android.sdk.authentication.AuthenticationFactory
import com.apple.android.sdk.authentication.AuthenticationManager
import com.apple.android.sdk.authentication.TokenProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val Context.authDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "apple_music_auth_tokens",
)

@Singleton
class MusicKitAuthRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    @Named("apple_music_developer_token") private val developerToken: String,
) : MusicAuthRepository, TokenProvider {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val authManager: AuthenticationManager =
        AuthenticationFactory.createAuthenticationManager(context)

    private val _authState = MutableStateFlow<MusicAuthState>(MusicAuthState.SignedOut)
    override val authState: StateFlow<MusicAuthState> = _authState.asStateFlow()

    @Volatile
    private var cachedUserToken: String = ""

    init {
        scope.launch {
            val savedToken = context.authDataStore.data.first()[KEY_MUSIC_USER_TOKEN].orEmpty()
            if (savedToken.isNotBlank() && developerToken.isNotBlank()) {
                cachedUserToken = savedToken
                _authState.value = MusicAuthState.Authorized(developerToken, savedToken)
            }
        }
    }

    override fun createSignInIntent(): Intent? {
        if (developerToken.isBlank()) {
            _authState.value = MusicAuthState.Error("Missing APPLE_MUSIC_DEVELOPER_TOKEN in local.properties")
            return null
        }
        _authState.value = MusicAuthState.Authorizing
        return authManager
            .createIntentBuilder(developerToken)
            .setHideStartScreen(false)
            .build()
    }

    override suspend fun handleSignInResult(resultData: Intent?) {
        if (resultData == null) {
            _authState.value = MusicAuthState.SignedOut
            return
        }
        val result = authManager.handleTokenResult(resultData)
        if (!result.isError && !result.musicUserToken.isNullOrBlank()) {
            val userToken = result.musicUserToken
            cachedUserToken = userToken
            context.authDataStore.edit { it[KEY_MUSIC_USER_TOKEN] = userToken }
            _authState.value = MusicAuthState.Authorized(developerToken, userToken)
        } else {
            _authState.value = MusicAuthState.Error(
                result.error?.name ?: "Apple Music authorization failed",
            )
        }
    }

    override suspend fun signOut() {
        cachedUserToken = ""
        context.authDataStore.edit { it.remove(KEY_MUSIC_USER_TOKEN) }
        _authState.value = MusicAuthState.SignedOut
    }

    override fun getDeveloperToken(): String = developerToken

    override fun getUserToken(): String = cachedUserToken

    private companion object {
        val KEY_MUSIC_USER_TOKEN = stringPreferencesKey("music_user_token")
    }
}
