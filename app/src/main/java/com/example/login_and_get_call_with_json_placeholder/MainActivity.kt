package com.example.login_and_get_call_with_json_placeholder

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.login_and_get_call_with_json_placeholder.pages.ContactsPage
import com.example.login_and_get_call_with_json_placeholder.pages.HomePage
import com.example.login_and_get_call_with_json_placeholder.pages.LoginScreen
import com.example.login_and_get_call_with_json_placeholder.ui.theme.Login_and_get_call_with_json_placeholderTheme
import com.example.login_and_get_call_with_json_placeholder.utils.SessionManager
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Login_and_get_call_with_json_placeholderTheme {
                AppNavigation()
            }
        }
    }
}


@Composable
fun AppNavigation() {

    val context = LocalContext.current
    val sessionManager = SessionManager(context)
    val coroutineScope = rememberCoroutineScope()


    val isLoggedIn by sessionManager.loggedFlow.collectAsState(initial = null)
    val userEmail by sessionManager.emailFlow.collectAsState(initial = "")

    when (isLoggedIn) {
        null -> {
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        true -> {

            var showContacts by remember {
                mutableStateOf(false)
            }

            if (showContacts) {

                BackHandler {
                    showContacts = false
                }

                ContactsPage(
                    onBackClick = {
                        showContacts = false
                    }
                )
            } else {
                HomePage(email = userEmail, logOutClick = {
                    coroutineScope.launch {
                        sessionManager.clearSession()
                    }
                },
                    showContacts = {
                        showContacts = true
                    })
            }
        }

        false -> {
            LoginScreen(loginClick = { email ->
                coroutineScope.launch {
                    sessionManager.saveLogin(email = email)
                }
            })
        }
    }

}
