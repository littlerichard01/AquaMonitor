package projeto.integrador.sexto.ui.screens.alerta

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import projeto.integrador.sexto.generated.resources.Res
import projeto.integrador.sexto.generated.resources.voltar
import projeto.integrador.sexto.ui.components.BarraLateral
import projeto.integrador.sexto.ui.components.Botao
import projeto.integrador.sexto.ui.components.CampoSelect
import projeto.integrador.sexto.ui.components.EntidadeNav
import projeto.integrador.sexto.ui.theme.AzulEscuro
import projeto.integrador.sexto.ui.theme.AzulFundo
import projeto.integrador.sexto.ui.theme.Branco
import projeto.integrador.sexto.ui.theme.Ciano
import projeto.integrador.sexto.ui.theme.CinzaTexto
import projeto.integrador.sexto.ui.theme.RosaErro

@Composable
fun AlertaFormularioTela(
    nomeUsuario: String,
    aoSair: () -> Unit,
    aoSelecionarEntidade: (String) -> Unit,
    aoVoltar: () -> Unit,
    idParaEditar: Long? = null,
    aoConcluir: () -> Unit
) {
    val viewModel = remember { AlertaFormularioViewModel() }
    val state = viewModel.uiState
    val scrollState = rememberScrollState()
    val tiposAlerta = listOf(
        "TEMPERATURA",
        "ALIMENTACAO"
    )

    val severidadesAlerta = listOf(
        "BAIXA",
        "MEDIA",
        "ALTA"
    )

    LaunchedEffect(idParaEditar) {
        viewModel.inicializar(idParaEditar)
    }
    LaunchedEffect(state.mensagemSucesso) {
        if (state.mensagemSucesso != null) aoConcluir()
    }

    DisposableEffect(viewModel) {
        onDispose {
            viewModel.onCleared()
        }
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
                        itemAtivo = EntidadeNav.ALERTAS,
                        modifier = Modifier.width(263.dp).fillMaxHeight()
                    )
                    Column(
                        Modifier.weight(1f).fillMaxHeight().verticalScroll(scrollState)
                    ) {
                        ConteudoFormularioAlerta(
                            state, viewModel, tiposAlerta, severidadesAlerta, idParaEditar, aoVoltar
                        )
                    }
                }
            } else {
                Column(Modifier.fillMaxSize()) {
                    BarraLateral(
                        nomeUsuario = nomeUsuario,
                        aoSair = aoSair,
                        aoSelecionarEntidade = aoSelecionarEntidade,
                        itemAtivo = EntidadeNav.ALERTAS,
                        modifier = Modifier.fillMaxWidth(),
                        compacta = true
                    )
                    Column(
                        Modifier.weight(1f).fillMaxWidth().verticalScroll(scrollState)
                    ) {
                        ConteudoFormularioAlerta(
                            state, viewModel, tiposAlerta, severidadesAlerta, idParaEditar, aoVoltar
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConteudoFormularioAlerta(
    state: AlertaFormularioViewModel.UiState,
    viewModel: AlertaFormularioViewModel,
    tiposAlerta: List<String>,
    severidadesAlerta: List<String>,
    idParaEditar: Long?,
    aoVoltar: () -> Unit
) {
    val opcoesAquarios = state.aquarios.map { "${it.nome} (#${it.id})" }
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
                        text = if (idParaEditar == null) "Simular Alerta" else "Editar Alerta",
                        color = Branco,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Configure e gere um alerta para um aquário",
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
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CampoSelect(
                        valor = state.tipo,
                        opcoes = tiposAlerta,
                        aoSelecionar = viewModel::aoMudarTipo,
                        rotulo = "TIPO",
                        placeholder = "Selecione o tipo",
                        mensagemErro = state.erroTipo
                    )
                    CampoSelect(
                        valor = state.severidade,
                        opcoes = severidadesAlerta,
                        aoSelecionar = viewModel::aoMudarSeveridade,
                        rotulo = "SEVERIDADE",
                        placeholder = "Selecione a severidade",
                        mensagemErro = state.erroSeveridade
                    )
                    CampoSelect(
                        valor = aquarioSelecionado,
                        opcoes = opcoesAquarios,
                        aoSelecionar = { selecionado ->
                            val aquario = state.aquarios.firstOrNull {
                                "${it.nome} (#${it.id})" == selecionado
                            }
                            viewModel.aoMudarAquarioId(aquario?.id)
                        },
                        rotulo = "AQUÁRIO",
                        placeholder = "Selecione um aquário",
                        mensagemErro = state.erroAquarioId
                    )
                    if (
                        state.aquarios.isEmpty() &&
                        !state.carregando &&
                        state.erroGeral == null
                    ) {
                        Text(
                            "Cadastre um aquário antes de simular um alerta.",
                            color = RosaErro
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Alerta ativo", color = Branco)
                        Spacer(Modifier.weight(1f))
                        Switch(
                            checked = state.ativo,
                            onCheckedChange = viewModel::aoMudarAtivo,
                            enabled = !state.carregando
                        )
                    }
                    state.erroGeral?.let { Text(it, color = RosaErro) }
                    state.mensagemSucesso?.let { Text(it, color = Ciano) }
                    Botao(
                        texto = when {
                            !state.carregando && idParaEditar == null -> "Simular Alerta"
                            !state.carregando -> "Atualizar Alerta"
                            idParaEditar == null -> "Simulando..."
                            else -> "Atualizando..."
                        },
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