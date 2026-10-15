package projeto.integrador.sexto.ui.screens.alerta

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import projeto.integrador.sexto.generated.resources.Res
import projeto.integrador.sexto.generated.resources.voltar
import projeto.integrador.sexto.ui.components.Botao
import projeto.integrador.sexto.ui.components.CampoTexto
import projeto.integrador.sexto.ui.theme.AzulFundo
import projeto.integrador.sexto.ui.theme.Ciano
import projeto.integrador.sexto.ui.theme.RosaErro

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertaFormularioTela(
    aoVoltar: () -> Unit
) {
    val viewModel = remember { AlertaFormularioViewModel() }
    val state = viewModel.uiState
    val scrollState = rememberScrollState()

    DisposableEffect(viewModel) {
        onDispose {
            viewModel.onCleared()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cadastrar Alerta") },
                navigationIcon = {
                    IconButton(onClick = aoVoltar) {
                        Icon(
                            painter = painterResource(Res.drawable.voltar),
                            contentDescription = "Voltar"
                        )
                    }
                }
            )
        },
        containerColor = AzulFundo
    ) { paddingInterno ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingInterno)
                .padding(16.dp)
                .verticalScroll(scrollState)
        ) {

            SeletorAlerta(
                rotulo = "TIPO",
                valor = state.tipo,
                opcoes = listOf("TEMPERATURA", "ALIMENTACAO"),
                habilitado = !state.carregando,
                mensagemErro = state.erroTipo,
                aoSelecionar = viewModel::aoMudarTipo
            )

            SeletorAlerta(
                rotulo = "SEVERIDADE",
                valor = state.severidade,
                opcoes = listOf("BAIXA", "MEDIA", "ALTA"),
                habilitado = !state.carregando,
                mensagemErro = state.erroSeveridade,
                aoSelecionar = viewModel::aoMudarSeveridade
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Alerta ativo")

                Spacer(Modifier.weight(1f))

                Switch(
                    checked = state.ativo,
                    onCheckedChange = viewModel::aoMudarAtivo,
                    enabled = !state.carregando
                )
            }

            CampoTexto(
                valor = state.aquarioId,
                aoMudarValor = viewModel::aoMudarAquarioId,
                rotulo = "ID DO AQUARIO",
                placeholder = "Ex: 3",
                mensagemErro = state.erroAquarioId,
                tecladoOpcoes = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                )
            )

            Text(
                text = "Informe o ID de um aquario da sua loja.",
                modifier = Modifier.padding(vertical = 4.dp)
            )

            state.erroGeral?.let { mensagem ->
                Text(
                    text = mensagem,
                    color = RosaErro,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            state.mensagemSucesso?.let { mensagem ->
                Text(
                    text = mensagem,
                    color = Ciano,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            Spacer(Modifier.height(8.dp))

            Botao(
                texto = if (state.carregando) "Gravando..." else "Gravar",
                onClick = { viewModel.gravar() },
                habilitado = !state.carregando
            )

            Botao(
                texto = "Limpar Campos",
                onClick = { viewModel.limparCampos() },
                habilitado = !state.carregando
            )

            if (state.carregando) {
                Spacer(Modifier.height(8.dp))

                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = Ciano
                )
            }
        }
    }
}

@Composable
private fun SeletorAlerta(
    rotulo: String,
    valor: String,
    opcoes: List<String>,
    habilitado: Boolean,
    mensagemErro: String?,
    aoSelecionar: (String) -> Unit
) {
    var expandido by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(text = rotulo)

        OutlinedButton(
            onClick = { expandido = true },
            enabled = habilitado,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = valor)
        }

        DropdownMenu(
            expanded = expandido && habilitado,
            onDismissRequest = { expandido = false }
        ) {
            opcoes.forEach { opcao ->
                DropdownMenuItem(
                    text = { Text(opcao) },
                    onClick = {
                        aoSelecionar(opcao)
                        expandido = false
                    }
                )
            }
        }

        mensagemErro?.let { mensagem ->
            Text(
                text = mensagem,
                color = RosaErro,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }
    }
}