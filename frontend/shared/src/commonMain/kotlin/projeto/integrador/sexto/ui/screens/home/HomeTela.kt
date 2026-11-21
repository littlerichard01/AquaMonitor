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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import projeto.integrador.sexto.ui.theme.BordaDashboard
import projeto.integrador.sexto.ui.theme.Branco
import projeto.integrador.sexto.ui.theme.BarraLateralDashboard
import projeto.integrador.sexto.ui.theme.CianoDashboard
import projeto.integrador.sexto.ui.theme.CinzaDashboard
import projeto.integrador.sexto.ui.theme.FundoDashboard
import projeto.integrador.sexto.ui.theme.PainelDashboard
import projeto.integrador.sexto.ui.theme.RosaDashboard
import projeto.integrador.sexto.ui.theme.RosaErro
import projeto.integrador.sexto.ui.theme.TextoDashboard
import projeto.integrador.sexto.ui.theme.VerdeDashboard

private val CorNavInativo = Color(0xFF83A8C4)
private val CorNavAtivoFundo = Color(0xFF0C416D)
private val CorNavAtivoBorda = Color(0xFF135782)
private val CorBotaoFundo = Color(0xFF244B7C)
private val CorBotaoBorda = Color(0xFF4775A1)

@Composable
fun HomeTela(
    nomeUsuario: String,
    aoSair: () -> Unit,
    aoSelecionarEntidade: (String) -> Unit
) {
    val viewModel = remember(nomeUsuario) { HomeViewModel(nomeUsuario) }
    val state = viewModel.uiState

    LaunchedEffect(state.indiceSelecionado) {
        if (state.aquarios.isNotEmpty()) {
            delay(8000)
            viewModel.proximoAquario()
        }
    }

    Scaffold(containerColor = FundoDashboard) { paddingInterno ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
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

// ---------------------------------------------------------------------------
// Barra lateral
// ---------------------------------------------------------------------------

private data class OpcaoSubmenu(
    val rotulo: String,
    val aoSelecionar: () -> Unit
)

@Composable
private fun BarraLateral(
    nomeUsuario: String,
    aoSair: () -> Unit,
    aoSelecionarEntidade: (String) -> Unit,
    modifier: Modifier = Modifier,
    compacta: Boolean = false
) {
    Column(
        modifier = modifier
            .background(BarraLateralDashboard)
            .padding(22.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            ItemNav(icone = IcoGrade, texto = "Dashboard", ativo = true, onClick = {})

            ItemNav(icone = IcoAquario, texto = "Meus Aquários") {
                aoSelecionarEntidade("Aquarios")
            }

            ItemNavSubmenu(
                icone = IcoPeixe,
                texto = "Meus Peixes",
                opcoes = listOf(
                    OpcaoSubmenu("Minhas Espécimes") { aoSelecionarEntidade("Especimes") },
                    OpcaoSubmenu("Minhas Espécies") { aoSelecionarEntidade("Especies") }
                )
            )

            ItemNav(icone = IcoMonitor, texto = "Monitoramento") {
                aoSelecionarEntidade("Leituras de Temperatura")
            }

            ItemNav(icone = IcoSino, texto = "Alertas") {
                aoSelecionarEntidade("Alertas")
            }

            ItemNav(icone = IcoClientes, texto = "Meus Clientes") {
                aoSelecionarEntidade("Compradores")
            }

            ItemNav(icone = IcoCarrinho, texto = "Minhas Vendas") {
                aoSelecionarEntidade("Vendas")
            }

            ItemNavSubmenu(
                icone = IcoEngrenagem,
                texto = "Configurações",
                opcoes = listOf(
                    OpcaoSubmenu("Configurações do Usuário") { aoSelecionarEntidade("Configuracoes do Usuario") },
                    OpcaoSubmenu("Cadastrar Loja") { aoSelecionarEntidade("Cadastrar Loja") },
                    OpcaoSubmenu("Config. de Temperatura") { aoSelecionarEntidade("Configuracoes de Temperatura") },
                    OpcaoSubmenu("Programações") { aoSelecionarEntidade("Programacoes de Alimentacao") },
                    OpcaoSubmenu("Dispositivos IoT") { aoSelecionarEntidade("Dispositivos IoT") }
                )
            )

            ItemNav(icone = IcoSetaEsquerda, texto = "Sair", onClick = aoSair)
        }

        if (compacta) {
            Spacer(Modifier.height(16.dp))
        } else {
            Spacer(Modifier.weight(1f))
        }

        PerfilUsuario(
            nomeUsuario = nomeUsuario,
            aoEditar = { aoSelecionarEntidade("Configuracoes do Usuario") }
        )
    }
}

@Composable
private fun ItemNav(
    icone: Painter,
    texto: String,
    ativo: Boolean = false,
    onClick: () -> Unit
) {
    val fundo = if (ativo) CorNavAtivoFundo else Color.Transparent
    val borda = if (ativo) CorNavAtivoBorda else Color.Transparent
    val cor = if (ativo) Branco else CorNavInativo

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(fundo)
            .border(1.dp, borda, RoundedCornerShape(13.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Icon(icone, contentDescription = null, tint = cor, modifier = Modifier.size(17.dp))
        Text(
            text = texto,
            color = cor,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (ativo) {
            Box(
                Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(CianoDashboard)
            )
        }
    }
}

@Composable
private fun ItemNavSubmenu(
    icone: Painter,
    texto: String,
    opcoes: List<OpcaoSubmenu>
) {
    var expandido by remember { mutableStateOf(false) }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(if (expandido) CorNavAtivoFundo else Color.Transparent)
                .clickable { expandido = !expandido }
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Icon(icone, contentDescription = null, tint = CorNavInativo, modifier = Modifier.size(17.dp))
            Text(
                text = texto,
                color = CorNavInativo,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                IcoChevronDireita,
                contentDescription = null,
                tint = CorNavInativo,
                modifier = Modifier
                    .size(14.dp)
                    .rotate(if (expandido) 90f else 0f)
            )
        }

        if (expandido) {
            Column(
                modifier = Modifier.padding(start = 30.dp, top = 4.dp, bottom = 4.dp)
            ) {
                opcoes.forEach { opcao ->
                    Text(
                        text = opcao.rotulo,
                        color = CorNavInativo,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .clickable(onClick = opcao.aoSelecionar)
                            .padding(horizontal = 11.dp, vertical = 9.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PerfilUsuario(
    nomeUsuario: String,
    aoEditar: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF16345A), RoundedCornerShape(15.dp))
            .border(1.dp, Color(0xFF134B6F), RoundedCornerShape(15.dp))
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Color(0xFF0B3C68)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = iniciais(nomeUsuario),
                color = CianoDashboard,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = nomeUsuario,
                color = Branco,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Curador Principal",
                color = Color(0xFF7BA8BC),
                fontSize = 11.sp
            )
        }

        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(CorBotaoFundo)
                .clickable(onClick = aoEditar),
            contentAlignment = Alignment.Center
        ) {
            Icon(IcoLapis, contentDescription = "Editar usuário", tint = CinzaDashboard, modifier = Modifier.size(14.dp))
        }
    }
}

private fun iniciais(nome: String): String {
    return nome.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { nome.take(2).uppercase() }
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
                aoTentarNovamente = viewModel::carregarDados
            )

            else -> {
                TopbarDashboard(viewModel = viewModel, state = state)
                SecaoEstatisticas(state = state)
                PainelGrafico(state = state, aoSelecionarEntidade = aoSelecionarEntidade)
                GradeInferior(state = state, aoSelecionarEntidade = aoSelecionarEntidade)
            }
        }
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
        CircularProgressIndicator(color = CianoDashboard)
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
            .background(PainelDashboard)
            .border(1.dp, BordaDashboard, RoundedCornerShape(19.dp))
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
            color = TextoDashboard,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(5.dp))
        Text(
            text = state.subtitulo,
            color = CinzaDashboard,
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
    val nomeSelecionado = state.aquarios.getOrNull(state.indiceSelecionado)?.nome ?: "-"

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(PainelDashboard)
            .border(1.dp, Color(0xFF3D6593), RoundedCornerShape(12.dp))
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
                color = CinzaDashboard,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.7.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = nomeSelecionado,
                color = TextoDashboard,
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
        Icon(icone, contentDescription = descricao, tint = CianoDashboard, modifier = Modifier.size(17.dp))
    }
}

@Composable
private fun BotaoNotificacao(temAlerta: Boolean) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(PainelDashboard)
            .border(1.dp, Color(0xFF3D6593), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(IcoSino, contentDescription = "Notificações", tint = TextoDashboard, modifier = Modifier.size(19.dp))
        if (temAlerta) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 8.dp)
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(RosaDashboard)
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
    val selecionado = state.aquarios.getOrNull(state.indiceSelecionado)
    val nomeComAlerta = state.aquarios.firstOrNull { it.foraDoIdeal }?.nome

    val cartoes = listOf(
        DadosEstatistica(
            rotulo = "TEMPERATURA ATUAL",
            valor = selecionado?.temperatura ?: "-",
            nota = selecionado?.observacaoTemperatura,
            corNota = if (selecionado?.foraDoIdeal == true) RosaDashboard else VerdeDashboard,
            icone = IcoTermometro,
            fundoIcone = RosaDashboard,
            corIcone = CianoDashboard
        ),
        DadosEstatistica(
            rotulo = "PH DA ÁGUA",
            valor = "Indisponível",
            nota = null,
            corNota = VerdeDashboard,
            icone = IcoPh,
            fundoIcone = Color(0xFF435B91),
            corIcone = RosaDashboard
        ),
        DadosEstatistica(
            rotulo = "AQUÁRIOS ATIVOS",
            valor = state.totalAquariosAtivos.toString(),
            nota = "Todos monitorados",
            corNota = VerdeDashboard,
            icone = IcoPeixe,
            fundoIcone = RosaDashboard,
            corIcone = CianoDashboard
        ),
        DadosEstatistica(
            rotulo = "ALERTAS PENDENTES",
            valor = state.totalAlertasAtivos.toString(),
            nota = nomeComAlerta?.let { "Verificar Aquário $it" },
            corNota = RosaDashboard,
            icone = IcoAlertaTriangulo,
            fundoIcone = Color(0xFF435B91),
            corIcone = RosaDashboard,
            bordaAlerta = true
        )
    )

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
    val borda = if (dados.bordaAlerta) Color(0xFF76517D) else BordaDashboard

    Column(
        modifier = modifier
            .heightIn(min = 135.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(PainelDashboard)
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
                color = CinzaDashboard,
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
            color = TextoDashboard,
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
                    color = CinzaDashboard,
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
    val selecionado = state.aquarios.getOrNull(state.indiceSelecionado)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 350.dp)
            .clip(RoundedCornerShape(19.dp))
            .background(PainelDashboard)
            .border(1.dp, BordaDashboard, RoundedCornerShape(19.dp))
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
                    LegendaGrafico()
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    TituloGrafico(nome = selecionado?.nome)
                    LegendaGrafico()
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        GraficoTemperatura(
            pontos = selecionado?.pontos ?: emptyList(),
            modifier = Modifier
                .fillMaxWidth()
                .height(205.dp)
        )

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
            color = TextoDashboard,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(5.dp))
        Text(
            text = "Parâmetro crítico de estabilidade biológica",
            color = CinzaDashboard,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun LegendaGrafico() {
    Row(horizontalArrangement = Arrangement.spacedBy(15.dp)) {
        ItemLegenda(cor = CianoDashboard, texto = "Temp. (°C)")
        ItemLegenda(cor = Color(0xFF168C91).copy(alpha = 0.55f), texto = "Faixa Ideal (25-27°C)")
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
        Text(text = texto, color = CinzaDashboard, fontSize = 10.sp, maxLines = 1)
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
            .border(1.dp, Color(0xFF39709C), RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 15.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = texto,
            color = CianoDashboard,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun GraficoTemperatura(
    pontos: List<Float>,
    modifier: Modifier = Modifier
) {
    val medidor = rememberTextMeasurer()
    val estiloEixo = TextStyle(color = CinzaDashboard, fontSize = 10.sp)
    val estiloGraduacao = TextStyle(color = Color(0xFF00EF9B), fontSize = 10.sp, fontWeight = FontWeight.Bold)
    val estiloReticula = TextStyle(color = Color(0xFF83A6C2), fontSize = 10.sp)

    val posicoesX = listOf(30f, 170f, 310f, 450f, 590f, 730f, 870f, 1010f, 1150f)

    Canvas(modifier = modifier) {
        val larguraSvg = 1200f
        val alturaSvg = 218f
        val escalaX = size.width / larguraSvg
        val escalaY = size.height / alturaSvg

        fun px(v: Float) = v * escalaX
        fun py(v: Float) = v * escalaY

        drawLine(
            color = Color(0xFF3B6390),
            start = Offset(px(0f), py(45f)),
            end = Offset(px(1170f), py(45f)),
            strokeWidth = 1f,
            alpha = 0.55f
        )

        drawRect(
            color = Color(0xFF087F7C),
            topLeft = Offset(px(0f), py(79f)),
            size = Size(px(1170f), py(147f) - py(79f)),
            alpha = 0.22f
        )

        val tracejado = PathEffect.dashPathEffect(floatArrayOf(4f, 5f))
        drawLine(
            color = Color(0xFF00DF9B),
            start = Offset(px(0f), py(79f)),
            end = Offset(px(1170f), py(79f)),
            strokeWidth = 1.4f,
            pathEffect = tracejado,
            alpha = 0.65f
        )
        drawLine(
            color = Color(0xFF00DF9B),
            start = Offset(px(0f), py(147f)),
            end = Offset(px(1170f), py(147f)),
            strokeWidth = 1.4f,
            pathEffect = tracejado,
            alpha = 0.65f
        )

        drawText(medidor, "28°C", topLeft = Offset(px(7f), py(24f)), style = estiloReticula)
        drawText(medidor, "27°C", topLeft = Offset(px(7f), py(74f)), style = estiloGraduacao)
        drawText(medidor, "25°C", topLeft = Offset(px(7f), py(142f)), style = estiloGraduacao)

        if (pontos.isNotEmpty()) {
            val caminho = Path()
            pontos.forEachIndexed { indice, valorY ->
                val posicao = posicoesX.getOrNull(indice) ?: return@forEachIndexed
                if (indice == 0) {
                    caminho.moveTo(px(posicao), py(valorY))
                } else {
                    caminho.lineTo(px(posicao), py(valorY))
                }
            }

            drawPath(
                path = caminho,
                color = CianoDashboard,
                style = Stroke(width = 2.7f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            pontos.forEachIndexed { indice, valorY ->
                val posicao = posicoesX.getOrNull(indice) ?: return@forEachIndexed
                val centro = Offset(px(posicao), py(valorY))
                drawCircle(color = CianoDashboard, radius = 2.7f, center = centro)
                drawCircle(color = PainelDashboard, radius = 2.7f, center = centro, style = Stroke(width = 1.5f))
            }
        }

        val rotulosX = listOf(
            0f to "08:00",
            153f to "11:00",
            302f to "14:00",
            452f to "17:00",
            597f to "20:00",
            745f to "23:00",
            895f to "02:00",
            1042f to "05:00",
            1170f to "Agora"
        )
        rotulosX.forEachIndexed { indice, (posicao, rotulo) ->
            val larguraTexto = medidor.measure(rotulo, estiloEixo).size.width.toFloat()
            val inicio = if (indice == rotulosX.lastIndex) px(posicao) - larguraTexto else px(posicao)
            drawText(medidor, rotulo, topLeft = Offset(inicio, py(196f)), style = estiloEixo)
        }
    }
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
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(19.dp))
            .background(PainelDashboard)
            .border(1.dp, BordaDashboard, RoundedCornerShape(19.dp))
            .padding(start = 22.dp, end = 22.dp, top = 23.dp, bottom = 21.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Meus Aquários",
                color = TextoDashboard,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            LinkSecao(texto = "Ver Todos (${state.aquarios.size})") {
                aoSelecionarEntidade("Aquarios")
            }
        }

        Spacer(Modifier.height(15.dp))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            state.aquarios.forEach { aquario ->
                ItemAquario(aquario = aquario)
            }
        }
    }
}

@Composable
private fun ItemAquario(aquario: AquarioDashboard) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 68.dp)
            .clip(RoundedCornerShape(13.dp))
            .border(1.dp, Color(0xFF356596), RoundedCornerShape(13.dp))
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
                painter = if (aquario.tipo.contains("Salgada")) IcoCoral else IcoPeixeDoce,
                contentDescription = null,
                tint = CianoDashboard,
                modifier = Modifier.size(19.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = aquario.nome,
                color = TextoDashboard,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = "${aquario.tipo} · ${aquario.volumeLitros} Litros",
                color = CinzaDashboard,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Text(
            text = aquario.temperatura,
            color = TextoDashboard,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )

        Box(
            Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(if (aquario.foraDoIdeal) RosaDashboard else VerdeDashboard)
        )
    }
}

@Composable
private fun CardUltimosAlertas(
    state: HomeViewModel.UiState,
    aoSelecionarEntidade: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(19.dp))
            .background(PainelDashboard)
            .border(1.dp, BordaDashboard, RoundedCornerShape(19.dp))
            .padding(start = 22.dp, end = 22.dp, top = 23.dp, bottom = 21.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Últimos Alertas",
                color = TextoDashboard,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            LinkSecao(texto = "Ver Histórico") {
                aoSelecionarEntidade("Alertas")
            }
        }

        Spacer(Modifier.height(15.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    val posicaoX = 11.5.dp.toPx()
                    drawLine(
                        color = Color(0xFF47709C),
                        start = Offset(posicaoX, 12.dp.toPx()),
                        end = Offset(posicaoX, size.height - 12.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )
                },
            verticalArrangement = Arrangement.spacedBy(27.dp)
        ) {
            state.alertas.forEach { alerta ->
                ItemAlerta(alerta = alerta)
            }
        }
    }
}

@Composable
private fun ItemAlerta(alerta: AlertaDashboard) {
    val eAlerta = alerta.tipo == TipoAlertaDashboard.ALERTA

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(23.dp)
                .clip(CircleShape)
                .background(if (eAlerta) Color(0xFF455B91) else RosaDashboard),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = if (eAlerta) IcoAlertaCirculo else IcoAlimentacao,
                contentDescription = null,
                tint = if (eAlerta) RosaDashboard else CianoDashboard,
                modifier = Modifier.size(13.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = alerta.titulo,
                color = if (eAlerta) RosaDashboard else TextoDashboard,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = alerta.detalhe,
                color = CinzaDashboard,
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
        color = CianoDashboard,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
        modifier = Modifier.clickable(onClick = onClick)
    )
}
