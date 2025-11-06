package com.ekryvoshey.kitmanlabstest.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ekryvoshey.kitmanlabstest.data.SportRepository
import com.ekryvoshey.kitmanlabstest.data.remote.AthleteRemote
import com.ekryvoshey.kitmanlabstest.data.remote.NetworkResult
import com.ekryvoshey.kitmanlabstest.data.remote.SessionRemote
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val sportRepository: SportRepository
) : ViewModel() {

    private val _mainState = MutableStateFlow(MainState())
    val mainState = _mainState.asStateFlow()


    init {
        checkLoginState()
    }

    private fun checkLoginState() {
        viewModelScope.launch {
            sportRepository.checkLoginState().collectLatest { isLoggedIn ->
                _mainState.update { state ->
                    state.copy(isLoggedIn = isLoggedIn)
                }
                if (isLoggedIn) getAthletes()
            }
        }
    }

    internal fun logOut() {
        viewModelScope.launch {
            clearLoginState()
            _mainState.update { state ->
                state.copy(
                    isLoading = false,
                    isLoggedIn = false
                )
            }
        }
    }

    private fun clearLoginState() {
        viewModelScope.launch {
            sportRepository.clearLoginState()
        }
    }

    internal fun login() {
        println("MY_LOG --- getSession")
        startLoading()
        viewModelScope.launch {
            delay(3000)
            sportRepository.getSession().collectLatest { result ->
                println("MY_LOG --- result: $result")
                when (result) {
                    NetworkResult.Loading -> startLoading()
                    is NetworkResult.Error -> {
                        _mainState.update { state ->
                            state.copy(
                                isLoading = false,
                                isLoggedIn = true,
                                statusMessage = formatErrorMessage(result)
                            )
                        }
                    }

                    is NetworkResult.Success<SessionRemote?> -> {
                        _mainState.update { state ->
                            println("MY_LOG --- NetworkResult.Success -- status: ${result.data?.status}")
                            state.copy(
                                isLoading = false,
                                statusMessage = result.data?.status
                                    ?: DEFAULT_STATUS_SUCCESS
                            )
                        }
                        getAthletes()
                    }
                }
            }
        }
    }

    internal fun getAthletes() {
        startLoading()
        viewModelScope.launch {
            sportRepository.getAthletes().collectLatest { result ->
                when (result) {
                    NetworkResult.Loading -> startLoading()
                    is NetworkResult.Error -> {
                        _mainState.update { state ->
                            state.copy(
                                isLoading = false,
                                statusMessage = formatErrorMessage(result)
                            )
                        }
                    }

                    is NetworkResult.Success<List<AthleteRemote>?> -> {
                        _mainState.update { state ->
                            state.copy(
                                isLoading = false,
                                athletes = result.data.toUiList()
                            )
                        }
                    }
                }
            }
        }
    }

    internal fun getSquads() {
        TODO("Not implemented yet")
    }

    private fun startLoading() {
        viewModelScope.launch {
            _mainState.update { state ->
                state.copy(isLoading = true)
            }
        }
    }

    private fun stopLoading() {
        _mainState.update { state ->
            state.copy(isLoading = true)
        }
    }

    private fun formatErrorMessage(result: NetworkResult.Error): String {
        var errorMessage = ""
        if (result.code != null) {
            errorMessage = errorMessage
                .plus("[")
                .plus(result.code)
                .plus("]")
                .plus(" - ")
        }
        if (result.message != null) {
            errorMessage = errorMessage
                .plus(result.message)
        }
        if (errorMessage.isEmpty()) errorMessage = DEFAULT_STATUS_ERROR
        return errorMessage
    }
}
