package projeto.integrador.sexto.ui.screens.venda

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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import projeto.integrador.sexto.ui.theme.AzulEscuro
import projeto.integrador.sexto.ui.theme.AzulFundo
import projeto.integrador.sexto.ui.theme.Branco
import projeto.integrador.sexto.ui.theme.Ciano
import projeto.integrador.sexto.ui.theme.CinzaTexto
import projeto.integrador.sexto.ui.theme.RosaErro

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendaFormularioTela(
    nomeUsuario: String,
    aoVoltar: () -> Unit,
    aoSair: () -> Unit,
    aoSelecionarEntidade: (String) -> Unit
) {
    val viewModel = remember { VendaFormularioViewModel() }
    DisposableEffect(Unit) {
        onDispose { viewModel.onCleared() }
    }
    val state = viewModel.uiState
    val scrollState = rememberScrollState()

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "AquaMonitor",
                        color = Branco,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = aoVoltar) {
                        Icon(
                            painter = painterResource(Res.drawable.voltar),
                            contentDescription = "Voltar",
                            tint = Ciano
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AzulFundo
                )
            )
        }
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
                Text(
                    text = "Nova Venda",
                    color = Branco,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Registre a venda de um aquário ou espécime",
                    color = CinzaTexto,
                    fontSize = 13.sp
                )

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
                                        valor = state.valor,
                                        aoMudarValor = viewModel::aoMudarValor,
                                        rotulo = "VALOR (R$)",
                                        placeholder = "Ex.: 150,00",
                                        mensagemErro = state.erroValor,
                                        tecladoOpcoes = KeyboardOptions(
                                            keyboardType = KeyboardType.Decimal,
                                            imeAction = ImeAction.Next
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )

                                    CampoSelect(
                                        valor = state.compradorSelecionado,
                                        opcoes = state.opcoesCompradores,
                                        aoSelecionar = viewModel::aoSelecionarComprador,
                                        rotulo = "COMPRADOR",
                                        placeholder = if (state.carregandoOpcoes) {
                                            "Carregando compradores..."
                                        } else {
                                            "Selecione um comprador"
                                        },
                                        mensagemErro = state.erroCompradorId,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                    CampoTexto(
                                        valor = state.valor,
                                        aoMudarValor = viewModel::aoMudarValor,
                                        rotulo = "VALOR (R$)",
                                        placeholder = "Ex.: 150,00",
                                        mensagemErro = state.erroValor,
                                        tecladoOpcoes = KeyboardOptions(
                                            keyboardType = KeyboardType.Decimal,
                                            imeAction = ImeAction.Next
                                        )
                                    )

                                    CampoSelect(
                                        valor = state.compradorSelecionado,
                                        opcoes = state.opcoesCompradores,
                                        aoSelecionar = viewModel::aoSelecionarComprador,
                                        rotulo = "COMPRADOR",
                                        placeholder = if (state.carregandoOpcoes) {
                                            "Carregando compradores..."
                                        } else {
                                            "Selecione um comprador"
                                        },
                                        mensagemErro = state.erroCompradorId,
                                    )
                                }
                            }
                        }

                        Text(
                            text = "Informe apenas um dos itens abaixo.",
                            color = CinzaTexto,
                            fontSize = 12.sp
                        )

                        if (state.carregandoOpcoes) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    color = Ciano,
                                    modifier = Modifier.height(18.dp)
                                )
                                Text(
                                    text = "Carregando compradores e itens...",
                                    color = CinzaTexto,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        state.erroOpcoes?.let { mensagem ->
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
                                    onClick = viewModel::carregarOpcoes,
                                    enabled = !state.carregandoOpcoes
                                ) {
                                    Text("Tentar carregar novamente", color = Ciano)
                                }
                            }
                        }

                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            if (maxWidth >= 500.dp) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CampoSelect(
                                        valor = state.especimeSelecionado,
                                        opcoes = state.opcoesEspecimes,
                                        aoSelecionar = viewModel::aoSelecionarEspecime,
                                        rotulo = "ESPÉCIME",
                                        placeholder = if (state.carregandoOpcoes) {
                                            "Carregando espécimes..."
                                        } else {
                                            "Selecione um espécime"
                                        },
                                        modifier = Modifier.weight(1f)
                                    )

                                    CampoSelect(
                                        valor = state.aquarioSelecionado,
                                        opcoes = state.opcoesAquarios,
                                        aoSelecionar = viewModel::aoSelecionarAquario,
                                        rotulo = "AQUÁRIO",
                                        placeholder = if (state.carregandoOpcoes) {
                                            "Carregando aquários..."
                                        } else {
                                            "Selecione um aquário"
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                    CampoSelect(
                                        valor = state.especimeSelecionado,
                                        opcoes = state.opcoesEspecimes,
                                        aoSelecionar = viewModel::aoSelecionarEspecime,
                                        rotulo = "ESPÉCIME",
                                        placeholder = if (state.carregandoOpcoes) {
                                            "Carregando espécimes..."
                                        } else {
                                            "Selecione um espécime"
                                        }
                                    )

                                    CampoSelect(
                                        valor = state.aquarioSelecionado,
                                        opcoes = state.opcoesAquarios,
                                        aoSelecionar = viewModel::aoSelecionarAquario,
                                        rotulo = "AQUÁRIO",
                                        placeholder = if (state.carregandoOpcoes) {
                                            "Carregando aquários..."
                                        } else {
                                            "Selecione um aquário"
                                        }
                                    )
                                }
                            }
                        }

                        state.erroItem?.let { mensagem ->
                            Text(
                                text = mensagem,
                                color = RosaErro,
                                fontSize = 13.sp
                            )
                        }

                        CampoTexto(
                            valor = state.observacoes,
                            aoMudarValor = viewModel::aoMudarObservacoes,
                            rotulo = "OBSERVAÇÕES",
                            placeholder = "Opcional",
                            tecladoOpcoes = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Done
                            )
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

                        Spacer(Modifier.height(4.dp))

                        Botao(
                            texto = if (state.carregando) {
                                "Registrando..."
                            } else {
                                "Registrar Venda"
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
                        itemAtivo = "Vendas",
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
                        itemAtivo = "Vendas",
                        modifier = Modifier.fillMaxWidth(),
                        compacta = true
                    )
                    conteudoFormulario()
                }
            }
        }
    }
}
