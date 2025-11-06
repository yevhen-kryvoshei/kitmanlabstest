package com.ekryvoshey.kitmanlabstest.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.ekryvoshey.kitmanlabstest.data.remote.AthleteRemote
import com.ekryvoshey.kitmanlabstest.data.remote.NetworkResult
import com.ekryvoshey.kitmanlabstest.data.remote.SessionRemote
import com.ekryvoshey.kitmanlabstest.data.remote.SportService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

private const val LOGIN_SESSION_STATE_KEY = "login_session_state"
const val NOT_AVAILABLE = "not available"

class SportRepositoryImpl @Inject constructor(
    private val sportService: SportService,
    private val dataStore: DataStore<Preferences>
) : SportRepository {

    override suspend fun checkLoginState(): Flow<Boolean> {
        val key = stringPreferencesKey(LOGIN_SESSION_STATE_KEY)
        val sessionState = dataStore.data.map { prefs ->
            prefs[key]
        }
        return sessionState.map { state -> state?.isNotEmpty() ?: false }
    }

    override suspend fun clearLoginState() {
        updateSessionState(null)
    }

    override suspend fun getSession(): Flow<NetworkResult<SessionRemote?>> {
        var result: NetworkResult<SessionRemote?> = NetworkResult.Loading
        try {
            val response = sportService.getSession()
            if (response.isSuccessful) {
                result = NetworkResult.Success(response.body())
                updateSessionState(response.body()?.status.orEmpty())
            } else {
                result = NetworkResult.Error(
                    message = response.message(),
                    code = response.code()
                )
            }
        } catch (e: Exception) {
            result = NetworkResult.Error(
                message = e.message
            )
        }
        return flow { emit(result) }
    }

    override suspend fun getAthletes(): Flow<NetworkResult<List<AthleteRemote>?>> {
        var result: NetworkResult<List<AthleteRemote>?> = NetworkResult.Loading
        result = try {
            val response = sportService.getAthletes()
            if (response.isSuccessful) {
                NetworkResult.Success(response.body())
            } else {
                NetworkResult.Error(
                    message = response.message(),
                    code = response.code()
                )
            }
        } catch (e: Exception) {
            NetworkResult.Error(
                message = e.message
            )
        }
        return flow { emit(result) }
    }

    override suspend fun getSquads(): Flow<NetworkResult<List<AthleteRemote>>> {
        TODO("Not implemented yet")
    }

    private suspend fun updateSessionState(state: String?) {
        val key = stringPreferencesKey(LOGIN_SESSION_STATE_KEY)
        state?.let {
            dataStore.edit { prefs ->
                prefs[key] = state
            }
        } ?: run {
            dataStore.edit {
                it.remove(key)
            }
        }
    }
}
