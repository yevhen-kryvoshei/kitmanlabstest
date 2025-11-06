package com.ekryvoshey.kitmanlabstest.presentation.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.ekryvoshey.kitmanlabstest.ui.theme.Typography

private const val MIN_LOGIN_LENGTH = 5
private const val MIN_PASSWORD_LENGTH = 5

@Composable
fun MainScreen(
    viewModel: MainViewModel = viewModel()
) {
    Scaffold { paddingValues ->
        val mainState by viewModel.mainState.collectAsStateWithLifecycle()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            println("MY_LOG --- isLoading: ${mainState.isLoading}")
            if (mainState.isLoading) {
                CircularProgressIndicator()
            } else {
                MainContent(viewModel)
            }
        }
    }
}

@Composable
private fun MainContent(
    viewModel: MainViewModel
) {
    val mainState by viewModel.mainState.collectAsStateWithLifecycle()
    if (mainState.isLoggedIn) {
        DetailsList(viewModel)
    } else {
        LoginForm(viewModel)
    }
}

@Composable
private fun LoginForm(
    viewModel: MainViewModel
) {
    var inputLogin by remember { mutableStateOf("") }
    var isLoginValid by remember { mutableStateOf(false) }
    var inputPassword by remember { mutableStateOf("") }
    var isPasswordValid by remember { mutableStateOf(false) }
    var showPassword by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            value = inputLogin,
            onValueChange = {
                inputLogin = it
                isLoginValid = inputLogin.length >= MIN_LOGIN_LENGTH
            },
            label = {
                Text(
                    text = "Username"
                )
            },
            supportingText = {
                if (inputLogin.isNotEmpty() && !isLoginValid) {
                    Text(
                        text = "Login must be at least $MIN_LOGIN_LENGTH characters long",
                        style = Typography.bodySmall.copy(Color.Red.copy(alpha = 0.7f))
                    )
                }
            }
        )
        OutlinedTextField(
            value = inputPassword,
            onValueChange = {
                inputPassword = it
                isPasswordValid = inputPassword.length >= MIN_PASSWORD_LENGTH
            },
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = {
                    showPassword = !showPassword
                }) {
                    val targetText = if (showPassword) "Hide password" else "Show password"
                    val targetIcon =
                        if (showPassword) Icons.Default.Visibility
                        else Icons.Default.VisibilityOff
                    Icon(
                        imageVector = targetIcon,
                        contentDescription = targetText
                    )
                }
            },
            label = {
                Text(
                    text = "Password"
                )
            },
            supportingText = {
                if (inputPassword.isNotEmpty() && !isPasswordValid) {
                    Text(
                        text = "Password must be at least $MIN_PASSWORD_LENGTH characters long",
                        style = Typography.bodySmall.copy(Color.Red.copy(alpha = 0.7f))
                    )
                }
            }
        )
        Button(
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .padding(vertical = 8.dp),
            enabled = isLoginValid && isPasswordValid,
            onClick = {
                if (inputLogin.isNotEmpty() && inputPassword.isNotEmpty())
                    viewModel.login()
            }) {
            Text(
                text = "Login"
            )
        }
    }
}

@Composable
private fun DetailsList(
    viewModel: MainViewModel
) {
    val mainState by viewModel.mainState.collectAsStateWithLifecycle()
    Column(
        modifier = Modifier.fillMaxSize(0.7f),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (mainState.squadsList.isEmpty() && mainState.athletes.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "No data available",
                    style = MaterialTheme.typography.headlineLarge.copy(Color.DarkGray.copy(alpha = 0.4f))
                )
            }
            Button(
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .padding(top = 16.dp),
                onClick = {
                    viewModel.getAthletes()
                }) {
                Text(
                    text = "Refresh"
                )
            }
        } else if (mainState.isLoading) {
            CircularProgressIndicator()
        } else {
            AthletesList(viewModel)
        }
    }
    Button(
        modifier = Modifier
            .fillMaxWidth(0.85f),
        onClick = {
            viewModel.logOut()
        }) {
        Text(
            text = "Log Out"
        )
    }
}

@Composable
private fun AthletesList(
    viewModel: MainViewModel
) {
    val mainState by viewModel.mainState.collectAsStateWithLifecycle()
    LazyColumn {
        items(mainState.athletes.size) {
            val currentItem = mainState.athletes[it]
            Row(
                modifier = Modifier
                    .height(90.dp)
                    .fillMaxWidth()
                    .padding(all = 8.dp),
                horizontalArrangement = Arrangement.Start
            ) {
                AsyncImage(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .fillMaxHeight(),
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(currentItem.image.imageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = "",
                    placeholder = rememberVectorPainter(Icons.Filled.Image),
                    error = rememberVectorPainter(Icons.Filled.Image),
                )
                Column(
                    modifier = Modifier.padding(all = 4.dp)
                ) {
                    Text(
                        text = currentItem.firstName
                    )
                    Text(
                        text = currentItem.lastName
                    )
                    Text(
                        text = currentItem.userName
                    )
                }
            }
        }
    }
}
