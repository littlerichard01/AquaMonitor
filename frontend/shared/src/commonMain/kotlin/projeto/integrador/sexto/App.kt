package projeto.integrador.sexto

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import projeto.integrador.sexto.ui.navigation.AppNavController
import projeto.integrador.sexto.ui.navigation.AppNavHost

@Composable
@Preview
fun App() {
    MaterialTheme {
        val navController = remember { AppNavController() }
        AppNavHost(navController)
    }
}