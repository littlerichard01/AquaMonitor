
package projeto.integrador.sexto.ui.screens.especime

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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import projeto.integrador.sexto.generated.resources.Res
import projeto.integrador.sexto.generated.resources.voltar
import projeto.integrador.sexto.ui.components.BarraLateral
import projeto.integrador.sexto.ui.components.Botao
import projeto.integrador.sexto.ui.components.CampoData
import projeto.integrador.sexto.ui.components.CampoSelect
import projeto.integrador.sexto.ui.components.CampoTexto
import projeto.integrador.sexto.ui.theme.AzulEscuro
import projeto.integrador.sexto.ui.theme.Branco
import projeto.integrador.sexto.ui.theme.Ciano
import projeto.integrador.sexto.ui.theme.CinzaTexto
import projeto.integrador.sexto.ui.theme.RosaErro

@Composable
fun EspecimeFormularioTela(
    aoVoltar: () -> Unit,
    nomeUsuario: String,
    aoSair: () -> Unit,
    aoSelecionarEntidade: (String) -> Unit,
    idParaEditar: Long? = null,
    aoConcluir: () -> Unit = {}
) {
    val viewModel = remember { EspecimeFormularioViewModel() }
    val state = viewModel.uiState
    val scrollState = rememberScrollState()

    val opcoesEspecies = state.especies.map { especie ->
        especie.nomePopular
    }

    val opcoesAquarios = listOf("Sem aquário") +
            state.aquarios.map { aquario ->
                aquario.nome
            }

    val especieSelecionada = state.especies
        .find { it.id.toString() == state.especieId }
        ?.nomePopular
        .orEmpty()

    val aquarioSelecionado = state.aquarios
        .find { it.id.toString() == state.aquarioId }
        ?.nome
        ?: "Sem aquário"

    DisposableEffect(Unit) {
        onDispose {
            viewModel.onCleared()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.carregarOpcoes()
    }

    LaunchedEffect(idParaEditar) {
        if (idParaEditar != null) {
            viewModel.carregarPorId(idParaEditar)
        }
    }

    LaunchedEffect(state.mensagemSucesso) {
        if (state.mensagemSucesso != null) {
            aoConcluir()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        AzulEscuro,
                        Color(0xFF0A345B),
                        Color(0xFF061A33)
                    )
                )
            )
    ) {
        if (maxWidth >= 1000.dp) {
            Row(
                modifier = Modifier.fillMaxSize()
            ) {
                BarraLateral(
                    nomeUsuario = nomeUsuario,
                    aoSair = aoSair,
                    aoSelecionarEntidade = aoSelecionarEntidade,
                    itemAtivo = "Especimes",
                    modifier = Modifier
                        .width(263.dp)
                        .fillMaxHeight()
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(scrollState)
                        .padding(horizontal = 28.dp, vertical = 28.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    ConteudoFormularioEspecime(
                        state = state,
                        viewModel = viewModel,
                        opcoesEspecies = opcoesEspecies,
                        opcoesAquarios = opcoesAquarios,
                        especieSelecionada = especieSelecionada,
                        aquarioSelecionado = aquarioSelecionado,
                        aoVoltar = aoVoltar
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                BarraLateral(
                    nomeUsuario = nomeUsuario,
                    aoSair = aoSair,
                    aoSelecionarEntidade = aoSelecionarEntidade,
                    itemAtivo = "Especimes",
                    compacta = true
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(horizontal = 16.dp, vertical = 24.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    ConteudoFormularioEspecime(
                        state = state,
                        viewModel = viewModel,
                        opcoesEspecies = opcoesEspecies,
                        opcoesAquarios = opcoesAquarios,
                        especieSelecionada = especieSelecionada,
                        aquarioSelecionado = aquarioSelecionado,
                        aoVoltar = aoVoltar
                    )
                }
            }
        }
    }
}

@Composable
private fun ConteudoFormularioEspecime(
    state: EspecimeFormularioViewModel.UiState,
    viewModel: EspecimeFormularioViewModel,
    opcoesEspecies: List<String>,
    opcoesAquarios: List<String>,
    especieSelecionada: String,
    aquarioSelecionado: String,
    aoVoltar: () -> Unit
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
                    text = if (state.idEmEdicao == null) {
                        "Cadastrar Espécime"
                    } else {
                        "Editar Espécime"
                    },
                    color = Branco,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Preencha os dados para cadastrar um espécime",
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
                CampoTexto(
                    valor = state.identificacao,
                    aoMudarValor = viewModel::aoMudarIdentificacao,
                    rotulo = "IDENTIFICAÇÃO",
                    placeholder = "Ex.: PEIXE-034",
                    mensagemErro = state.erros["identificacao"],
                    tecladoOpcoes = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    )
                )

                CampoTexto(
                    valor = state.preco,
                    aoMudarValor = viewModel::aoMudarPreco,
                    rotulo = "PREÇO (R$)",
                    placeholder = "Ex.: 120,00",
                    mensagemErro = state.erros["preco"],
                    tecladoOpcoes = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next
                    )
                )

                CampoSelect(
                    valor = state.status,
                    opcoes = listOf(
                        "DISPONIVEL",
                        "VENDIDO",
                        "INDISPONIVEL"
                    ),
                    aoSelecionar = viewModel::aoMudarStatus,
                    rotulo = "STATUS",
                    placeholder = "Selecione o status",
                    mensagemErro = state.erros["status"]
                )

                CampoTexto(
                    valor = state.observacoes,
                    aoMudarValor = viewModel::aoMudarObservacoes,
                    rotulo = "OBSERVAÇÕES",
                    placeholder = "Informações adicionais sobre o espécime...",
                    tecladoOpcoes = KeyboardOptions(
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Next
                    )
                )

                CampoData(
                    valor = state.dataEntrada,
                    aoSelecionar = viewModel::aoMudarDataEntrada,
                    rotulo = "DATA DE ENTRADA"
                )

                CampoSelect(
                    valor = especieSelecionada,
                    opcoes = opcoesEspecies,
                    aoSelecionar = { nomeSelecionado ->
                        val especie = state.especies.find {
                            it.nomePopular == nomeSelecionado
                        }

                        especie?.let {
                            viewModel.aoMudarEspecieId(it.id.toString())
                        }
                    },
                    rotulo = "ESPÉCIE",
                    placeholder = if (state.carregandoOpcoes) {
                        "Carregando espécies..."
                    } else {
                        "Selecione uma espécie"
                    },
                    mensagemErro = state.erros["especieId"]
                )

                CampoSelect(
                    valor = aquarioSelecionado,
                    opcoes = opcoesAquarios,
                    aoSelecionar = { nomeSelecionado ->
                        if (nomeSelecionado == "Sem aquário") {
                            viewModel.aoMudarAquarioId("")
                        } else {
                            val aquario = state.aquarios.find {
                                it.nome == nomeSelecionado
                            }

                            aquario?.let {
                                viewModel.aoMudarAquarioId(it.id.toString())
                            }
                        }
                    },
                    rotulo = "AQUÁRIO",
                    placeholder = if (state.carregandoOpcoes) {
                        "Carregando aquários..."
                    } else {
                        "Selecione um aquário"
                    },
                    mensagemErro = state.erros["aquarioId"]
                )

                Text(
                    text = "O aquário é opcional. Se o espécime ainda não estiver alocado, selecione Sem aquário.",
                    color = CinzaTexto,
                    fontSize = 12.sp
                )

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

                if (state.carregandoOpcoes) {
                    CircularProgressIndicator(
                        color = Ciano,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }

                Spacer(Modifier.height(4.dp))

                Botao(
                    texto = if (state.carregando) {
                        "Salvando..."
                    } else if (state.idEmEdicao == null) {
                        "Cadastrar Espécime"
                    } else {
                        "Salvar Alterações"
                    },
                    onClick = {
                        viewModel.gravar()
                    },
                    habilitado = !state.carregando &&
                            !state.carregandoOpcoes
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
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}
