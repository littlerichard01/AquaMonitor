package projeto.integrador.sexto.ui.screens.comprador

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
import projeto.integrador.sexto.ui.components.CampoTexto
import projeto.integrador.sexto.ui.components.EntidadeNav
import projeto.integrador.sexto.ui.theme.AzulEscuro
import projeto.integrador.sexto.ui.theme.AzulFundo
import projeto.integrador.sexto.ui.theme.Branco
import projeto.integrador.sexto.ui.theme.Ciano
import projeto.integrador.sexto.ui.theme.CinzaTexto
import projeto.integrador.sexto.ui.theme.Painel
import projeto.integrador.sexto.ui.theme.RosaErro

@Composable
fun CompradorFormularioTela(
    nomeUsuario: String,
    aoVoltar: () -> Unit,
    aoSair: () -> Unit,
    aoSelecionarEntidade: (String) -> Unit,
    idParaEditar: Long? = null,
    aoConcluir: () -> Unit = {}
) {
    val viewModel = remember { CompradorFormularioViewModel() }
    val state = viewModel.uiState
    val scrollState = rememberScrollState()
    val editando = idParaEditar != null

    DisposableEffect(viewModel) {
        onDispose { viewModel.onCleared() }
    }

    LaunchedEffect(idParaEditar) {
        idParaEditar?.let(viewModel::carregarPorId)
    }

    LaunchedEffect(state.mensagemSucesso) {
        if (state.mensagemSucesso != null) {
            aoConcluir()
        }
    }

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
            if (maxWidth >= 1000.dp) {
                Row(modifier = Modifier.fillMaxSize()) {
                    BarraLateral(
                        nomeUsuario = nomeUsuario,
                        aoSair = aoSair,
                        aoSelecionarEntidade = aoSelecionarEntidade,
                        itemAtivo = EntidadeNav.CLIENTES,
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
                        FormularioConteudo(
                            state = state,
                            viewModel = viewModel,
                            editando = editando,
                            idParaEditar = idParaEditar,
                            aoVoltar = aoVoltar
                        )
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
                        itemAtivo = EntidadeNav.CLIENTES,
                        modifier = Modifier.fillMaxWidth(),
                        compacta = true
                    )
                    FormularioConteudo(
                        state = state,
                        viewModel = viewModel,
                        editando = editando,
                        idParaEditar = idParaEditar,
                        aoVoltar = aoVoltar
                    )
                }
            }
        }
    }
}

@Composable
private fun FormularioConteudo(
    state: CompradorFormularioViewModel.UiState,
    viewModel: CompradorFormularioViewModel,
    editando: Boolean,
    idParaEditar: Long?,
    aoVoltar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 28.dp),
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
                        text = if (editando) "Editar Cliente" else "Novo Cliente",
                        color = Branco,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = if (editando) {
                            "Atualize os dados do cliente"
                        } else {
                            "Cadastre um novo cliente"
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
                    containerColor = Painel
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
                    if (editando && state.carregando && state.idEmEdicao == null) {
                        CircularProgressIndicator(
                            color = Ciano,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }

                    CampoTexto(
                        valor = state.nome,
                        aoMudarValor = viewModel::aoMudarNome,
                        rotulo = "NOME",
                        placeholder = "Ex: João da Silva",
                        mensagemErro = state.erroNome,
                        tecladoOpcoes = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next
                        )
                    )

                    CampoTexto(
                        valor = state.cpf,
                        aoMudarValor = viewModel::aoMudarCpf,
                        rotulo = "CPF",
                        placeholder = "Opcional - 11 dígitos",
                        mensagemErro = state.erroCpf,
                        tecladoOpcoes = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Next
                        )
                    )

                    CampoTexto(
                        valor = state.email,
                        aoMudarValor = viewModel::aoMudarEmail,
                        rotulo = "EMAIL",
                        placeholder = "Opcional",
                        mensagemErro = state.erroEmail,
                        tecladoOpcoes = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        )
                    )

                    CampoTexto(
                        valor = state.telefone,
                        aoMudarValor = viewModel::aoMudarTelefone,
                        rotulo = "TELEFONE",
                        placeholder = "Opcional - com DDD",
                        mensagemErro = state.erroTelefone,
                        tecladoOpcoes = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Next
                        )
                    )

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
                        texto = when {
                            state.carregando -> "Gravando..."
                            editando -> "Salvar Alterações"
                            else -> "Gravar"
                        },
                        onClick = { viewModel.gravar() },
                        habilitado = !state.carregando &&
                                (!editando || state.idEmEdicao == idParaEditar)
                    )

                    TextButton(
                        onClick = { viewModel.limparCampos() },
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
