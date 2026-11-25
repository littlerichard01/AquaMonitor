package projeto.integrador.sexto.ui.screens.programacaoAlimentacao

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import projeto.integrador.sexto.data.dto.ProgramacaoAlimentacaoResponseDto
import projeto.integrador.sexto.ui.components.BarraLateral
import projeto.integrador.sexto.ui.components.Botao
import projeto.integrador.sexto.ui.components.EntidadeNav
import projeto.integrador.sexto.ui.screens.home.IcoLapis
import projeto.integrador.sexto.ui.screens.home.IcoLixeira
import projeto.integrador.sexto.ui.screens.home.IcoLupa
import projeto.integrador.sexto.ui.theme.AzulCampo
import projeto.integrador.sexto.ui.theme.AzulEscuro
import projeto.integrador.sexto.ui.theme.AzulFundo
import projeto.integrador.sexto.ui.theme.Branco
import projeto.integrador.sexto.ui.theme.Ciano
import projeto.integrador.sexto.ui.theme.CinzaTexto
import projeto.integrador.sexto.ui.theme.RosaErro

@Composable
fun MinhasProgramacoesAlimentacaoTela(
    nomeUsuario: String,
    aoNovaProgramacao: () -> Unit,
    aoEditarProgramacao: (Long) -> Unit,
    aoSair: () -> Unit,
    aoSelecionarEntidade: (String) -> Unit
) {
    val viewModel = remember { MinhasProgramacoesAlimentacaoViewModel() }
    DisposableEffect(viewModel) {
        onDispose { viewModel.onCleared() }
    }
    val state = viewModel.uiState
    val scrollState = rememberScrollState()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.carregar()
    }

    Scaffold(containerColor = AzulFundo) { paddingInterno ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(AzulEscuro, Color(0xFF0A345B), AzulFundo)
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
                        itemAtivo = EntidadeNav.PROGRAMACOES_ALIMENTACAO,
                        modifier = Modifier.width(263.dp).fillMaxHeight()
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(scrollState)
                    ) {
                        ConteudoMinhasProgramacoes(
                            state = state,
                            viewModel = viewModel,
                            aoNovaProgramacao = aoNovaProgramacao,
                            aoEditarProgramacao = aoEditarProgramacao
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
                        itemAtivo = EntidadeNav.PROGRAMACOES_ALIMENTACAO,
                        modifier = Modifier.fillMaxWidth(),
                        compacta = true
                    )
                    ConteudoMinhasProgramacoes(
                        state = state,
                        viewModel = viewModel,
                        aoNovaProgramacao = aoNovaProgramacao,
                        aoEditarProgramacao = aoEditarProgramacao
                    )
                }
            }
        }
    }
}

@Composable
private fun ConteudoMinhasProgramacoes(
    state: MinhasProgramacoesAlimentacaoViewModel.UiState,
    viewModel: MinhasProgramacoesAlimentacaoViewModel,
    aoNovaProgramacao: () -> Unit,
    aoEditarProgramacao: (Long) -> Unit
) {
    var programacaoParaExcluir by remember {
        mutableStateOf<ProgramacaoAlimentacaoResponseDto?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 1040.dp)
                .fillMaxWidth()
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                if (maxWidth >= 1000.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CabecalhoMinhasProgramacoes(total = state.programacoes.size)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CampoBuscaProgramacoes(
                                valor = state.busca,
                                aoMudarValor = viewModel::aoMudarBusca,
                                modifier = Modifier.width(260.dp)
                            )
                            Botao(
                                texto = "Nova Programação",
                                onClick = aoNovaProgramacao,
                                modifier = Modifier.width(190.dp)
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CabecalhoMinhasProgramacoes(total = state.programacoes.size)
                        CampoBuscaProgramacoes(
                            valor = state.busca,
                            aoMudarValor = viewModel::aoMudarBusca,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Botao(
                            texto = "Nova Programação",
                            onClick = aoNovaProgramacao,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f), thickness = 1.dp)
            Spacer(Modifier.height(24.dp))

            when {
                state.carregando -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Ciano)
                    }
                }

                state.erroGeral != null -> {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(state.erroGeral, color = RosaErro, fontSize = 14.sp)
                        Botao(
                            texto = "Tentar novamente",
                            onClick = viewModel::carregar,
                            modifier = Modifier.widthIn(max = 220.dp)
                        )
                    }
                }

                state.programacoesFiltradas.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (state.busca.isBlank()) {
                                "Nenhuma programação de alimentação cadastrada."
                            } else {
                                "Nenhuma programação encontrada para \"${state.busca}\"."
                            },
                            color = CinzaTexto,
                            fontSize = 14.sp
                        )
                    }
                }

                else -> {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val colunas = when {
                            maxWidth >= 840.dp -> 3
                            maxWidth >= 540.dp -> 2
                            else -> 1
                        }
                        val linhas = state.programacoesFiltradas.chunked(colunas)

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            linhas.forEach { grupo ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                                ) {
                                    grupo.forEach { programacao ->
                                        CardProgramacao(
                                            programacao = programacao,
                                            aoEditar = { aoEditarProgramacao(programacao.id) },
                                            aoExcluir = { programacaoParaExcluir = programacao },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(colunas - grupo.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    programacaoParaExcluir?.let { programacao ->
        AlertDialog(
            onDismissRequest = { programacaoParaExcluir = null },
            shape = RoundedCornerShape(18.dp),
            containerColor = Color(0xFF153F70),
            title = {
                Text(
                    text = "Excluir programação",
                    color = Branco,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Deseja excluir a programação das ${programacao.horario} do aquário \"${programacao.aquario.nome}\"?",
                    color = CinzaTexto,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !state.carregando,
                    onClick = {
                        viewModel.apagar(programacao.id)
                        programacaoParaExcluir = null
                    }
                ) {
                    Text("Excluir", color = RosaErro, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { programacaoParaExcluir = null }) {
                    Text("Cancelar", color = CinzaTexto)
                }
            }
        )
    }
}

@Composable
private fun CabecalhoMinhasProgramacoes(total: Int) {
    Column {
        Text(
            text = "Minhas Programações de Alimentação",
            color = Branco,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (total == 1) {
                "1 programação cadastrada"
            } else {
                "$total programações cadastradas"
            },
            color = CinzaTexto,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun CampoBuscaProgramacoes(
    valor: String,
    aoMudarValor: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val formato = RoundedCornerShape(12.dp)

    TextField(
        value = valor,
        onValueChange = aoMudarValor,
        placeholder = {
            Text(
                text = "Buscar programações...",
                color = CinzaTexto.copy(alpha = 0.85f),
                fontSize = 13.sp
            )
        },
        leadingIcon = {
            Icon(
                painter = IcoLupa,
                contentDescription = "Buscar",
                tint = CinzaTexto,
                modifier = Modifier.size(18.dp)
            )
        },
        singleLine = true,
        shape = formato,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = AzulCampo,
            unfocusedContainerColor = AzulCampo,
            focusedTextColor = Branco,
            unfocusedTextColor = Branco,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = Ciano
        ),
        modifier = modifier
            .background(AzulCampo, formato)
            .border(1.dp, Color.White.copy(alpha = 0.08f), formato)
    )
}

@Composable
private fun CardProgramacao(
    programacao: ProgramacaoAlimentacaoResponseDto,
    aoEditar: () -> Unit,
    aoExcluir: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formato = RoundedCornerShape(16.dp)
    val corStatus = if (programacao.ativo) Color(0xFF1CE882) else RosaErro

    Card(
        modifier = modifier.border(1.dp, Ciano.copy(alpha = 0.5f), formato),
        shape = formato,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF153F70)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = programacao.horario,
                    color = Branco,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (programacao.ativo) "ATIVA" else "INATIVA",
                        color = if (programacao.ativo) Branco else RosaErro,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(corStatus)
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = programacao.aquario.nome,
                color = Ciano,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Aquário #${programacao.aquario.id}",
                color = CinzaTexto,
                fontSize = 12.sp
            )

            programacao.descricao?.takeIf { it.isNotBlank() }?.let { descricao ->
                Spacer(Modifier.height(8.dp))
                Text(
                    text = descricao,
                    color = CinzaTexto,
                    fontSize = 12.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f), thickness = 1.dp)
            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconeAcaoProgramacao(
                    icone = IcoLapis,
                    descricao = "Editar programação",
                    aoClicar = aoEditar
                )
                Spacer(Modifier.width(10.dp))
                IconeAcaoProgramacao(
                    icone = IcoLixeira,
                    descricao = "Excluir programação",
                    cor = RosaErro,
                    aoClicar = aoExcluir
                )
            }
        }
    }
}

@Composable
private fun IconeAcaoProgramacao(
    icone: Painter,
    descricao: String,
    cor: Color = CinzaTexto,
    aoClicar: () -> Unit
) {
    val formato = RoundedCornerShape(9.dp)

    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(formato)
            .background(AzulCampo)
            .border(1.dp, Color.White.copy(alpha = 0.08f), formato)
            .clickable(onClick = aoClicar),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = icone,
            contentDescription = descricao,
            tint = cor,
            modifier = Modifier.size(15.dp)
        )
    }
}
