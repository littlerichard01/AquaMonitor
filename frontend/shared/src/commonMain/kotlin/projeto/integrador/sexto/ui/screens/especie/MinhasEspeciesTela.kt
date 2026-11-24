package projeto.integrador.sexto.ui.screens.especie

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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import projeto.integrador.sexto.data.dto.EspecieResponseDto
import projeto.integrador.sexto.ui.components.BarraLateral
import projeto.integrador.sexto.ui.components.Botao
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
fun MinhasEspeciesTela(
    nomeUsuario: String,
    aoNovaEspecie: () -> Unit,
    aoSair: () -> Unit,
    aoSelecionarEntidade: (String) -> Unit,
    aoEditarEspecie: (EspecieResponseDto) -> Unit = {}
) {
    val viewModel = remember { MinhasEspeciesViewModel() }
    val state = viewModel.uiState
    val scrollState = rememberScrollState()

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
                        itemAtivo = "Especies",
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
                        ConteudoMinhasEspecies(
                            state = state,
                            viewModel = viewModel,
                            aoNovaEspecie = aoNovaEspecie,
                            aoEditarEspecie = aoEditarEspecie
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
                        itemAtivo = "Especies",
                        modifier = Modifier.fillMaxWidth(),
                        compacta = true
                    )
                    ConteudoMinhasEspecies(
                        state = state,
                        viewModel = viewModel,
                        aoNovaEspecie = aoNovaEspecie,
                        aoEditarEspecie = aoEditarEspecie
                    )
                }
            }
        }
    }
}

@Composable
private fun ConteudoMinhasEspecies(
    state: MinhasEspeciesViewModel.UiState,
    viewModel: MinhasEspeciesViewModel,
    aoNovaEspecie: () -> Unit,
    aoEditarEspecie: (EspecieResponseDto) -> Unit,
    modifier: Modifier = Modifier
) {
    var especieParaExcluir by remember { mutableStateOf<EspecieResponseDto?>(null) }

    Column(
        modifier = modifier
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
                if (maxWidth >= 720.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CabecalhoMinhasEspecies(total = state.especies.size)

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CampoBuscaEspecies(
                                valor = state.busca,
                                aoMudarValor = viewModel::aoMudarBusca,
                                modifier = Modifier.width(260.dp)
                            )
                            Botao(
                                texto = "Nova Espécie",
                                onClick = aoNovaEspecie,
                                modifier = Modifier.width(170.dp)
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CabecalhoMinhasEspecies(total = state.especies.size)

                        CampoBuscaEspecies(
                            valor = state.busca,
                            aoMudarValor = viewModel::aoMudarBusca,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Botao(
                            texto = "Nova Espécie",
                            onClick = aoNovaEspecie,
                            modifier = Modifier.fillMaxWidth()
                        )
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
                state.carregando -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Ciano)
                    }
                }

                state.erroGeral != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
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
                            onClick = { viewModel.carregarEspecies() },
                            modifier = Modifier.widthIn(max = 220.dp)
                        )
                    }
                }

                state.especiesFiltradas.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (state.busca.isBlank()) {
                                "Nenhuma espécie cadastrada ainda."
                            } else {
                                "Nenhuma espécie encontrada para \"${state.busca}\"."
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

                        val linhas = state.especiesFiltradas.chunked(colunas)

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            linhas.forEach { grupo ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                                ) {
                                    grupo.forEach { especie ->
                                        CardEspecie(
                                            especie = especie,
                                            aoEditar = { aoEditarEspecie(especie) },
                                            aoExcluir = { especieParaExcluir = especie },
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

    especieParaExcluir?.let { especie ->
        AlertDialog(
            onDismissRequest = { especieParaExcluir = null },
            shape = RoundedCornerShape(18.dp),
            containerColor = Color(0xFF153F70),
            title = {
                Text(
                    text = "Excluir Espécie",
                    color = Branco,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Tem certeza que deseja excluir a espécie \"${especie.nomePopular}\"?",
                    color = CinzaTexto,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.apagar(especie.id)
                        especieParaExcluir = null
                    }
                ) {
                    Text(
                        text = "Excluir",
                        color = RosaErro,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { especieParaExcluir = null }) {
                    Text(
                        text = "Cancelar",
                        color = CinzaTexto
                    )
                }
            }
        )
    }
}

@Composable
private fun CabecalhoMinhasEspecies(total: Int) {
    Column {
        Text(
            text = "Minhas Espécies",
            color = Branco,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (total == 1) {
                "1 espécie cadastrada"
            } else {
                "$total espécies cadastradas"
            },
            color = CinzaTexto,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun CampoBuscaEspecies(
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
                text = "Buscar espécies...",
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
private fun CardEspecie(
    especie: EspecieResponseDto,
    aoEditar: () -> Unit,
    aoExcluir: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formato = RoundedCornerShape(16.dp)
    val corBorda = Ciano.copy(alpha = 0.45f)

    val tipoFormatado = when (especie.tipo.uppercase()) {
        "AGUA_SALGADA" -> "Água Salgada"
        "AGUA_DOCE" -> "Água Doce"
        else -> especie.tipo
    }

    val faixaTemperatura = when {
        especie.temperaturaMinima != null && especie.temperaturaMaxima != null ->
            "${especie.temperaturaMinima} °C – ${especie.temperaturaMaxima} °C"
        especie.temperaturaMinima != null ->
            "Mín. ${especie.temperaturaMinima} °C"
        especie.temperaturaMaxima != null ->
            "Máx. ${especie.temperaturaMaxima} °C"
        else -> "Faixa não informada"
    }

    Card(
        modifier = modifier.border(1.dp, corBorda, formato),
        shape = formato,
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF153F70)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = especie.nomePopular,
                    color = Branco,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    text = tipoFormatado,
                    color = Ciano,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = especie.nomeCientifico?.takeIf { it.isNotBlank() } ?: "Nome científico não informado",
                color = CinzaTexto,
                fontSize = 12.sp,
                fontStyle = FontStyle.Italic,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            especie.descricao?.takeIf { it.isNotBlank() }?.let { desc ->
                Spacer(Modifier.height(8.dp))
                Text(
                    text = desc,
                    color = CinzaTexto.copy(alpha = 0.9f),
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(16.dp))

            HorizontalDivider(
                color = Color.White.copy(alpha = 0.08f),
                thickness = 1.dp
            )

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Ciano)
                    )
                    Text(
                        text = faixaTemperatura,
                        color = CinzaTexto,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconeAcao(
                        icone = IcoLapis,
                        descricao = "Editar espécie",
                        aoClicar = aoEditar
                    )

                    IconeAcao(
                        icone = IcoLixeira,
                        descricao = "Excluir espécie",
                        cor = RosaErro,
                        aoClicar = aoExcluir
                    )
                }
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