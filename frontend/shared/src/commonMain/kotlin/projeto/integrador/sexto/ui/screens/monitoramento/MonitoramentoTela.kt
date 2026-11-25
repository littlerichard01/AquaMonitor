package projeto.integrador.sexto.ui.screens.monitoramento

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
import projeto.integrador.sexto.data.dto.LeituraTemperaturaResponseDto
import projeto.integrador.sexto.ui.components.BarraLateral
import projeto.integrador.sexto.ui.components.Botao
import projeto.integrador.sexto.ui.components.CampoData
import projeto.integrador.sexto.ui.components.CampoSelect
import projeto.integrador.sexto.ui.components.EntidadeNav
import projeto.integrador.sexto.ui.screens.home.IcoAlimentacao
import projeto.integrador.sexto.ui.screens.home.IcoLapis
import projeto.integrador.sexto.ui.screens.home.IcoLixeira
import projeto.integrador.sexto.ui.screens.home.IcoMonitor
import projeto.integrador.sexto.ui.screens.home.IcoSetaEsquerda
import projeto.integrador.sexto.ui.screens.home.IcoSetaDireita
import projeto.integrador.sexto.ui.screens.home.IcoTermometro
import projeto.integrador.sexto.ui.theme.AzulCampo
import projeto.integrador.sexto.ui.theme.AzulEscuro
import projeto.integrador.sexto.ui.theme.AzulFundo
import projeto.integrador.sexto.ui.theme.Borda
import projeto.integrador.sexto.ui.theme.Branco
import projeto.integrador.sexto.ui.theme.Ciano
import projeto.integrador.sexto.ui.theme.CinzaTexto
import projeto.integrador.sexto.ui.theme.Painel
import projeto.integrador.sexto.ui.theme.RosaErro

private const val FILTRO_TODOS = "Todos os aquários"

@Composable
fun MonitoramentoTela(
    nomeUsuario: String,
    aoSair: () -> Unit,
    aoSelecionarEntidade: (String) -> Unit,
    aoNovaLeitura: () -> Unit,
    aoEditarLeitura: (Long) -> Unit,
    aoProgramarAlimentacao: () -> Unit
) {
    val viewModel = remember { MonitoramentoViewModel() }
    val state = viewModel.uiState
    val scrollState = rememberScrollState()

    DisposableEffect(viewModel) {
        onDispose { viewModel.onCleared() }
    }

    // Recarrega as leituras ao voltar do formulário de cadastro/edição.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.carregar()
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
                        itemAtivo = EntidadeNav.MONITORAMENTO,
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
                        ConteudoMonitoramento(
                            state = state,
                            viewModel = viewModel,
                            aoNovaLeitura = aoNovaLeitura,
                            aoEditarLeitura = aoEditarLeitura,
                            aoSelecionarEntidade = aoSelecionarEntidade,
                            aoProgramarAlimentacao = aoProgramarAlimentacao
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
                        itemAtivo = EntidadeNav.MONITORAMENTO,
                        modifier = Modifier.fillMaxWidth(),
                        compacta = true
                    )
                    ConteudoMonitoramento(
                        state = state,
                        viewModel = viewModel,
                        aoNovaLeitura = aoNovaLeitura,
                        aoEditarLeitura = aoEditarLeitura,
                        aoSelecionarEntidade = aoSelecionarEntidade,
                        aoProgramarAlimentacao = aoProgramarAlimentacao
                    )
                }
            }
        }
    }
}

@Composable
private fun ConteudoMonitoramento(
    state: MonitoramentoViewModel.UiState,
    viewModel: MonitoramentoViewModel,
    aoNovaLeitura: () -> Unit,
    aoEditarLeitura: (Long) -> Unit,
    aoSelecionarEntidade: (String) -> Unit,
    aoProgramarAlimentacao: () -> Unit,
    modifier: Modifier = Modifier
) {
    var leituraParaExcluir by remember { mutableStateOf<LeituraTemperaturaResponseDto?>(null) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 1040.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            CabecalhoMonitoramento(total = state.leiturasFiltradas.size)

            HorizontalDivider(
                color = Borda,
                thickness = 1.dp
            )

            PainelFiltros(state = state, viewModel = viewModel)

            PainelAcoesRapidas(
                aoSelecionarEntidade = aoSelecionarEntidade,
                aoProgramarAlimentacao = aoProgramarAlimentacao
            )

            BlocoListagem(
                state = state,
                viewModel = viewModel,
                aoNovaLeitura = aoNovaLeitura,
                aoEditar = aoEditarLeitura,
                aoExcluir = { leituraParaExcluir = it }
            )
        }
    }

    leituraParaExcluir?.let { leitura ->
        AlertDialog(
            onDismissRequest = { leituraParaExcluir = null },
            shape = RoundedCornerShape(18.dp),
            containerColor = Painel,
            title = {
                Text(
                    text = "Excluir Leitura",
                    color = Branco,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Tem certeza que deseja excluir a leitura de " +
                            "${leitura.temperatura} °C do aquário \"${leitura.aquario.nome}\"?",
                    color = CinzaTexto,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.apagar(leitura.id)
                        leituraParaExcluir = null
                    }
                ) {
                    Text(text = "Excluir", color = RosaErro, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { leituraParaExcluir = null }) {
                    Text(text = "Cancelar", color = CinzaTexto)
                }
            }
        )
    }
}

@Composable
private fun CabecalhoMonitoramento(total: Int) {
    Column {
        Text(
            text = "Monitoramento",
            color = Branco,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (total == 1) {
                "1 leitura de temperatura encontrada"
            } else {
                "$total leituras de temperatura encontradas"
            },
            color = CinzaTexto,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun PainelFiltros(
    state: MonitoramentoViewModel.UiState,
    viewModel: MonitoramentoViewModel
) {
    val nomeSelecionado = state.aquarios
        .firstOrNull { it.id == state.aquarioSelecionadoId }
        ?.nome
        ?: FILTRO_TODOS

    val opcoesAquario = listOf(FILTRO_TODOS) + state.aquarios.map { it.nome }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(19.dp))
            .background(Painel)
            .border(1.dp, Borda, RoundedCornerShape(19.dp))
            .padding(horizontal = 22.dp, vertical = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Filtros",
                color = Branco,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            if (state.temFiltroAtivo) {
                Text(
                    text = "Limpar",
                    color = Ciano,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(9.dp))
                        .clickable { viewModel.limparFiltros() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            if (maxWidth >= 720.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    CampoSelect(
                        valor = nomeSelecionado,
                        opcoes = opcoesAquario,
                        aoSelecionar = { texto ->
                            if (texto == FILTRO_TODOS) {
                                viewModel.aoMudarAquarioSelecionado(null)
                            } else {
                                viewModel.aoMudarAquarioSelecionado(
                                    state.aquarios.firstOrNull { it.nome == texto }?.id
                                )
                            }
                        },
                        rotulo = "Aquário",
                        placeholder = "Selecione um aquário",
                        modifier = Modifier.weight(1.4f)
                    )

                    CampoData(
                        valor = state.dataInicio,
                        aoSelecionar = viewModel::aoMudarDataInicio,
                        rotulo = "Data início",
                        modifier = Modifier.weight(1f)
                    )

                    CampoData(
                        valor = state.dataFim,
                        aoSelecionar = viewModel::aoMudarDataFim,
                        rotulo = "Data fim",
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CampoSelect(
                        valor = nomeSelecionado,
                        opcoes = opcoesAquario,
                        aoSelecionar = { texto ->
                            if (texto == FILTRO_TODOS) {
                                viewModel.aoMudarAquarioSelecionado(null)
                            } else {
                                viewModel.aoMudarAquarioSelecionado(
                                    state.aquarios.firstOrNull { it.nome == texto }?.id
                                )
                            }
                        },
                        rotulo = "Aquário",
                        placeholder = "Selecione um aquário",
                        modifier = Modifier.fillMaxWidth()
                    )

                    CampoData(
                        valor = state.dataInicio,
                        aoSelecionar = viewModel::aoMudarDataInicio,
                        rotulo = "Data início",
                        modifier = Modifier.fillMaxWidth()
                    )

                    CampoData(
                        valor = state.dataFim,
                        aoSelecionar = viewModel::aoMudarDataFim,
                        rotulo = "Data fim",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun PainelAcoesRapidas(
    aoSelecionarEntidade: (String) -> Unit,
    aoProgramarAlimentacao: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(19.dp))
            .background(Painel)
            .border(1.dp, Borda, RoundedCornerShape(19.dp))
            .padding(horizontal = 22.dp, vertical = 20.dp)
    ) {
        Text(
            text = "Configurações Rápidas",
            color = Branco,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Ajuste os leitores, os limites de temperatura e a alimentação dos aquários.",
            color = CinzaTexto,
            fontSize = 12.sp
        )

        Spacer(Modifier.height(16.dp))

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            if (maxWidth >= 720.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    BotaoAcaoRapida(
                        icone = IcoMonitor,
                        titulo = "Configurar Leitores",
                        descricao = "Dispositivos IoT",
                        onClick = { aoSelecionarEntidade("Dispositivos IoT") },
                        modifier = Modifier.weight(1f)
                    )
                    BotaoAcaoRapida(
                        icone = IcoTermometro,
                        titulo = "Configurar Limites de Temperatura",
                        descricao = "Configuração de Temperatura",
                        onClick = { aoSelecionarEntidade("Configuracoes de Temperatura") },
                        modifier = Modifier.weight(1f)
                    )
                    BotaoAcaoRapida(
                        icone = IcoAlimentacao,
                        titulo = "Programar Alimentação",
                        descricao = "Programação de Alimentação",
                        onClick = aoProgramarAlimentacao,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BotaoAcaoRapida(
                        icone = IcoMonitor,
                        titulo = "Configurar Leitores",
                        descricao = "Dispositivos IoT",
                        onClick = { aoSelecionarEntidade("Dispositivos IoT") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    BotaoAcaoRapida(
                        icone = IcoTermometro,
                        titulo = "Configurar Limites de Temperatura",
                        descricao = "Configuração de Temperatura",
                        onClick = { aoSelecionarEntidade("Configuracoes de Temperatura") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    BotaoAcaoRapida(
                        icone = IcoAlimentacao,
                        titulo = "Programar Alimentação",
                        descricao = "Programação de Alimentação",
                        onClick = aoProgramarAlimentacao,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun BotaoAcaoRapida(
    icone: Painter,
    titulo: String,
    descricao: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formato = RoundedCornerShape(14.dp)

    Row(
        modifier = modifier
            .clip(formato)
            .background(AzulCampo)
            .border(1.dp, Ciano.copy(alpha = 0.35f), formato)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Ciano.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icone, contentDescription = null, tint = Ciano, modifier = Modifier.size(19.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = titulo,
                color = Branco,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = descricao,
                color = CinzaTexto,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Icon(IcoSetaDireita, contentDescription = null, tint = CinzaTexto, modifier = Modifier.size(15.dp))
    }
}

@Composable
private fun BlocoListagem(
    state: MonitoramentoViewModel.UiState,
    viewModel: MonitoramentoViewModel,
    aoNovaLeitura: () -> Unit,
    aoEditar: (Long) -> Unit,
    aoExcluir: (LeituraTemperaturaResponseDto) -> Unit
) {
    val titulo: @Composable () -> Unit = {
        Text(
            text = "Leituras de Temperatura",
            color = Branco,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(19.dp))
            .background(Painel)
            .border(1.dp, Borda, RoundedCornerShape(19.dp))
            .padding(horizontal = 22.dp, vertical = 20.dp)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            if (maxWidth >= 560.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    titulo()
                    Botao(
                        texto = "Simular Leitura de Temperatura",
                        onClick = aoNovaLeitura,
                        modifier = Modifier.widthIn(max = 300.dp)
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    titulo()
                    Botao(
                        texto = "Simular Leitura de Temperatura",
                        onClick = aoNovaLeitura,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        when {
            state.carregando -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Ciano)
                }
            }

            state.erroGeral != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = state.erroGeral,
                        color = RosaErro,
                        fontSize = 14.sp
                    )
                    Botao(
                        texto = "Tentar novamente",
                        onClick = { viewModel.carregar() },
                        modifier = Modifier.widthIn(max = 220.dp)
                    )
                }
            }

            state.leiturasFiltradas.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (state.temFiltroAtivo) {
                            "Nenhuma leitura encontrada para os filtros selecionados."
                        } else {
                            "Nenhuma leitura de temperatura registrada ainda."
                        },
                        color = CinzaTexto,
                        fontSize = 14.sp
                    )
                }
            }

            else -> {
                GridLeituras(
                    state = state,
                    aoEditar = aoEditar,
                    aoExcluir = aoExcluir
                )

                if (state.totalPaginas > 1) {
                    Spacer(Modifier.height(20.dp))
                    ControlesPaginacao(state = state, viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
private fun GridLeituras(
    state: MonitoramentoViewModel.UiState,
    aoEditar: (Long) -> Unit,
    aoExcluir: (LeituraTemperaturaResponseDto) -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val colunas = when {
            maxWidth >= 840.dp -> 3
            maxWidth >= 540.dp -> 2
            else -> 1
        }

        val linhas = state.leiturasDaPagina.chunked(colunas)

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            linhas.forEach { grupo ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    grupo.forEach { leitura ->
                        CardLeitura(
                            leitura = leitura,
                            aoEditar = { aoEditar(leitura.id) },
                            aoExcluir = { aoExcluir(leitura) },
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

@Composable
private fun CardLeitura(
    leitura: LeituraTemperaturaResponseDto,
    aoEditar: () -> Unit,
    aoExcluir: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formato = RoundedCornerShape(16.dp)

    Card(
        modifier = modifier.border(1.dp, Ciano.copy(alpha = 0.35f), formato),
        shape = formato,
        colors = CardDefaults.cardColors(containerColor = AzulEscuro),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Ciano.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(IcoTermometro, contentDescription = null, tint = Ciano, modifier = Modifier.size(19.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${leitura.temperatura} °C",
                        color = Branco,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = formatarDataHora(leitura.dataHora),
                        color = CinzaTexto,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            HorizontalDivider(color = Borda, thickness = 1.dp)

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Ciano)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = leitura.aquario.nome,
                        color = Branco,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Sensor: ${leitura.dispositivoIoT.nome}",
                        color = CinzaTexto,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconeAcao(
                    icone = IcoLapis,
                    descricao = "Editar leitura",
                    aoClicar = aoEditar
                )

                IconeAcao(
                    icone = IcoLixeira,
                    descricao = "Excluir leitura",
                    cor = RosaErro,
                    aoClicar = aoExcluir
                )
            }
        }
    }
}

@Composable
private fun IconeAcao(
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
            .border(1.dp, Borda, formato)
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

@Composable
private fun ControlesPaginacao(
    state: MonitoramentoViewModel.UiState,
    viewModel: MonitoramentoViewModel
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        BotaoPagina(
            icone = IcoSetaEsquerda,
            descricao = "Página anterior",
            habilitado = state.pagina > 1,
            onClick = { viewModel.paginaAnterior() }
        )

        Text(
            text = "Página ${state.pagina} de ${state.totalPaginas}",
            color = CinzaTexto,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 18.dp)
        )

        BotaoPagina(
            icone = IcoSetaDireita,
            descricao = "Próxima página",
            habilitado = state.pagina < state.totalPaginas,
            onClick = { viewModel.proximaPagina() }
        )
    }
}

@Composable
private fun BotaoPagina(
    icone: Painter,
    descricao: String,
    habilitado: Boolean,
    onClick: () -> Unit
) {
    val formato = RoundedCornerShape(10.dp)
    val cor = if (habilitado) Ciano else CinzaTexto.copy(alpha = 0.4f)

    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(formato)
            .background(AzulCampo)
            .border(1.dp, Borda, formato)
            .clickable(enabled = habilitado, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icone, contentDescription = descricao, tint = cor, modifier = Modifier.size(16.dp))
    }
}

/** Converte "2026-11-24T10:30:00" em "24/11/2026 10:30". */
private fun formatarDataHora(valor: String): String {
    val data = valor.substringBefore("T")
    val hora = valor.substringAfter("T", "").take(5)
    val partes = data.split("-")
    return if (partes.size == 3 && hora.isNotBlank()) {
        "${partes[2]}/${partes[1]}/${partes[0]} $hora"
    } else {
        valor
    }
}
