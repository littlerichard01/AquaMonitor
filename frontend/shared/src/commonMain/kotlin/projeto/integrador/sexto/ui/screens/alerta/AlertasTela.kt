package projeto.integrador.sexto.ui.screens.alerta

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import projeto.integrador.sexto.data.dto.AlertaResponseDto
import projeto.integrador.sexto.ui.components.BarraLateral
import projeto.integrador.sexto.ui.components.Botao
import projeto.integrador.sexto.ui.components.CampoSelect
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
fun AlertasTela(
    nomeUsuario: String,
    aoNovoAlerta: () -> Unit,
    aoEditarAlerta: (Long) -> Unit,
    aoSair: () -> Unit,
    aoSelecionarEntidade: (String) -> Unit
) {
    val viewModel = remember { AlertaFormularioViewModel() }
    val state = viewModel.uiState
    val scrollState = rememberScrollState()

    LaunchedEffect(Unit) { viewModel.carregar() }
    DisposableEffect(viewModel) {
        onDispose { viewModel.onCleared() }
    }

    Scaffold(containerColor = AzulFundo) { paddingInterno ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(AzulEscuro, Color(0xFF0A345B), AzulFundo)
                    )
                )
                .padding(paddingInterno)
        ) {
            if (maxWidth >= 1000.dp) {
                Row(Modifier.fillMaxSize()) {
                    BarraLateral(
                        nomeUsuario = nomeUsuario,
                        aoSair = aoSair,
                        aoSelecionarEntidade = aoSelecionarEntidade,
                        itemAtivo = EntidadeNav.ALERTAS,
                        modifier = Modifier.width(263.dp).fillMaxHeight()
                    )
                    Column(
                        Modifier.weight(1f).fillMaxHeight().verticalScroll(scrollState)
                    ) {
                        ConteudoAlertas(state, viewModel, aoNovoAlerta, aoEditarAlerta)
                    }
                }
            } else {
                Column(Modifier.fillMaxSize().verticalScroll(scrollState)) {
                    BarraLateral(
                        nomeUsuario = nomeUsuario,
                        aoSair = aoSair,
                        aoSelecionarEntidade = aoSelecionarEntidade,
                        itemAtivo = EntidadeNav.ALERTAS,
                        modifier = Modifier.fillMaxWidth(),
                        compacta = true
                    )
                    ConteudoAlertas(state, viewModel, aoNovoAlerta, aoEditarAlerta)
                }
            }
        }
    }
}

@Composable
private fun ConteudoAlertas(
    state: AlertaFormularioViewModel.UiState,
    viewModel: AlertaFormularioViewModel,
    aoNovoAlerta: () -> Unit,
    aoEditarAlerta: (Long) -> Unit
) {
    var alertaParaExcluir by remember { mutableStateOf<AlertaResponseDto?>(null) }

    Column(
        Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(Modifier.widthIn(max = 1040.dp).fillMaxWidth()) {
            Text("Alertas", color = Branco, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(
                "${state.lista.size} alerta(s) cadastrado(s)",
                color = CinzaTexto,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
            )
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                if (maxWidth >= 560.dp) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BuscaAlertas(
                            state.busca,
                            viewModel::aoMudarBusca,
                            Modifier.weight(1f)
                        )
                        FiltroStatusAlerta(
                            filtro = state.filtro,
                            aoMudarFiltro = viewModel::aoMudarFiltro,
                            modifier = Modifier.width(150.dp)
                        )
                        Botao(
                            "Simular Alerta",
                            onClick = aoNovoAlerta,
                            modifier = Modifier.width(160.dp)
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        BuscaAlertas(
                            state.busca,
                            viewModel::aoMudarBusca,
                            Modifier.fillMaxWidth()
                        )
                        FiltroStatusAlerta(
                            filtro = state.filtro,
                            aoMudarFiltro = viewModel::aoMudarFiltro,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Botao("Simular Alerta", onClick = aoNovoAlerta)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            HorizontalDivider(
                color = Color.White.copy(alpha = 0.08f),
                thickness = 1.dp
            )
            Spacer(Modifier.height(24.dp))

            when {
                state.carregando -> Box(
                    Modifier.fillMaxWidth().padding(48.dp),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator(color = Ciano) }

                state.erroGeral != null -> Column(
                    Modifier.fillMaxWidth().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(state.erroGeral, color = RosaErro)
                    Botao("Tentar novamente", onClick = viewModel::carregar)
                }

                state.listaFiltrada.isEmpty() -> Text(
                    when {
                        state.busca.isNotBlank() ->
                            "Nenhum alerta encontrado para \"${state.busca}\"."
                        state.filtro != FiltroAlerta.TODOS ->
                            "Nenhum alerta encontrado para o filtro selecionado."
                        else -> "Nenhum alerta cadastrado."
                    },
                    color = CinzaTexto,
                    modifier = Modifier.align(Alignment.CenterHorizontally).padding(48.dp)
                )

                else -> Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    state.listaFiltrada.forEach { alerta ->
                        CardAlerta(
                            alerta = alerta,
                            aoEditar = { aoEditarAlerta(alerta.id) },
                            aoExcluir = { alertaParaExcluir = alerta }
                        )
                    }
                }
            }
        }
    }

    alertaParaExcluir?.let { alerta ->
        AlertDialog(
            onDismissRequest = { alertaParaExcluir = null },
            containerColor = Color(0xFF153F70),
            title = { Text("Excluir alerta", color = Branco, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Deseja excluir o alerta de ${alerta.tipo.lowercase()} do aquário \"${alerta.aquario.nome}\"?",
                    color = CinzaTexto
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.apagar(alerta.id)
                    alertaParaExcluir = null
                }) { Text("Excluir", color = RosaErro, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { alertaParaExcluir = null }) {
                    Text("Cancelar", color = CinzaTexto)
                }
            }
        )
    }
}

@Composable
private fun FiltroStatusAlerta(
    filtro: FiltroAlerta,
    aoMudarFiltro: (FiltroAlerta) -> Unit,
    modifier: Modifier = Modifier
) {
    CampoSelect(
        valor = filtro.rotulo,
        opcoes = FiltroAlerta.entries.map { it.rotulo },
        aoSelecionar = { rotulo ->
            FiltroAlerta.entries.firstOrNull { it.rotulo == rotulo }?.let(aoMudarFiltro)
        },
        rotulo = "",
        placeholder = "Status",
        modifier = modifier
    )
}

@Composable
private fun BuscaAlertas(
    valor: String,
    aoMudarValor: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val formato = RoundedCornerShape(12.dp)
    TextField(
        value = valor,
        onValueChange = aoMudarValor,
        placeholder = { Text("Buscar alertas...", color = CinzaTexto, fontSize = 13.sp) },
        leadingIcon = { Icon(IcoLupa, contentDescription = "Buscar", tint = CinzaTexto) },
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
        modifier = modifier.height(56.dp).border(1.dp, Color.White.copy(alpha = 0.08f), formato)
    )
}

@Composable
private fun CardAlerta(
    alerta: AlertaResponseDto,
    aoEditar: () -> Unit,
    aoExcluir: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().border(
            1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp)
        ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF153F70))
    ) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    alerta.tipo.replace('_', ' '),
                    color = Branco,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    if (alerta.ativo) "ATIVO" else "INATIVO",
                    color = if (alerta.ativo) Ciano else CinzaTexto,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                IconButton(onClick = aoEditar) {
                    Icon(IcoLapis, contentDescription = "Editar alerta", tint = Ciano)
                }
                IconButton(onClick = aoExcluir) {
                    Icon(IcoLixeira, contentDescription = "Excluir alerta", tint = RosaErro)
                }
            }
            Text("Aquário: ${alerta.aquario.nome}", color = CinzaTexto, fontSize = 13.sp)
            Text("Severidade: ${alerta.severidade}", color = CinzaTexto, fontSize = 13.sp)
        }
    }
}
