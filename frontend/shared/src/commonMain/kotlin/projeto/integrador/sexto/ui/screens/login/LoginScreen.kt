package projeto.integrador.sexto.ui.screens.login

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import projeto.integrador.sexto.ui.components.BotaoPrimario
import projeto.integrador.sexto.ui.components.CampoTexto
import projeto.integrador.sexto.ui.components.IconesApp
import projeto.integrador.sexto.ui.theme.BiolumeCyan
import projeto.integrador.sexto.ui.theme.CoralPink
import projeto.integrador.sexto.ui.theme.DeepAbyss
import projeto.integrador.sexto.ui.theme.LiquidSlate

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    aoLogarComSucesso: (nomeUsuario: String) -> Unit,
    aoNavegarParaCadastro: () -> Unit
) {
    val state = viewModel.uiState

    LaunchedEffect(state.loginRealizadoComSucesso) {
        state.loginRealizadoComSucesso?.let { nome ->
            aoLogarComSucesso(nome)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepAbyss)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 380.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(style = SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) {
                        append("Aqua")
                    }
                    withStyle(style = SpanStyle(color = BiolumeCyan, fontWeight = FontWeight.Bold)) {
                        append("Monitor")
                    }
                },
                fontSize = 28.sp
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "Monitore seu aquário",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(24.dp))

            state.mensagemInformativa?.let { msg ->
                Text(
                    text = msg,
                    color = BiolumeCyan,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
            }

            CampoTexto(
                valor = state.email,
                aoMudarValor = viewModel::aoMudarEmail,
                rotulo = "E-MAIL:",
                placeholder = "peixoto@gmail.com",
                iconeEsquerda = IconesApp.Email,
                mensagemErro = state.erroEmail,
                tecladoOpcoes = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                )
            )

            Spacer(Modifier.height(16.dp))

            CampoTexto(
                valor = state.senha,
                aoMudarValor = viewModel::aoMudarSenha,
                rotulo = "SENHA:",
                placeholder = "Sua senha",
                iconeEsquerda = IconesApp.Lock,
                eSenha = true,
                mensagemErro = state.erroSenha,
                tecladoOpcoes = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                )
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Text(
                    text = "Esqueci minha senha",
                    color = CoralPink,
                    fontSize = 12.sp,
                    modifier = Modifier.clickable { }
                )
            }

            state.erroGeral?.let { msg ->
                Spacer(Modifier.height(8.dp))
                Text(
                    text = msg,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(Modifier.height(28.dp))

            BotaoPrimario(
                texto = if (state.carregando) "Entrando..." else "Entrar",
                onClick = viewModel::tentarLogar,
                habilitado = !state.carregando
            )

            if (state.carregando) {
                Spacer(Modifier.height(12.dp))
                CircularProgressIndicator(
                    color = BiolumeCyan
                )
            }

            Spacer(Modifier.height(24.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Ainda não tem uma conta? ",
                    color = LiquidSlate,
                    fontSize = 13.sp
                )
                Text(
                    text = "Cadastre-se",
                    color = BiolumeCyan,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { aoNavegarParaCadastro() }
                )
            }
        }
    }
}