package projeto.integrador.sexto.ui.screens.aquario

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.round
import org.jetbrains.compose.resources.painterResource
import projeto.integrador.sexto.data.dto.AquarioResponseDto
import projeto.integrador.sexto.generated.resources.Res
import projeto.integrador.sexto.generated.resources.voltar
import projeto.integrador.sexto.ui.components.Botao
import projeto.integrador.sexto.ui.theme.AzulCampo
import projeto.integrador.sexto.ui.theme.AzulEscuro
import projeto.integrador.sexto.ui.theme.AzulFundo
import projeto.integrador.sexto.ui.theme.Branco
import projeto.integrador.sexto.ui.theme.Ciano
import projeto.integrador.sexto.ui.theme.CinzaTexto
import projeto.integrador.sexto.ui.theme.RosaErro

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeusAquariosTela(
    aoVoltar: () -> Unit,
    aoNovoAquario: () -> Unit
) {
    val viewModel = remember { MeusAquariosViewModel() }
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

        Box(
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
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp, vertical = 28.dp),
            contentAlignment = Alignment.TopCenter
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
                            CabecalhoMeusAquarios(total = state.aquarios.size)

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CampoBuscaAquarios(
                                    valor = state.busca,
                                    aoMudarValor = viewModel::aoMudarBusca,
                                    modifier = Modifier.width(260.dp)
                                )
                                Botao(
                                    texto = "Novo Aquário",
                                    onClick = aoNovoAquario,
                                    modifier = Modifier.width(170.dp)
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CabecalhoMeusAquarios(total = state.aquarios.size)

                            CampoBuscaAquarios(
                                valor = state.busca,
                                aoMudarValor = viewModel::aoMudarBusca,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Botao(
                                texto = "Novo Aquário",
                                onClick = aoNovoAquario,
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
                                onClick = { viewModel.carregarAquarios() },
                                modifier = Modifier.widthIn(max = 220.dp)
                            )
                        }
                    }

                    state.aquariosFiltrados.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (state.busca.isBlank()) {
                                    "Nenhum aquário cadastrado ainda."
                                } else {
                                    "Nenhum aquário encontrado para \"${state.busca}\"."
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

                            val linhas = state.aquariosFiltrados.chunked(colunas)

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(18.dp)
                            ) {
                                linhas.forEach { grupo ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                                    ) {
                                        grupo.forEach { aquario ->
                                            CardAquario(
                                                aquario = aquario,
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
    }
}

@Composable
private fun CabecalhoMeusAquarios(total: Int) {
    Column {
        Text(
            text = "Meus Aquários",
            color = Branco,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (total == 1) {
                "1 aquário cadastrado • Sistema Estável"
            } else {
                "$total aquários cadastrados • Sistema Estável"
            },
            color = CinzaTexto,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun CampoBuscaAquarios(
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
                text = "Buscar aquários...",
                color = CinzaTexto.copy(alpha = 0.85f),
                fontSize = 13.sp
            )
        },
        leadingIcon = {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(CinzaTexto)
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
private fun CardAquario(
    aquario: AquarioResponseDto,
    modifier: Modifier = Modifier
) {
    val formato = RoundedCornerShape(16.dp)
    val estaAtivo = aquario.status.equals("ATIVO", ignoreCase = true)
    val corStatus = if (estaAtivo) Color(0xFF1CE882) else RosaErro
    val corBorda = if (estaAtivo) Ciano.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.08f)

    val tipoFormatado = when (aquario.tipo.uppercase()) {
        "AGUA_SALGADA" -> "Água Salgada"
        "AGUA_DOCE" -> "Água Doce"
        else -> aquario.tipo
    }

    val volumeTexto = aquario.volumeLitros?.let { "${it.toInt()} Litros" } ?: "Volume não informado"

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
                    text = aquario.nome,
                    color = Branco,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Spacer(Modifier.width(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = aquario.status.uppercase(),
                        color = if (estaAtivo) Branco else RosaErro,
                        fontSize = 13.sp,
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

            Spacer(Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = tipoFormatado,
                    color = Ciano,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = volumeTexto,
                    color = CinzaTexto,
                    fontSize = 12.sp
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
                            .background(CinzaTexto)
                    )
                    Text(
                        text = aquario.localizacao?.takeIf { it.isNotBlank() } ?: "Sem localização",
                        color = CinzaTexto,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                aquario.preco?.let { preco ->
                    Text(
                        text = formatarPreco(preco),
                        color = Ciano,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

private fun formatarPreco(valor: Double): String {
    val centavos = round(valor * 100).toLong()
    val inteiro = centavos / 100
    val resto = centavos % 100
    return "R$ $inteiro,${resto.toString().padStart(2, '0')}"
}