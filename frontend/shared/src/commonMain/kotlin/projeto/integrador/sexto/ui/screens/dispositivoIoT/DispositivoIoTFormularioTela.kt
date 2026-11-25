package projeto.integrador.sexto.ui.screens.dispositivoiot

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import projeto.integrador.sexto.generated.resources.Res
import projeto.integrador.sexto.generated.resources.voltar
import projeto.integrador.sexto.ui.components.Botao
import projeto.integrador.sexto.ui.components.CampoTexto
import projeto.integrador.sexto.ui.theme.AzulFundo
import projeto.integrador.sexto.ui.theme.AzulEscuro
import projeto.integrador.sexto.ui.theme.Ciano
import projeto.integrador.sexto.ui.theme.CinzaTexto
import projeto.integrador.sexto.ui.theme.RosaErro
import projeto.integrador.sexto.ui.theme.Branco
import projeto.integrador.sexto.ui.components.CampoSelect
import projeto.integrador.sexto.ui.components.BarraLateral


@Composable
fun DispositivoIoTFormularioTela(
    nomeUsuario: String,
    aoSair: () -> Unit,
    aoSelecionarEntidade: (String) -> Unit,
    aoVoltar: () -> Unit,
    idParaEditar: Long? = null,
    aoConcluir: () -> Unit
) {
    val viewModel = remember { DispositivoIoTFormularioViewModel() }
    val state = viewModel.uiState
    val scrollState = rememberScrollState()
    val statusDispositivo = listOf("ONLINE", "OFFLINE", "INATIVO")

    LaunchedEffect(idParaEditar) {
        viewModel.inicializar(idParaEditar)
    }
    LaunchedEffect(state.mensagemSucesso) {
        if (state.mensagemSucesso != null) aoConcluir()
    }
    DisposableEffect(viewModel) {
        onDispose { viewModel.onCleared() }
    }

    Scaffold(
        containerColor = Color.Transparent
    ) { paddingInterno ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(AzulEscuro, Color(0xFF0A345B), AzulFundo)
                    )
                )
                .padding(paddingInterno)
        ) {
            if (maxWidth >= 1000.dp) {
                Row(Modifier.fillMaxSize()) {
                    BarraLateral(
                        nomeUsuario = nomeUsuario,
                        aoSair = aoSair,
                        aoSelecionarEntidade = aoSelecionarEntidade,
                        itemAtivo = "Dispositivos IoT",
                        modifier = Modifier.width(263.dp).fillMaxHeight()
                    )
                    Column(
                        Modifier.weight(1f).fillMaxHeight().verticalScroll(scrollState)
                    ) {
                        ConteudoFormularioDispositivo(
                            state, viewModel, statusDispositivo, idParaEditar, aoVoltar
                        )
                    }
                }
            } else {
                Column(Modifier.fillMaxSize()) {
                    BarraLateral(
                        nomeUsuario = nomeUsuario,
                        aoSair = aoSair,
                        aoSelecionarEntidade = aoSelecionarEntidade,
                        itemAtivo = "Dispositivos IoT",
                        modifier = Modifier.fillMaxWidth(),
                        compacta = true
                    )
                    Column(
                        Modifier.weight(1f).fillMaxWidth().verticalScroll(scrollState)
                    ) {
                        ConteudoFormularioDispositivo(
                            state, viewModel, statusDispositivo, idParaEditar, aoVoltar
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConteudoFormularioDispositivo(
    state: DispositivoIoTFormularioViewModel.UiState,
    viewModel: DispositivoIoTFormularioViewModel,
    statusDispositivo: List<String>,
    idParaEditar: Long?,
    aoVoltar: () -> Unit
) {
    val opcoesAquario = state.aquarios.map { "${it.nome} (#${it.id})" }
    val aquarioSelecionado = state.aquarioId?.let { id ->
        state.aquarios.firstOrNull { it.id == id }?.let { "${it.nome} (#${it.id})" }
    }.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 760.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                IconButton(
                    onClick = aoVoltar,
                    modifier = Modifier.align(Alignment.TopStart)
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.voltar),
                        contentDescription = "Voltar",
                        tint = Ciano
                    )
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (idParaEditar == null) "Cadastrar Dispositivo IoT" else "Editar Dispositivo IoT",
                        color = Branco,
                        fontSize = 26.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Configure o dispositivo e associe-o a um aquário",
                        color = CinzaTexto,
                        fontSize = 13.sp
                    )
                }
            }
            Spacer(Modifier.height(28.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF153F70)),
                elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(22.dp),
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
                ) {
                    CampoTexto(
                        valor = state.nome,
                        aoMudarValor = viewModel::aoMudarNome,
                        rotulo = "NOME",
                        placeholder = "Ex: Sensor de Temperatura A1",
                        mensagemErro = state.erroNome,
                        tecladoOpcoes = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next
                        )
                    )
                    CampoTexto(
                        valor = state.identificacao,
                        aoMudarValor = viewModel::aoMudarIdentificacao,
                        rotulo = "IDENTIFICAÇÃO (MAC ADDRESS)",
                        placeholder = "Ex: 00:1B:44:11:3A:B7",
                        mensagemErro = state.erroIdentificacao,
                        tecladoOpcoes = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next
                        )
                    )
                    CampoTexto(
                        valor = state.mqttTopic,
                        aoMudarValor = viewModel::aoMudarMqttTopic,
                        rotulo = "TÓPICO MQTT",
                        placeholder = "Ex: aquarios/1/temperatura",
                        mensagemErro = state.erroMqttTopic,
                        tecladoOpcoes = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Done
                        )
                    )
                    CampoSelect(
                        valor = state.status,
                        opcoes = statusDispositivo,
                        aoSelecionar = viewModel::aoMudarStatus,
                        rotulo = "STATUS",
                        placeholder = "Selecione o status",
                        mensagemErro = state.erroStatus
                    )
                    CampoSelect(
                        valor = aquarioSelecionado,
                        opcoes = opcoesAquario,
                        aoSelecionar = { selecionado ->
                            val aquario = state.aquarios.firstOrNull {
                                "${it.nome} (#${it.id})" == selecionado
                            }
                            viewModel.aoMudarAquario(aquario?.id)
                        },
                        rotulo = "AQUÁRIO ASSOCIADO",
                        placeholder = "Selecione um aquário",
                        mensagemErro = state.erroAquario
                    )
                    if (
                        state.aquarios.isEmpty() &&
                        !state.carregando &&
                        state.erroGeral == null
                    ) {
                        Text(
                            "Cadastre um aquário antes de adicionar um dispositivo IoT.",
                            color = RosaErro
                        )
                    }

                    state.erroGeral?.let { Text(it, color = RosaErro) }
                    state.mensagemSucesso?.let { Text(it, color = Ciano) }
                    Botao(
                        texto = if (state.carregando) "Gravando..." else "Gravar",
                        onClick = viewModel::gravar,
                        habilitado = !state.carregando
                    )
                    TextButton(
                        onClick = viewModel::limparCampos,
                        enabled = !state.carregando,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Text(
                            text = "Limpar campos",
                            color = CinzaTexto
                        )
                    }
                    if (state.carregando) {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                            color = Ciano
                        )
                    }
                }
            }
        }
    }
}