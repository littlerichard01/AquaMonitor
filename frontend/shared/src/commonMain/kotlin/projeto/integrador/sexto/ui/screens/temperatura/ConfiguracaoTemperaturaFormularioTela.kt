package projeto.integrador.sexto.ui.screens.configuracaotemperatura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import projeto.integrador.sexto.generated.resources.Res
import projeto.integrador.sexto.generated.resources.voltar
import projeto.integrador.sexto.ui.components.BarraLateral
import projeto.integrador.sexto.ui.components.Botao
import projeto.integrador.sexto.ui.components.CampoSelect
import projeto.integrador.sexto.ui.components.CampoTexto
import projeto.integrador.sexto.ui.components.EntidadeNav
import projeto.integrador.sexto.ui.theme.AzulEscuro
import projeto.integrador.sexto.ui.theme.AzulFundo
import projeto.integrador.sexto.ui.theme.Branco
import projeto.integrador.sexto.ui.theme.Ciano
import projeto.integrador.sexto.ui.theme.CinzaTexto
import projeto.integrador.sexto.ui.theme.RosaErro

@Composable
fun ConfiguracaoTemperaturaFormularioTela(
    nomeUsuario: String,
    aoVoltar: () -> Unit,
    aoSair: () -> Unit,
    aoSelecionarEntidade: (String) -> Unit,
    idParaEditar: Long? = null,
    aoConcluir: (() -> Unit)? = null
) {
    val viewModel = remember(idParaEditar) {
        ConfiguracaoTemperaturaFormularioViewModel(idInicial = idParaEditar)
    }
    val state = viewModel.uiState
    val scrollState = rememberScrollState()
    DisposableEffect(viewModel) {
        onDispose { viewModel.onCleared() }
    }
    val emEdicao = state.idEmEdicao != null

    Scaffold(containerColor = AzulFundo) { paddingInterno ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            AzulEscuro,
                            Color(0xFF0A345B),
                            AzulFundo
                        )
                    )
                )
                .padding(paddingInterno)
        ) {
            val conteudoFormulario: @Composable (Modifier) -> Unit = { mod ->
                Box(
                    modifier = mod
                        .padding(horizontal = 20.dp, vertical = 28.dp),
                    contentAlignment = Alignment.TopCenter
                ) {

                    Column(
                        modifier = Modifier
                            .widthIn(max = 760.dp)
                            .fillMaxWidth(),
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
                                    text = if (emEdicao) "Editar Limite de Temperatura" else "Novo Limite de Temperatura",
                                    color = Branco,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(Modifier.height(8.dp))

                                Text(
                                    text = if (emEdicao) {
                                        "Atualize a faixa ideal de temperatura do aquário"
                                    } else {
                                        "Associe um aquário e defina os limites mínimo e máximo de temperatura"
                                    },
                                    color = CinzaTexto,
                                    fontSize = 13.sp
                                )
                            }
                        }

                        Spacer(Modifier.height(28.dp))

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFF153F70)
                            ),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 5.dp
                            )
                        ) {

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(22.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {

                                CampoSelect(
                                    valor = state.aquarioSelecionadoLabel,
                                    opcoes = state.opcoesAquarios,
                                    aoSelecionar = viewModel::aoSelecionarAquarioOpcao,
                                    rotulo = "AQUÁRIO ASSOCIADO",
                                    placeholder = if (state.aquariosDisponiveis.isEmpty()) {
                                        "Carregando aquários..."
                                    } else {
                                        "Selecione o aquário"
                                    },
                                    mensagemErro = state.erroAquarioId
                                )

                                BoxWithConstraints(
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    if (maxWidth >= 500.dp) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            CampoTexto(
                                                valor = state.temperaturaMinima,
                                                aoMudarValor = viewModel::aoMudarTemperaturaMinima,
                                                rotulo = "TEMPERATURA MÍNIMA (°C)",
                                                placeholder = "Ex.: 22.5",
                                                mensagemErro = state.erroTemperaturaMinima,
                                                tecladoOpcoes = KeyboardOptions(
                                                    keyboardType = KeyboardType.Decimal,
                                                    imeAction = ImeAction.Next
                                                ),
                                                modifier = Modifier.weight(1f)
                                            )

                                            CampoTexto(
                                                valor = state.temperaturaMaxima,
                                                aoMudarValor = viewModel::aoMudarTemperaturaMaxima,
                                                rotulo = "TEMPERATURA MÁXIMA (°C)",
                                                placeholder = "Ex.: 28.0",
                                                mensagemErro = state.erroTemperaturaMaxima,
                                                tecladoOpcoes = KeyboardOptions(
                                                    keyboardType = KeyboardType.Decimal,
                                                    imeAction = ImeAction.Done
                                                ),
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    } else {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(16.dp)
                                        ) {
                                            CampoTexto(
                                                valor = state.temperaturaMinima,
                                                aoMudarValor = viewModel::aoMudarTemperaturaMinima,
                                                rotulo = "TEMPERATURA MÍNIMA (°C)",
                                                placeholder = "Ex.: 22.5",
                                                mensagemErro = state.erroTemperaturaMinima,
                                                tecladoOpcoes = KeyboardOptions(
                                                    keyboardType = KeyboardType.Decimal,
                                                    imeAction = ImeAction.Next
                                                )
                                            )

                                            CampoTexto(
                                                valor = state.temperaturaMaxima,
                                                aoMudarValor = viewModel::aoMudarTemperaturaMaxima,
                                                rotulo = "TEMPERATURA MÁXIMA (°C)",
                                                placeholder = "Ex.: 28.0",
                                                mensagemErro = state.erroTemperaturaMaxima,
                                                tecladoOpcoes = KeyboardOptions(
                                                    keyboardType = KeyboardType.Decimal,
                                                    imeAction = ImeAction.Done
                                                )
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (state.ativo) "Configuração Ativa" else "Configuração Inativa",
                                            color = Branco,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = if (state.ativo) {
                                                "Alertas de faixa térmica habilitados para este aquário"
                                            } else {
                                                "Monitoramento de limite pausado"
                                            },
                                            color = CinzaTexto,
                                            fontSize = 12.sp
                                        )
                                    }

                                    Switch(
                                        checked = state.ativo,
                                        onCheckedChange = viewModel::aoMudarAtivo,
                                        enabled = !state.carregando,
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = AzulEscuro,
                                            checkedTrackColor = Ciano
                                        )
                                    )
                                }

                                state.erroGeral?.let { mensagem ->
                                    Text(
                                        text = mensagem,
                                        color = RosaErro,
                                        fontSize = 13.sp
                                    )
                                }

                                state.mensagemSucesso?.let { mensagem ->
                                    Text(
                                        text = mensagem,
                                        color = Ciano,
                                        fontSize = 13.sp
                                    )
                                }

                                Spacer(Modifier.height(4.dp))

                                Botao(
                                    texto = when {
                                        state.carregando && emEdicao -> "Salvando..."
                                        state.carregando -> "Cadastrando..."
                                        emEdicao -> "Salvar Alterações"
                                        else -> "Cadastrar Configuração"
                                    },
                                    onClick = {
                                        viewModel.gravar(aoConcluir = aoConcluir)
                                    },
                                    habilitado = !state.carregando
                                )

                                TextButton(
                                    onClick = {
                                        viewModel.limparCampos()
                                    },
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
                                        color = Ciano,
                                        modifier = Modifier.align(
                                            Alignment.CenterHorizontally
                                        )
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(24.dp))
                    }
                }
            }

            if (maxWidth >= 1000.dp) {
                Row(modifier = Modifier.fillMaxSize()) {
                    BarraLateral(
                        nomeUsuario = nomeUsuario,
                        aoSair = aoSair,
                        aoSelecionarEntidade = aoSelecionarEntidade,
                        itemAtivo = EntidadeNav.MONITORAMENTO,
                        modifier = Modifier
                            .width(263.dp)
                            .fillMaxHeight()
                    )
                    conteudoFormulario(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(scrollState)
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                ) {
                    BarraLateral(
                        nomeUsuario = nomeUsuario,
                        aoSair = aoSair,
                        aoSelecionarEntidade = aoSelecionarEntidade,
                        itemAtivo = EntidadeNav.MONITORAMENTO,
                        modifier = Modifier.fillMaxWidth(),
                        compacta = true
                    )
                    conteudoFormulario(Modifier.fillMaxWidth())
                }
            }
        }
    }
}