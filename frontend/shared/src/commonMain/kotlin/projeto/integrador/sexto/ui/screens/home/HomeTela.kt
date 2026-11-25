package projeto.integrador.sexto.ui.screens.home

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import projeto.integrador.sexto.ui.components.BarraLateral
import projeto.integrador.sexto.ui.theme.AzulCampo
import projeto.integrador.sexto.ui.theme.AzulEscuro
import projeto.integrador.sexto.ui.theme.AzulFundo
import projeto.integrador.sexto.ui.theme.Borda
import projeto.integrador.sexto.ui.theme.Branco
import projeto.integrador.sexto.ui.theme.Ciano
import projeto.integrador.sexto.ui.theme.CinzaTexto
import projeto.integrador.sexto.ui.theme.Painel
import projeto.integrador.sexto.ui.theme.PainelEscuro
import projeto.integrador.sexto.ui.theme.RosaErro
import projeto.integrador.sexto.ui.theme.Verde

private val CorBotaoFundo = AzulCampo
private val CorBotaoBorda = Ciano.copy(alpha = 0.35f)

@Composable
fun HomeTela(
    nomeUsuario: String,
    aoSair: () -> Unit,
    aoSelecionarEntidade: (String) -> Unit
) {
    val viewModel = remember(nomeUsuario) { HomeViewModel(nomeUsuario) }
    val state = viewModel.uiState

    DisposableEffect(viewModel) {
        onDispose { viewModel.onCleared() }
    }

    LaunchedEffect(state.indiceSelecionado) {
        if (state.aquariosMonitorados.isNotEmpty()) {
            delay(8000)
            viewModel.proximoAquario()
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
                        modifier = Modifier
                            .width(263.dp)
                            .fillMaxHeight(),
                        compacta = false
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                    ) {
                        ConteudoDashboard(
                            viewModel = viewModel,
                            state = state,
                            aoSelecionarEntidade = aoSelecionarEntidade,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    BarraLateral(
                        nomeUsuario = nomeUsuario,
                        aoSair = aoSair,
                        aoSelecionarEntidade = aoSelecionarEntidade,
                        modifier = Modifier.fillMaxWidth(),
                        compacta = true
                    )
                    ConteudoDashboard(
                        viewModel = viewModel,
                        state = state,
                        aoSelecionarEntidade = aoSelecionarEntidade,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

private fun textoAquariosMonitorados(quantidade: Int): String {
    return if (quantidade == 1) "1 aquário monitorado" else "$quantidade aquários monitorados"
}

// ---------------------------------------------------------------------------
// Conteudo principal
// ---------------------------------------------------------------------------

@Composable
private fun ConteudoDashboard(
    viewModel: HomeViewModel,
    state: HomeViewModel.UiState,
    aoSelecionarEntidade: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(start = 30.dp, end = 24.dp, top = 31.dp, bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        when {
            state.carregando -> CaixaCarregando()

            state.erro != null -> CaixaErro(
                mensagem = state.erro,
                aoTentarNovamente = { viewModel.carregarDados() }
            )

            state.aquarios.isEmpty() -> CaixaSemAquarios()

            else -> {
                TopbarDashboard(viewModel = viewModel, state = state)
                SecaoEstatisticas(state = state)
                if (!state.semAquarioMonitorado) {
                    PainelGrafico(state = state, aoSelecionarEntidade = aoSelecionarEntidade)
                }
                GradeInferior(state = state, aoSelecionarEntidade = aoSelecionarEntidade)
            }
        }
    }
}

@Composable
private fun CaixaSemAquarios() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(19.dp))
            .background(Painel)
            .border(1.dp, Borda, RoundedCornerShape(19.dp))
            .padding(horizontal = 28.dp, vertical = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            painter = IcoAquario,
            contentDescription = null,
            tint = CinzaTexto,
            modifier = Modifier.size(42.dp)
        )
        Text(
            text = "Nenhum aquário disponível para monitoramento",
            color = Branco,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Cadastre um aquário e associe um dispositivo IoT para começar a acompanhar as leituras.",
            color = CinzaTexto,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun CaixaCarregando() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(320.dp),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = Ciano)
    }
}

@Composable
private fun CaixaErro(
    mensagem: String,
    aoTentarNovamente: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(19.dp))
            .background(Painel)
            .border(1.dp, Borda, RoundedCornerShape(19.dp))
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = mensagem,
            color = RosaErro,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
        BotaoPainel(texto = "Tentar novamente", onClick = aoTentarNovamente)
    }
}

@Composable
private fun TopbarDashboard(
    viewModel: HomeViewModel,
    state: HomeViewModel.UiState
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        if (maxWidth >= 860.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                Saudacao(state = state)
                CarrosselAquarios(state = state, viewModel = viewModel, modifier = Modifier.weight(1f))
                BotaoNotificacao(temAlerta = state.totalAlertasAtivos > 0)
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Saudacao(state = state, modifier = Modifier.weight(1f))
                    BotaoNotificacao(temAlerta = state.totalAlertasAtivos > 0)
                }
                CarrosselAquarios(state = state, viewModel = viewModel, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun Saudacao(
    state: HomeViewModel.UiState,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = state.saudacao,
            color = Branco,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(5.dp))
        Text(
            text = state.subtitulo,
            color = CinzaTexto,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun CarrosselAquarios(
    state: HomeViewModel.UiState,
    viewModel: HomeViewModel,
    modifier: Modifier = Modifier
) {
    val nomeSelecionado = state.aquariosMonitorados.getOrNull(state.indiceSelecionado)?.nome ?: "Nenhum"

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Painel)
            .border(1.dp, Borda, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SetaCarrossel(icone = IcoSetaEsquerda, descricao = "Aquário anterior") {
            viewModel.aquarioAnterior()
        }

        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "AQUÁRIO SELECIONADO",
                color = CinzaTexto,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.7.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = nomeSelecionado,
                color = Branco,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }

        SetaCarrossel(icone = IcoSetaDireita, descricao = "Próximo aquário") {
            viewModel.proximoAquario()
        }
    }
}

@Composable
private fun SetaCarrossel(
    icone: Painter,
    descricao: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(CorBotaoFundo)
            .border(1.dp, CorBotaoBorda, RoundedCornerShape(9.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icone, contentDescription = descricao, tint = Ciano, modifier = Modifier.size(17.dp))
    }
}

@Composable
private fun BotaoNotificacao(temAlerta: Boolean) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Painel)
            .border(1.dp, Borda, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(IcoSino, contentDescription = "Notificações", tint = Branco, modifier = Modifier.size(19.dp))
        if (temAlerta) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 8.dp)
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(RosaErro)
            )
        }
    }
}

private data class DadosEstatistica(
    val rotulo: String,
    val valor: String,
    val nota: String?,
    val corNota: Color,
    val icone: Painter,
    val fundoIcone: Color,
    val corIcone: Color,
    val bordaAlerta: Boolean = false
)

@Composable
private fun SecaoEstatisticas(state: HomeViewModel.UiState) {
    val selecionado = state.aquariosMonitorados.getOrNull(state.indiceSelecionado)
    val nomeComAlerta = state.aquariosMonitorados.firstOrNull { it.foraDoIdeal }?.nome

    val cartoes = buildList {
        // Temperatura e pH so fazem sentido com algum aquario monitorado.
        if (!state.semAquarioMonitorado) {
            add(
                DadosEstatistica(
                    rotulo = "TEMPERATURA ATUAL",
                    valor = selecionado?.temperatura ?: "N/A",
                    nota = selecionado?.observacaoTemperatura,
                    corNota = if (selecionado?.monitorado == true && !selecionado.foraDoIdeal) Verde else RosaErro,
                    icone = IcoTermometro,
                    fundoIcone = RosaErro,
                    corIcone = Ciano
                )
            )
            add(
                DadosEstatistica(
                    rotulo = "PH DA ÁGUA",
                    valor = "Indisponível",
                    nota = null,
                    corNota = Verde,
                    icone = IcoPh,
                    fundoIcone = CorBotaoFundo,
                    corIcone = RosaErro
                )
            )
        }

        add(
            DadosEstatistica(
                rotulo = "AQUÁRIOS ATIVOS",
                valor = state.totalAquariosAtivos.toString(),
                nota = textoAquariosMonitorados(state.totalMonitorados),
                corNota = Verde,
                icone = IcoPeixe,
                fundoIcone = RosaErro,
                corIcone = Ciano
            )
        )
        add(
            DadosEstatistica(
                rotulo = "ALERTAS PENDENTES",
                valor = state.totalAlertasAtivos.toString(),
                nota = nomeComAlerta?.let { "Verificar Aquário $it" },
                corNota = RosaErro,
                icone = IcoAlertaTriangulo,
                fundoIcone = CorBotaoFundo,
                corIcone = RosaErro,
                bordaAlerta = state.totalAlertasAtivos > 0
            )
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        when {
            maxWidth >= 900.dp -> Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                cartoes.forEach { dados ->
                    CartaoEstatistica(dados = dados, modifier = Modifier.weight(1f))
                }
            }

            maxWidth >= 520.dp -> Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                cartoes.chunked(2).forEach { linha ->
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        linha.forEach { dados ->
                            CartaoEstatistica(dados = dados, modifier = Modifier.weight(1f))
                        }
                        if (linha.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            else -> Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                cartoes.forEach { dados ->
                    CartaoEstatistica(dados = dados, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun CartaoEstatistica(
    dados: DadosEstatistica,
    modifier: Modifier = Modifier
) {
    // Borda vermelha apenas quando ha alerta ativo; caso contrario usa a borda padrao.
    val borda = if (dados.bordaAlerta) RosaErro.copy(alpha = 0.7f) else Borda

    Column(
        modifier = modifier
            .height(150.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Painel)
            .border(1.dp, borda, RoundedCornerShape(16.dp))
            .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = dados.rotulo,
                color = CinzaTexto,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(dados.fundoIcone),
                contentAlignment = Alignment.Center
            ) {
                Icon(dados.icone, contentDescription = null, tint = dados.corIcone, modifier = Modifier.size(18.dp))
            }
        }

        Spacer(Modifier.height(15.dp))

        Text(
            text = dados.valor,
            color = Branco,
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Spacer(Modifier.height(7.dp))

        if (dados.nota != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(dados.corNota)
                )
                Text(
                    text = dados.nota,
                    color = CinzaTexto,
                    fontSize = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun PainelGrafico(
    state: HomeViewModel.UiState,
    aoSelecionarEntidade: (String) -> Unit
) {
    val selecionado = state.aquariosMonitorados.getOrNull(state.indiceSelecionado)
    val faixaIdeal = selecionado?.faixaIdeal

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 350.dp)
            .clip(RoundedCornerShape(19.dp))
            .background(Painel)
            .border(1.dp, Borda, RoundedCornerShape(19.dp))
            .padding(start = 22.dp, end = 22.dp, top = 23.dp, bottom = 17.dp)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            if (maxWidth >= 620.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TituloGrafico(nome = selecionado?.nome, modifier = Modifier.weight(1f))
                    LegendaGrafico(faixaIdeal = faixaIdeal)
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    TituloGrafico(nome = selecionado?.nome)
                    LegendaGrafico(faixaIdeal = faixaIdeal)
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        val pontos = selecionado?.pontos.orEmpty()
        if (pontos.isEmpty()) {
            GraficoIndisponivel(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(205.dp)
            )
        } else {
            GraficoTemperatura(
                pontos = pontos,
                escala = selecionado?.escala.orEmpty(),
                faixaIdeal = faixaIdeal,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(205.dp)
            )
        }

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            BotaoPainel(texto = "Visualizar leituras") {
                aoSelecionarEntidade("Leituras de Temperatura")
            }
        }
    }
}

@Composable
private fun TituloGrafico(
    nome: String?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "Monitoramento de Temperatura — ${nome ?: "-"}",
            color = Branco,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(5.dp))
        Text(
            text = "Parâmetro crítico de estabilidade biológica",
            color = CinzaTexto,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun LegendaGrafico(faixaIdeal: FaixaIdealDashboard?) {
    Row(horizontalArrangement = Arrangement.spacedBy(15.dp)) {
        ItemLegenda(cor = Ciano, texto = "Temp. (°C)")
        if (faixaIdeal != null) {
            ItemLegenda(
                cor = Color(0xFF168C91).copy(alpha = 0.55f),
                texto = faixaIdeal.texto
            )
        }
    }
}

@Composable
private fun ItemLegenda(cor: Color, texto: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            Modifier
                .height(7.dp)
                .width(13.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(cor)
        )
        Text(text = texto, color = CinzaTexto, fontSize = 10.sp, maxLines = 1)
    }
}

@Composable
private fun BotaoPainel(
    texto: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .height(34.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(CorBotaoFundo)
            .border(1.dp, CorBotaoBorda, RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 15.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = texto,
            color = Ciano,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun GraficoIndisponivel(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(PainelEscuro)
            .border(1.dp, Borda, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "INDISPONÍVEL",
                color = CinzaTexto,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Sem leituras de temperatura para este aquário",
                color = CinzaTexto,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun GraficoTemperatura(
    pontos: List<PontoTemperaturaDashboard>,
    escala: List<MarcadorEscalaDashboard>,
    faixaIdeal: FaixaIdealDashboard?,
    modifier: Modifier = Modifier
) {
    val medidor = rememberTextMeasurer()
    val estiloEixo = TextStyle(color = CinzaTexto, fontSize = 10.sp)
    val estiloGraduacao = TextStyle(color = CinzaTexto, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    val estiloFaixa = TextStyle(color = Color(0xFF00EF9B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
    val estiloBalao = TextStyle(color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    val estiloBalaoHora = TextStyle(color = CinzaTexto, fontSize = 9.sp)

    val posicoesX = listOf(30f, 170f, 310f, 450f, 590f, 730f, 870f, 1010f, 1150f)
    var indiceAtivo by remember { mutableStateOf<Int?>(null) }

    Canvas(
        modifier = modifier.pointerInput(pontos) {
            awaitPointerEventScope {
                while (true) {
                    val evento = awaitPointerEvent()
                    when (evento.type) {
                        PointerEventType.Move, PointerEventType.Enter -> {
                            val posicao = evento.changes.firstOrNull()?.position
                            indiceAtivo = posicao?.let {
                                localizarPonto(
                                    x = it.x,
                                    y = it.y,
                                    largura = size.width.toFloat(),
                                    altura = size.height.toFloat(),
                                    pontos = pontos,
                                    posicoesX = posicoesX
                                )
                            }
                        }

                        PointerEventType.Exit -> indiceAtivo = null
                        else -> Unit
                    }
                }
            }
        }
    ) {
        val larguraSvg = 1200f
        val alturaSvg = 218f
        val escalaX = size.width / larguraSvg
        val escalaY = size.height / alturaSvg

        fun px(v: Float) = v * escalaX
        fun py(v: Float) = v * escalaY

        if (faixaIdeal != null) {
            drawRect(
                color = Color(0xFF087F7C),
                topLeft = Offset(px(0f), py(faixaIdeal.yTopo)),
                size = Size(px(1170f), py(faixaIdeal.yBase) - py(faixaIdeal.yTopo)),
                alpha = 0.22f
            )

            val tracejado = PathEffect.dashPathEffect(floatArrayOf(4f, 5f))
            drawLine(
                color = Color(0xFF00DF9B),
                start = Offset(px(0f), py(faixaIdeal.yTopo)),
                end = Offset(px(1170f), py(faixaIdeal.yTopo)),
                strokeWidth = 1.4f,
                pathEffect = tracejado,
                alpha = 0.65f
            )
            drawLine(
                color = Color(0xFF00DF9B),
                start = Offset(px(0f), py(faixaIdeal.yBase)),
                end = Offset(px(1170f), py(faixaIdeal.yBase)),
                strokeWidth = 1.4f,
                pathEffect = tracejado,
                alpha = 0.65f
            )
        }

        // Marcadores neutros do eixo vertical, no meio termo entre a faixa ideal
        // e a folga de +/- 3 °C, na cor dos demais numeros do dashboard.
        escala.forEach { marcador ->
            val alturaTexto = medidor.measure(marcador.texto, estiloGraduacao).size.height.toFloat()
            drawText(
                medidor,
                marcador.texto,
                topLeft = Offset(px(7f), py(marcador.y) - alturaTexto / 2f),
                style = estiloGraduacao
            )
        }

        // Rotulos verdes nos limites da faixa ideal, para identificar a faixa.
        if (faixaIdeal != null) {
            listOf(
                faixaIdeal.rotuloTopo to faixaIdeal.yTopo,
                faixaIdeal.rotuloBase to faixaIdeal.yBase
            ).forEach { (rotulo, y) ->
                val alturaRotulo = medidor.measure(rotulo, estiloFaixa).size.height.toFloat()
                drawText(
                    medidor,
                    rotulo,
                    topLeft = Offset(px(7f), py(y) - alturaRotulo / 2f),
                    style = estiloFaixa
                )
            }
        }

        if (pontos.isNotEmpty()) {
            val caminho = Path()
            pontos.forEachIndexed { indice, ponto ->
                val posicao = posicoesX.getOrNull(indice) ?: return@forEachIndexed
                if (indice == 0) {
                    caminho.moveTo(px(posicao), py(ponto.y))
                } else {
                    caminho.lineTo(px(posicao), py(ponto.y))
                }
            }

            drawPath(
                path = caminho,
                color = Ciano,
                style = Stroke(width = 2.7f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            val ativo = indiceAtivo
            pontos.forEachIndexed { indice, ponto ->
                val posicao = posicoesX.getOrNull(indice) ?: return@forEachIndexed
                val centro = Offset(px(posicao), py(ponto.y))
                if (indice == ativo) {
                    drawCircle(color = Ciano.copy(alpha = 0.28f), radius = 7f, center = centro)
                }
                drawCircle(color = Ciano, radius = 2.7f, center = centro)
                drawCircle(color = Painel, radius = 2.7f, center = centro, style = Stroke(width = 1.5f))
            }
        }

        // Rotulos do eixo horizontal: horario real de cada leitura.
        pontos.forEachIndexed { indice, ponto ->
            val posicao = posicoesX.getOrNull(indice) ?: return@forEachIndexed
            val larguraTexto = medidor.measure(ponto.hora, estiloEixo).size.width.toFloat()
            val inicio = if (indice == pontos.lastIndex) px(posicao) - larguraTexto else px(posicao)
            drawText(medidor, ponto.hora, topLeft = Offset(inicio, py(196f)), style = estiloEixo)
        }

        // Balao com a leitura do ponto sob o cursor.
        val ativo = indiceAtivo
        if (ativo != null && ativo in pontos.indices) {
            val posicao = posicoesX.getOrNull(ativo)
            if (posicao != null) {
                val centroX = px(posicao)
                val centroY = py(pontos[ativo].y)

                val layoutValor = medidor.measure(pontos[ativo].temperatura, estiloBalao)
                val layoutHora = medidor.measure(pontos[ativo].hora, estiloBalaoHora)
                val paddingH = 9f
                val paddingV = 6f
                val espaco = 3f
                val larguraConteudo = maxOf(layoutValor.size.width, layoutHora.size.width).toFloat()
                val larguraCaixa = larguraConteudo + paddingH * 2f
                val alturaCaixa = layoutValor.size.height + layoutHora.size.height + espaco + paddingV * 2f
                val caixaX = (centroX - larguraCaixa / 2f)
                    .coerceIn(0f, (size.width - larguraCaixa).coerceAtLeast(0f))
                val caixaY = (centroY - alturaCaixa - 16f).coerceAtLeast(0f)
                val canto = CornerRadius(8f, 8f)

                drawRoundRect(
                    color = Color(0xFF0C2A46),
                    topLeft = Offset(caixaX, caixaY),
                    size = Size(larguraCaixa, alturaCaixa),
                    cornerRadius = canto
                )
                drawRoundRect(
                    color = Ciano,
                    topLeft = Offset(caixaX, caixaY),
                    size = Size(larguraCaixa, alturaCaixa),
                    cornerRadius = canto,
                    style = Stroke(width = 1.2f)
                )

                val seta = Path().apply {
                    moveTo(centroX, centroY - 3f)
                    lineTo(centroX - 6f, caixaY + alturaCaixa)
                    lineTo(centroX + 6f, caixaY + alturaCaixa)
                    close()
                }
                drawPath(seta, color = Color(0xFF0C2A46))

                drawText(
                    medidor,
                    pontos[ativo].temperatura,
                    topLeft = Offset(caixaX + paddingH, caixaY + paddingV),
                    style = estiloBalao
                )
                drawText(
                    medidor,
                    pontos[ativo].hora,
                    topLeft = Offset(caixaX + paddingH, caixaY + paddingV + layoutValor.size.height + espaco),
                    style = estiloBalaoHora
                )
            }
        }
    }
}

/**
 * Retorna o indice do ponto mais proximo do cursor, dentro de um raio de
 * tolerancia, ou null se nenhum ponto estiver sob o ponteiro.
 */
private fun localizarPonto(
    x: Float,
    y: Float,
    largura: Float,
    altura: Float,
    pontos: List<PontoTemperaturaDashboard>,
    posicoesX: List<Float>
): Int? {
    if (largura <= 0f || altura <= 0f) return null

    val escalaX = largura / 1200f
    val escalaY = altura / 218f
    var melhorIndice: Int? = null
    var melhorDistancia = Float.MAX_VALUE

    pontos.forEachIndexed { indice, ponto ->
        val posicao = posicoesX.getOrNull(indice) ?: return@forEachIndexed
        val dx = posicao * escalaX - x
        val dy = ponto.y * escalaY - y
        val distancia = dx * dx + dy * dy
        if (distancia < melhorDistancia) {
            melhorDistancia = distancia
            melhorIndice = indice
        }
    }

    return if (melhorDistancia <= 24f * 24f) melhorIndice else null
}

@Composable
private fun GradeInferior(
    state: HomeViewModel.UiState,
    aoSelecionarEntidade: (String) -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        if (maxWidth >= 820.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                CardMeusAquarios(state = state, aoSelecionarEntidade = aoSelecionarEntidade, modifier = Modifier.weight(1f))
                CardUltimosAlertas(state = state, aoSelecionarEntidade = aoSelecionarEntidade, modifier = Modifier.weight(1f))
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                CardMeusAquarios(state = state, aoSelecionarEntidade = aoSelecionarEntidade, modifier = Modifier.fillMaxWidth())
                CardUltimosAlertas(state = state, aoSelecionarEntidade = aoSelecionarEntidade, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun CardMeusAquarios(
    state: HomeViewModel.UiState,
    aoSelecionarEntidade: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Aquarios VENDIDO ou INATIVO nao aparecem nesta lista.
    val aquariosVisiveis = state.aquarios.filter { it.ativo }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(19.dp))
            .background(Painel)
            .border(1.dp, Borda, RoundedCornerShape(19.dp))
            .padding(start = 22.dp, end = 22.dp, top = 23.dp, bottom = 21.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Meus Aquários",
                color = Branco,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            LinkSecao(texto = "Ver Todos (${aquariosVisiveis.size})") {
                aoSelecionarEntidade("Aquarios")
            }
        }

        Spacer(Modifier.height(15.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            aquariosVisiveis.forEach { aquario ->
                ItemAquario(aquario = aquario)
            }
        }
    }
}

@Composable
private fun ItemAquario(aquario: AquarioDashboard) {
    // Icone e cor seguem o estado de monitoramento do aquario:
    // - monitorado (dispositivo ONLINE) -> peixinho, em verde;
    // - com dispositivo, mas offline -> peixe cortado, em rosa;
    // - sem nenhum dispositivo IoT -> icone de aquario (tanque), neutro.
    val icone = when {
        aquario.monitorado -> IcoPeixe
        aquario.possuiDispositivo -> IcoPeixeOffline
        else -> IcoAquario
    }
    val corIcone = when {
        aquario.monitorado -> Verde
        aquario.possuiDispositivo -> RosaErro
        else -> CinzaTexto
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
            .clip(RoundedCornerShape(13.dp))
            .border(1.dp, Borda, RoundedCornerShape(13.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(CorBotaoFundo),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = icone,
                contentDescription = null,
                tint = corIcone,
                modifier = Modifier.size(19.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = aquario.nome,
                color = Branco,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "${aquario.tipo} · ${aquario.volumeLitros} Litros",
                color = CinzaTexto,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Text(
            text = aquario.temperatura,
            color = Branco,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )

        Box(
            Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (aquario.monitorado) Verde else RosaErro)
        )
    }
}

@Composable
private fun CardUltimosAlertas(
    state: HomeViewModel.UiState,
    aoSelecionarEntidade: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Borda vermelha apenas quando ha alertas; caso contrario usa a borda padrao.
    val borda = if (state.alertas.isNotEmpty()) RosaErro.copy(alpha = 0.7f) else Borda

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(19.dp))
            .background(Painel)
            .border(1.dp, borda, RoundedCornerShape(19.dp))
            .padding(start = 22.dp, end = 22.dp, top = 23.dp, bottom = 21.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Últimos Alertas",
                color = Branco,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            LinkSecao(texto = "Ver Histórico") {
                aoSelecionarEntidade("Alertas")
            }
        }

        Spacer(Modifier.height(15.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(27.dp)
        ) {
            state.alertas.forEachIndexed { index, alerta ->
                ItemAlerta(
                    alerta = alerta,
                    mostrarLinha = index < state.alertas.lastIndex
                )
            }
        }
    }
}

@Composable
private fun ItemAlerta(
    alerta: AlertaDashboard,
    mostrarLinha: Boolean
) {
    val eAlerta = alerta.tipo == TipoAlertaDashboard.ALERTA

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                if (mostrarLinha) {
                    val posicaoX = 11.5.dp.toPx()
                    drawLine(
                        color = Color(0xFF47709C),
                        start = Offset(posicaoX, 11.5.dp.toPx()),
                        end = Offset(posicaoX, size.height + 27.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            },
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(23.dp)
                .clip(CircleShape)
                .background(RosaErro.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = if (eAlerta) IcoAlertaCirculo else IcoAlimentacao,
                contentDescription = null,
                tint = RosaErro,
                modifier = Modifier.size(13.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = alerta.titulo,
                color = RosaErro,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = alerta.detalhe,
                color = CinzaTexto,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun LinkSecao(
    texto: String,
    onClick: () -> Unit
) {
    Text(
        text = texto,
        color = Ciano,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        modifier = Modifier.clickable(onClick = onClick)
    )
}
