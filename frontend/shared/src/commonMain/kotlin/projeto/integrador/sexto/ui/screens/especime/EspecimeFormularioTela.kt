package projeto.integrador.sexto.ui.screens.especime

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import projeto.integrador.sexto.ui.components.BotaoPrimario
import projeto.integrador.sexto.ui.components.CampoTexto
import projeto.integrador.sexto.ui.components.IconesApp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EspecimeFormularioTela(
    aoVoltar: () -> Unit
) {
    val viewModel = remember { EspecimeFormularioViewModel() }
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
                title = {
                    Text(
                        text = "Cadastrar Especime",
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = aoVoltar) {
                        Icon(
                            imageVector = IconesApp.ArrowBack,
                            contentDescription = "Voltar",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingInterno ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingInterno)
                .padding(16.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            CampoTexto(
                valor = state.identificacao,
                aoMudarValor = viewModel::aoMudarIdentificacao,
                rotulo = "IDENTIFICACAO",
                placeholder = "Ex: PEIXE-034",
                mensagemErro = state.erros["identificacao"],
                tecladoOpcoes = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                )
            )

            CampoTexto(
                valor = state.preco,
                aoMudarValor = viewModel::aoMudarPreco,
                rotulo = "PRECO",
                placeholder = "Ex: 120,00",
                mensagemErro = state.erros["preco"],
                tecladoOpcoes = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                )
            )

            CampoTexto(
                valor = state.status,
                aoMudarValor = viewModel::aoMudarStatus,
                rotulo = "STATUS",
                placeholder = "DISPONIVEL",
                mensagemErro = state.erros["status"],
                tecladoOpcoes = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                )
            )

            Text(
                text = "Opcoes: DISPONIVEL, VENDIDO ou INDISPONIVEL.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground
            )

            CampoTexto(
                valor = state.observacoes,
                aoMudarValor = viewModel::aoMudarObservacoes,
                rotulo = "OBSERVACOES",
                placeholder = "Opcional",
                mensagemErro = state.erros["observacoes"],
                tecladoOpcoes = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                )
            )

            CampoTexto(
                valor = state.dataEntrada,
                aoMudarValor = viewModel::aoMudarDataEntrada,
                rotulo = "DATA DE ENTRADA",
                placeholder = "AAAA-MM-DD",
                mensagemErro = state.erros["dataEntrada"],
                tecladoOpcoes = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                )
            )

            CampoTexto(
                valor = state.especieId,
                aoMudarValor = viewModel::aoMudarEspecieId,
                rotulo = "ID DA ESPECIE",
                placeholder = "Ex: 1",
                mensagemErro = state.erros["especieId"],
                tecladoOpcoes = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                )
            )

            CampoTexto(
                valor = state.aquarioId,
                aoMudarValor = viewModel::aoMudarAquarioId,
                rotulo = "ID DO AQUARIO",
                placeholder = "Opcional",
                mensagemErro = state.erros["aquarioId"],
                tecladoOpcoes = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                )
            )

            Text(
                text = "Informe IDs existentes. Deixe o aquario vazio " +
                        "se o especime ainda nao estiver alocado.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground
            )

            state.erroGeral?.let { mensagem ->
                Text(
                    text = mensagem,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            state.mensagemSucesso?.let { mensagem ->
                Text(
                    text = mensagem,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(Modifier.height(8.dp))

            BotaoPrimario(
                texto = if (state.carregando) "Gravando..." else "Gravar",
                onClick = { viewModel.gravar() },
                habilitado = !state.carregando
            )

            BotaoPrimario(
                texto = "Limpar Campos",
                onClick = { viewModel.limparCampos() },
                habilitado = !state.carregando
            )

            if (state.carregando) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}