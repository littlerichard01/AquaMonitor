package projeto.integrador.sexto.ui.screens.cadastro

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import projeto.integrador.sexto.ui.components.BotaoPrimario
import projeto.integrador.sexto.ui.components.CampoTexto
import projeto.integrador.sexto.ui.components.IconesApp
import projeto.integrador.sexto.ui.theme.BiolumeCyan
import projeto.integrador.sexto.ui.theme.DeepAbyss
import projeto.integrador.sexto.ui.theme.LiquidSlate

// Tela de cadastro de perfil.
//
// Parametros:
//   viewModel -> gerencia o estado e as validacoes do formulario.
//   aoVoltarParaLogin -> callback para retornar a tela anterior (Login).
//   aoRegistrarComSucesso -> callback chamado apos confirmacao do cadastro para abrir a Home.
@Composable
fun RegistrationScreen(
    viewModel: RegistrationViewModel = lembrarRegistrationViewModel(),
    aoVoltarParaLogin: () -> Unit,
    aoRegistrarComSucesso: (nomeUsuario: String) -> Unit
) {
    val state = viewModel.uiState
    val scrollState = rememberScrollState()

    // Efeito colateral acionado quando o cadastro for completado com sucesso.
    LaunchedEffect(state.cadastroRealizadoComSucesso) {
        state.cadastroRealizadoComSucesso?.let { nome ->
            aoRegistrarComSucesso(nome)
        }
    }

    // Fundo oceanico centralizado.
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
                .widthIn(max = 380.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Titulo principal da tela de registro.
            Text(
                text = "Registre seu perfil",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(4.dp))

            // Subtitulo descritivo.
            Text(
                text = "Controle e registre dados do seu aquário",
                color = LiquidSlate,
                fontSize = 13.sp
            )

            Spacer(Modifier.height(28.dp))

            // Campo: Nome completo com icone de usuario.
            CampoTexto(
                valor = state.nome,
                aoMudarValor = viewModel::aoMudarNome,
                rotulo = "NOME",
                placeholder = "Nemo Peixoto",
                iconeEsquerda = IconesApp.Person,
                mensagemErro = state.erroNome,
                tecladoOpcoes = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                )
            )

            Spacer(Modifier.height(14.dp))

            // Campo: E-mail com icone de envelope.
            CampoTexto(
                valor = state.email,
                aoMudarValor = viewModel::aoMudarEmail,
                rotulo = "E-MAIL",
                placeholder = "peixoto@gmail.com",
                iconeEsquerda = IconesApp.Email,
                mensagemErro = state.erroEmail,
                tecladoOpcoes = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                )
            )

            Spacer(Modifier.height(14.dp))

            // Campo: Senha com icone de cadeado.
            CampoTexto(
                valor = state.senha,
                aoMudarValor = viewModel::aoMudarSenha,
                rotulo = "SENHA",
                placeholder = "••••••••••••",
                iconeEsquerda = IconesApp.Lock,
                eSenha = true,
                mensagemErro = state.erroSenha,
                tecladoOpcoes = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next
                )
            )

            Spacer(Modifier.height(14.dp))

            // Campo: Confirmacao de senha com icone de cadeado.
            CampoTexto(
                valor = state.confirmarSenha,
                aoMudarValor = viewModel::aoMudarConfirmarSenha,
                rotulo = "CONFIRME SUA SENHA",
                placeholder = "••••••••••••",
                iconeEsquerda = IconesApp.Lock,
                eSenha = true,
                mensagemErro = state.erroConfirmarSenha,
                tecladoOpcoes = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                )
            )

            // Mensagem de erro geral caso ocorra falha global de submissao.
            state.erroGeral?.let { msg ->
                Spacer(Modifier.height(8.dp))
                Text(
                    text = msg,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(Modifier.height(28.dp))

            // Botao Deploy Profile com estilizacao oceanica.
            BotaoPrimario(
                texto = if (state.carregando) "Cadastrando..." else "Criar Conta",
                onClick = { viewModel.tentarCadastrar() },
                habilitado = !state.carregando
            )

            if (state.carregando) {
                Spacer(Modifier.height(12.dp))
                CircularProgressIndicator(color = BiolumeCyan)
            }

            Spacer(Modifier.height(20.dp))

            // Retorno interativo para a tela de login.
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Já possui uma conta? ",
                    color = LiquidSlate,
                    fontSize = 13.sp
                )
                Text(
                    text = "Faça seu login",
                    color = BiolumeCyan,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { aoVoltarParaLogin() }
                )
            }
        }
    }
}