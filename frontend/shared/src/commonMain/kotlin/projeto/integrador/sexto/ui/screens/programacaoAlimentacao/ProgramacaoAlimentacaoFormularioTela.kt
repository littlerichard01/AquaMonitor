package projeto.integrador.sexto.ui.screens.programacaoAlimentacao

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
import androidx.compose.foundation.layout.size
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
fun ProgramacaoAlimentacaoFormularioTela(
    nomeUsuario: String,
    aoVoltar: () -> Unit,
    aoSair: () -> Unit,
    aoSelecionarEntidade: (String) -> Unit,
    idParaEditar: Long? = null
) {
    val viewModel = remember { ProgramacaoAlimentacaoFormularioViewModel() }
    DisposableEffect(Unit) {
        onDispose { viewModel.onCleared() }
    }
    val state = viewModel.uiState
    val scrollState = rememberScrollState()

    LaunchedEffect(idParaEditar) {
        idParaEditar?.let(viewModel::carregarPorId)
    }
    LaunchedEffect(state.mensagemSucesso) {
        if (idParaEditar != null && state.mensagemSucesso != null) {
            aoVoltar()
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
                        colors = listOf(
                            AzulEscuro,
                            Color(0xFF0A345B),
                            AzulFundo
                        )
                    )
                )
                .padding(paddingInterno)
        ) {
            val conteudoFormulario: @Composable () -> Unit = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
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
                            text = if (idParaEditar == null) {
                                "Nova Programação de Alimentação"
                            } else {
                                "Editar Programação de Alimentação"
                            },
                            color = Branco,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = "Defina o horário e o aquário que receberá a alimentação",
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
                    elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            if (maxWidth >= 500.dp) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CampoTexto(
                                        valor = state.horario,
                                        aoMudarValor = viewModel::aoMudarHorario,
                                        rotulo = "HORÁRIO",
                                        placeholder = "Ex.: 08:30",
                                        mensagemErro = state.erroHorario,
                                        tecladoOpcoes = KeyboardOptions(
                                            keyboardType = KeyboardType.Text,
                                            imeAction = ImeAction.Next
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )

                                    CampoSelect(
                                        valor = state.aquarioSelecionado,
                                        opcoes = state.opcoesAquarios,
                                        aoSelecionar = viewModel::aoSelecionarAquario,
                                        rotulo = "AQUÁRIO",
                                        placeholder = if (state.carregandoAquarios) {
                                            "Carregando aquários..."
                                        } else if (state.opcoesAquarios.isEmpty()) {
                                            "Nenhum aquário ativo disponível"
                                        } else {
                                            "Selecione um aquário"
                                        },
                                        mensagemErro = state.erroAquarioId,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                    CampoTexto(
                                        valor = state.horario,
                                        aoMudarValor = viewModel::aoMudarHorario,
                                        rotulo = "HORÁRIO",
                                        placeholder = "Ex.: 08:30",
                                        mensagemErro = state.erroHorario,
                                        tecladoOpcoes = KeyboardOptions(
                                            keyboardType = KeyboardType.Text,
                                            imeAction = ImeAction.Next
                                        )
                                    )

                                    CampoSelect(
                                        valor = state.aquarioSelecionado,
                                        opcoes = state.opcoesAquarios,
                                        aoSelecionar = viewModel::aoSelecionarAquario,
                                        rotulo = "AQUÁRIO",
                                        placeholder = if (state.carregandoAquarios) {
                                            "Carregando aquários..."
                                        } else if (state.opcoesAquarios.isEmpty()) {
                                            "Nenhum aquário ativo disponível"
                                        } else {
                                            "Selecione um aquário"
                                        },
                                        mensagemErro = state.erroAquarioId
                                    )
                                }
                            }
                        }

                        if (state.carregandoAquarios) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    color = Ciano,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Carregando aquários...",
                                    color = CinzaTexto,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        state.erroAquarios?.let { mensagem ->
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = mensagem,
                                    color = RosaErro,
                                    fontSize = 13.sp
                                )
                                TextButton(
                                    onClick = viewModel::carregarAquarios,
                                    enabled = !state.carregandoAquarios
                                ) {
                                    Text("Tentar carregar novamente", color = Ciano)
                                }
                            }
                        }

                        if (
                            !state.carregandoAquarios &&
                            state.erroAquarios == null &&
                            state.opcoesAquarios.isEmpty()
                        ) {
                            Text(
                                text = "Ative ou cadastre um aquário antes de criar a programação.",
                                color = CinzaTexto,
                                fontSize = 12.sp
                            )
                        }

                        CampoTexto(
                            valor = state.descricao,
                            aoMudarValor = viewModel::aoMudarDescricao,
                            rotulo = "DESCRIÇÃO",
                            placeholder = "Opcional",
                            tecladoOpcoes = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Next
                            )
                        )

                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (state.ativo) {
                                    "Programação ativa"
                                } else {
                                    "Programação inativa"
                                },
                                modifier = Modifier.weight(1f),
                                color = Branco
                            )
                            Switch(
                                checked = state.ativo,
                                onCheckedChange = viewModel::aoMudarAtivo
                            )
                        }

                        state.erroGeral?.let { mensagem ->
                            Text(
                                text = mensagem,
                                color = RosaErro,
                                fontSize = 13.sp
                            )
                        }

                        if (
                            idParaEditar != null &&
                            state.idEmEdicao == null &&
                            state.erroGeral != null
                        ) {
                            TextButton(
                                onClick = { viewModel.carregarPorId(idParaEditar) },
                                enabled = !state.carregando,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            ) {
                                Text("Tentar carregar novamente", color = Ciano)
                            }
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
                            texto = if (state.carregando) {
                                if (idParaEditar == null) "Cadastrando..." else "Salvando..."
                            } else if (idParaEditar == null) {
                                "Cadastrar Programação"
                            } else {
                                "Salvar Alterações"
                            },
                            onClick = viewModel::gravar,
                            habilitado = !state.carregando &&
                                    (idParaEditar == null || state.idEmEdicao != null)
                        )

                        if (idParaEditar == null) {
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
                        }

                        if (state.carregando) {
                            CircularProgressIndicator(
                                color = Ciano,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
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
                        itemAtivo = EntidadeNav.PROGRAMACOES_ALIMENTACAO,
                        modifier = Modifier
                            .width(263.dp)
                            .fillMaxHeight()
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(scrollState)
                    ) {
                        conteudoFormulario()
                    }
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
                        itemAtivo = EntidadeNav.PROGRAMACOES_ALIMENTACAO,
                        modifier = Modifier.fillMaxWidth(),
                        compacta = true
                    )
                    conteudoFormulario()
                }
            }
        }
    }
}
