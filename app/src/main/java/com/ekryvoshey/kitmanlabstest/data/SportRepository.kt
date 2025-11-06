package com.ekryvoshey.kitmanlabstest.data

import com.ekryvoshey.kitmanlabstest.data.remote.AthleteRemote
import com.ekryvoshey.kitmanlabstest.data.remote.NetworkResult
import com.ekryvoshey.kitmanlabstest.data.remote.SessionRemote
import kotlinx.coroutines.flow.Flow

interface SportRepository {

    suspend fun checkLoginState(): Flow<Boolean>

    suspend fun clearLoginState()

    suspend fun getSession(): Flow<NetworkResult<SessionRemote?>>

    suspend fun getAthletes(): Flow<NetworkResult<List<AthleteRemote>?>>

    suspend fun getSquads(): Flow<NetworkResult<List<AthleteRemote>?>>
}
