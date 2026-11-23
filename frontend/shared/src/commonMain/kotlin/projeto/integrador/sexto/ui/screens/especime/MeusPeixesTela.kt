package projeto.integrador.sexto.ui.screens.especime

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import org.jetbrains.compose.resources.painterResource
import projeto.integrador.sexto.data.dto.EspecimeResponseDto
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
fun MeusPeixesTela(
    aoVoltar: () -> Unit,
    aoNovoPeixe: () -> Unit,
    aoEditarPeixe: (Long) -> Unit
) {
    val viewModel = remember { MeusPeixesViewModel() }
    val state = viewModel.uiState

    DisposableEffect(viewModel) {
        onDispose { viewModel.onCleared() }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.carregarEspecimes()
    }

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
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        listOf(AzulEscuro, Color(0xFF0A345B), AzulFundo)
                    )
                )
                .padding(paddingInterno)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 1040.dp)
                    .fillMaxWidth()
            ) {
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    if (maxWidth >= 720.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CabecalhoPeixes(total = state.especimes.size)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CampoBuscaPeixes(
                                    valor = state.busca,
                                    aoMudarValor = viewModel::aoMudarBusca,
                                    modifier = Modifier.width(260.dp)
                                )
                                Botao(
                                    texto = "Novo Peixe",
                                    onClick = aoNovoPeixe,
                                    modifier = Modifier.width(170.dp)
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CabecalhoPeixes(total = state.especimes.size)
                            CampoBuscaPeixes(
                                valor = state.busca,
                                aoMudarValor = viewModel::aoMudarBusca,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Botao(
                                texto = "Novo Peixe",
                                onClick = aoNovoPeixe
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
                androidx.compose.material3.HorizontalDivider(
                    color = Color.White.copy(alpha = 0.08f)
                )
                Spacer(Modifier.height(24.dp))

                when {
                    state.carregando && state.especimes.isEmpty() -> {
                        Box(
                            Modifier.fillMaxWidth().padding(vertical = 48.dp),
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
                            Text(state.erroGeral, color = RosaErro)
                            Botao(
                                texto = "Tentar novamente",
                                onClick = viewModel::carregarEspecimes,
                                modifier = Modifier.widthIn(max = 220.dp)
                            )
                        }
                    }

                    state.especimesFiltrados.isEmpty() -> {
                        Box(
                            Modifier.fillMaxWidth().padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (state.busca.isBlank()) {
                                    "Nenhum peixe cadastrado ainda."
                                } else {
                                    "Nenhum peixe encontrado para \"${state.busca}\"."
                                },
                                color = CinzaTexto,
                                fontSize = 16.sp
                            )
                        }
                    }

                    else -> {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = AzulCampo)
                        ) {
                            Column(Modifier.fillMaxWidth().padding(20.dp)) {
                                Text(
                                    text = "Espécimes Cadastrados",
                                    color = Branco,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(12.dp))

                                BoxWithConstraints(Modifier.fillMaxWidth()) {
                                    val larguraTabela = maxOf(maxWidth, 620.dp)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState())
                                    ) {
                                        Column(Modifier.width(larguraTabela)) {
                                            CabecalhoTabelaPeixes()
                                            androidx.compose.material3.HorizontalDivider(
                                                color = Ciano.copy(alpha = 0.2f)
                                            )
                                            state.especimesFiltrados.forEach { especime ->
                                                LinhaTabelaPeixe(
                                                    especime = especime,
                                                    nomeEspecie = viewModel.nomeEspecie(especime),
                                                    nomeAquario = viewModel.nomeAquario(especime),
                                                    aoEditar = { aoEditarPeixe(especime.id) }
                                                )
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
}

@Composable
private fun CabecalhoPeixes(total: Int) {
    Column {
        Text(
            text = "Meus Peixes",
            color = Branco,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (total == 1) "1 espécime cadastrado"
            else "$total espécimes cadastrados",
            color = CinzaTexto,
            fontSize = 15.sp
        )
    }
}

@Composable
private fun CampoBuscaPeixes(
    valor: String,
    aoMudarValor: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val formato = RoundedCornerShape(12.dp)
    TextField(
        value = valor,
        onValueChange = aoMudarValor,
        placeholder = {
            Text("Buscar peixes...", color = CinzaTexto, fontSize = 13.sp)
        },
        leadingIcon = {
            Box(
                Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(CinzaTexto)
            )
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions.Default,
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
private fun CabecalhoTabelaPeixes() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 38.dp)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "NOME & ESPÉCIE",
            color = CinzaTexto,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.weight(1.3f)
        )
        Text(
            text = "AQUÁRIO VINCULADO",
            color = CinzaTexto,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "STATUS",
            color = CinzaTexto,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.weight(0.8f)
        )
        Spacer(Modifier.width(48.dp))
    }
}

@Composable
private fun LinhaTabelaPeixe(
    especime: EspecimeResponseDto,
    nomeEspecie: String,
    nomeAquario: String,
    aoEditar: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IdentificacaoPeixe(
            especime = especime,
            nomeEspecie = nomeEspecie,
            modifier = Modifier.weight(1.3f)
        )
        Text(
            text = nomeAquario,
            color = Ciano,
            fontSize = 15.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(end = 8.dp)
        )
        StatusPeixe(
            status = especime.status,
            modifier = Modifier.weight(0.8f)
        )
        AcoesPeixe(especime, aoEditar)
    }
}

@Composable
private fun IdentificacaoPeixe(
    especime: EspecimeResponseDto,
    nomeEspecie: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = especime.identificacao.take(2).uppercase(),
            color = Ciano,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = nomeEspecie,
                color = Branco,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = especime.identificacao,
                color = CinzaTexto,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StatusPeixe(
    status: String,
    modifier: Modifier = Modifier
) {
    val disponivel = status.equals("DISPONIVEL", ignoreCase = true)
    val cor = if (disponivel) Color(0xFF1CE882) else RosaErro
    val texto = when (status.uppercase()) {
        "DISPONIVEL" -> "Disponível"
        "VENDIDO" -> "Vendido"
        "INDISPONIVEL" -> "Indisponível"
        else -> status
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(cor))
        Spacer(Modifier.width(6.dp))
        Text(
            text = texto,
            color = cor,
            fontSize = 15.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun AcoesPeixe(
    especime: EspecimeResponseDto,
    aoEditar: () -> Unit
) {
    IconButton(
        onClick = aoEditar,
        modifier = Modifier.semantics {
            contentDescription = "Editar espécime ${especime.identificacao}"
        }
    ) {
        Text(
            text = "✎",
            color = Ciano,
            fontSize = 20.sp,
            modifier = Modifier.graphicsLayer { scaleX = -1f }
        )
    }
}
