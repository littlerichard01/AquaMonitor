
package projeto.integrador.sexto.ui.screens.aquario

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import projeto.integrador.sexto.ui.components.CampoSelect
import projeto.integrador.sexto.ui.components.CampoTexto
import projeto.integrador.sexto.ui.components.EntidadeNav
import projeto.integrador.sexto.ui.theme.AzulEscuro
import projeto.integrador.sexto.ui.theme.AzulFundo
import projeto.integrador.sexto.ui.theme.Ciano
import projeto.integrador.sexto.ui.theme.CinzaTexto
import projeto.integrador.sexto.ui.theme.RosaErro
import projeto.integrador.sexto.ui.theme.Branco

@Suppress("UNUSED_PARAMETER")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AquarioFormularioTela(
    aoVoltar: () -> Unit,
    nomeUsuario: String,
    aoSair: () -> Unit,
    aoSelecionarEntidade: (String) -> Unit,
    idParaEditar: Long? = null
) {
    val viewModel = remember { AquarioFormularioViewModel() }
    val scrollState = rememberScrollState()

    DisposableEffect(Unit) {
        onDispose {
            viewModel.onCleared()
        }
    }

    LaunchedEffect(idParaEditar) {
        if (idParaEditar != null) {
            viewModel.carregarPorId(idParaEditar)
        }
    }

    Scaffold(
        containerColor = AzulFundo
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

            if (maxWidth >= 1000.dp) {

                Row(
                    modifier = Modifier.fillMaxSize()
                ) {

                    BarraLateral(
                        nomeUsuario = nomeUsuario,
                        aoSair = aoSair,
                        aoSelecionarEntidade = aoSelecionarEntidade,
                        itemAtivo = EntidadeNav.AQUARIOS,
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
                        ConteudoFormularioAquario(
                            viewModel = viewModel,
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
                        itemAtivo = EntidadeNav.AQUARIOS,
                        modifier = Modifier.fillMaxWidth(),
                        compacta = true
                    )

                    ConteudoFormularioAquario(
                        viewModel = viewModel,
                        aoVoltar = aoVoltar
                    )
                }
            }
        }
    }
}

@Composable
private fun ConteudoFormularioAquario(
    viewModel: AquarioFormularioViewModel,
    aoVoltar: () -> Unit
) {
    val state = viewModel.uiState
    val emEdicao = state.idEmEdicao != null

    val tiposAquario = listOf(
        "AGUA_DOCE",
        "AGUA_SALGADA"
    )

    val statusAquario = listOf(
        "ATIVO",
        "INATIVO",
        "VENDIDO"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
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
                    text = if (emEdicao) "Editar Aquário" else "Novo Aquário",
                    color = Branco,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = if (emEdicao) {
                        "Atualize os dados do aquário"
                    } else {
                        "Cadastre e configure um novo aquário"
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

                    // NOME DO AQUÁRIO
                    CampoTexto(
                        valor = state.nome,
                        aoMudarValor = viewModel::aoMudarNome,
                        rotulo = "NOME DO AQUÁRIO",
                        placeholder = "Ex.: Recife de Coral",
                        mensagemErro = state.erroNome,
                        tecladoOpcoes = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next
                        )
                    )

                    // TIPO DE ÁGUA E VOLUME
                    BoxWithConstraints(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        if (maxWidth >= 500.dp) {

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {

                                CampoSelect(
                                    valor = state.tipo,
                                    opcoes = tiposAquario,
                                    aoSelecionar = viewModel::aoMudarTipo,
                                    rotulo = "TIPO DE ÁGUA",
                                    placeholder = "Selecione o tipo",
                                    mensagemErro = state.erroTipo,
                                    modifier = Modifier.weight(1f)
                                )

                                CampoTexto(
                                    valor = state.volumeLitros,
                                    aoMudarValor = viewModel::aoMudarVolumeLitros,
                                    rotulo = "VOLUME (LITROS)",
                                    placeholder = "Ex.: 250",
                                    mensagemErro = state.erroVolumeLitros,
                                    tecladoOpcoes = KeyboardOptions(
                                        keyboardType = KeyboardType.Decimal,
                                        imeAction = ImeAction.Next
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                        } else {

                            Column(
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {

                                CampoSelect(
                                    valor = state.tipo,
                                    opcoes = tiposAquario,
                                    aoSelecionar = viewModel::aoMudarTipo,
                                    rotulo = "TIPO DE ÁGUA",
                                    placeholder = "Selecione o tipo",
                                    mensagemErro = state.erroTipo
                                )

                                CampoTexto(
                                    valor = state.volumeLitros,
                                    aoMudarValor = viewModel::aoMudarVolumeLitros,
                                    rotulo = "VOLUME (LITROS)",
                                    placeholder = "Ex.: 250",
                                    mensagemErro = state.erroVolumeLitros,
                                    tecladoOpcoes = KeyboardOptions(
                                        keyboardType = KeyboardType.Decimal,
                                        imeAction = ImeAction.Next
                                    )
                                )
                            }
                        }
                    }

                    // LOCALIZAÇÃO E PREÇO
                    BoxWithConstraints(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        if (maxWidth >= 500.dp) {

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {

                                CampoTexto(
                                    valor = state.localizacao,
                                    aoMudarValor = viewModel::aoMudarLocalizacao,
                                    rotulo = "LOCALIZAÇÃO",
                                    placeholder = "Ex.: Sala de estar",
                                    modifier = Modifier.weight(1f),
                                    tecladoOpcoes = KeyboardOptions(
                                        keyboardType = KeyboardType.Text,
                                        imeAction = ImeAction.Next
                                    )
                                )

                                CampoTexto(
                                    valor = state.preco,
                                    aoMudarValor = viewModel::aoMudarPreco,
                                    rotulo = "PREÇO (R$)",
                                    placeholder = "Ex.: 1200,00",
                                    mensagemErro = state.erroPreco,
                                    modifier = Modifier.weight(1f),
                                    tecladoOpcoes = KeyboardOptions(
                                        keyboardType = KeyboardType.Decimal,
                                        imeAction = ImeAction.Next
                                    )
                                )
                            }

                        } else {

                            Column(
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {

                                CampoTexto(
                                    valor = state.localizacao,
                                    aoMudarValor = viewModel::aoMudarLocalizacao,
                                    rotulo = "LOCALIZAÇÃO",
                                    placeholder = "Ex.: Sala de estar",
                                    tecladoOpcoes = KeyboardOptions(
                                        keyboardType = KeyboardType.Text,
                                        imeAction = ImeAction.Next
                                    )
                                )

                                CampoTexto(
                                    valor = state.preco,
                                    aoMudarValor = viewModel::aoMudarPreco,
                                    rotulo = "PREÇO (R$)",
                                    placeholder = "Ex.: 1200,00",
                                    mensagemErro = state.erroPreco,
                                    tecladoOpcoes = KeyboardOptions(
                                        keyboardType = KeyboardType.Decimal,
                                        imeAction = ImeAction.Next
                                    )
                                )
                            }
                        }
                    }

                    // DESCRIÇÃO
                    CampoTexto(
                        valor = state.descricao,
                        aoMudarValor = viewModel::aoMudarDescricao,
                        rotulo = "DESCRIÇÃO",
                        placeholder = "Descreva as características do aquário...",
                        tecladoOpcoes = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Done
                        )
                    )

                    // STATUS
                    CampoSelect(
                        valor = state.status,
                        opcoes = statusAquario,
                        aoSelecionar = viewModel::aoMudarStatus,
                        rotulo = "STATUS",
                        placeholder = "Selecione o status"
                    )

                    // ERRO GERAL
                    state.erroGeral?.let { mensagem ->
                        Text(
                            text = mensagem,
                            color = RosaErro,
                            fontSize = 13.sp
                        )
                    }

                    // MENSAGEM DE SUCESSO
                    state.mensagemSucesso?.let { mensagem ->
                        Text(
                            text = mensagem,
                            color = Ciano,
                            fontSize = 13.sp
                        )
                    }

                    Spacer(Modifier.height(4.dp))

                    // CADASTRAR AQUÁRIO
                    Botao(
                        texto = when {
                            state.carregando && emEdicao -> "Atualizando..."
                            state.carregando -> "Cadastrando..."
                            emEdicao -> "Atualizar Aquário"
                            else -> "Cadastrar Aquário"
                        },
                        onClick = {
                            viewModel.gravar()
                        },
                        habilitado = !state.carregando
                    )

                    // LIMPAR CAMPOS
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

                    // INDICADOR DE CARREGAMENTO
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
