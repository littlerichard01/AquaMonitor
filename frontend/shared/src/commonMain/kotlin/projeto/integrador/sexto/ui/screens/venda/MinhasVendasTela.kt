package projeto.integrador.sexto.ui.screens.venda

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
import kotlin.math.round
import projeto.integrador.sexto.data.dto.VendaResponseDto
import projeto.integrador.sexto.ui.components.BarraLateral
import projeto.integrador.sexto.ui.components.Botao
import projeto.integrador.sexto.ui.screens.home.IcoLapis
import projeto.integrador.sexto.ui.screens.home.IcoLixeira
import projeto.integrador.sexto.ui.theme.AzulCampo
import projeto.integrador.sexto.ui.theme.AzulEscuro
import projeto.integrador.sexto.ui.theme.AzulFundo
import projeto.integrador.sexto.ui.theme.Branco
import projeto.integrador.sexto.ui.theme.Ciano
import projeto.integrador.sexto.ui.theme.CinzaTexto
import projeto.integrador.sexto.ui.theme.RosaErro

@Composable
fun MinhasVendasTela(
    nomeUsuario: String,
    aoNovaVenda: () -> Unit,
    aoSair: () -> Unit,
    aoSelecionarEntidade: (String) -> Unit
) {
    val viewModel = remember { MinhasVendasViewModel() }
    DisposableEffect(viewModel) {
        onDispose { viewModel.onCleared() }
    }
    val state = viewModel.uiState
    val scrollState = rememberScrollState()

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
                        itemAtivo = "Vendas",
                        modifier = Modifier.width(263.dp).fillMaxHeight()
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(scrollState)
                    ) {
                        ConteudoMinhasVendas(
                            state = state,
                            viewModel = viewModel,
                            aoNovaVenda = aoNovaVenda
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
                        itemAtivo = "Vendas",
                        modifier = Modifier.fillMaxWidth(),
                        compacta = true
                    )
                    ConteudoMinhasVendas(
                        state = state,
                        viewModel = viewModel,
                        aoNovaVenda = aoNovaVenda
                    )
                }
            }
        }
    }
}

@Composable
private fun ConteudoMinhasVendas(
    state: MinhasVendasViewModel.UiState,
    viewModel: MinhasVendasViewModel,
    aoNovaVenda: () -> Unit
) {
    var vendaParaExcluir by remember { mutableStateOf<VendaResponseDto?>(null) }
    var vendaParaEditar by remember { mutableStateOf<VendaResponseDto?>(null) }
    var observacoes by remember { mutableStateOf("") }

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
                if (maxWidth >= 720.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CabecalhoMinhasVendas(total = state.vendas.size)
                        Botao(
                            texto = "Nova Venda",
                            onClick = aoNovaVenda,
                            modifier = Modifier.width(170.dp)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CabecalhoMinhasVendas(total = state.vendas.size)
                        Botao(
                            texto = "Nova Venda",
                            onClick = aoNovaVenda,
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

                state.vendas.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Nenhuma venda registrada ainda.",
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
                        val linhas = state.vendas.chunked(colunas)

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            linhas.forEach { grupo ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                                ) {
                                    grupo.forEach { venda ->
                                        CardVenda(
                                            venda = venda,
                                            aoEditar = {
                                                observacoes = venda.observacoes.orEmpty()
                                                vendaParaEditar = venda
                                            },
                                            aoExcluir = { vendaParaExcluir = venda },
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

    vendaParaExcluir?.let { venda ->
        AlertDialog(
            onDismissRequest = { vendaParaExcluir = null },
            shape = RoundedCornerShape(18.dp),
            containerColor = Color(0xFF153F70),
            title = {
                Text("Excluir venda", color = Branco, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "Tem certeza que deseja excluir a venda de ${nomeDoItem(venda)}?",
                    color = CinzaTexto,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !state.carregando,
                    onClick = {
                        viewModel.apagar(venda.id)
                        vendaParaExcluir = null
                    }
                ) {
                    Text("Excluir", color = RosaErro, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { vendaParaExcluir = null }) {
                    Text("Cancelar", color = CinzaTexto)
                }
            }
        )
    }

    vendaParaEditar?.let { venda ->
        AlertDialog(
            onDismissRequest = { vendaParaEditar = null },
            shape = RoundedCornerShape(18.dp),
            containerColor = Color(0xFF153F70),
            title = {
                Text("Editar observações", color = Branco, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Venda de ${nomeDoItem(venda)}",
                        color = CinzaTexto,
                        fontSize = 13.sp
                    )
                    TextField(
                        value = observacoes,
                        onValueChange = { observacoes = it },
                        label = { Text("Observações", color = CinzaTexto) },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(12.dp),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = AzulCampo,
                            unfocusedContainerColor = AzulCampo,
                            focusedTextColor = Branco,
                            unfocusedTextColor = Branco,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            cursorColor = Ciano
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !state.carregando,
                    onClick = {
                        viewModel.atualizarObservacoes(venda, observacoes)
                        vendaParaEditar = null
                    }
                ) {
                    Text("Salvar", color = Ciano, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !state.carregando,
                    onClick = { vendaParaEditar = null }
                ) {
                    Text("Cancelar", color = CinzaTexto)
                }
            }
        )
    }
}

@Composable
private fun CabecalhoMinhasVendas(total: Int) {
    Column {
        Text(
            text = "Minhas Vendas",
            color = Branco,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (total == 1) "$total venda registrada" else "$total vendas registradas",
            color = CinzaTexto,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun CardVenda(
    venda: VendaResponseDto,
    aoEditar: () -> Unit,
    aoExcluir: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formato = RoundedCornerShape(16.dp)

    Card(
        modifier = modifier.border(1.dp, Ciano.copy(alpha = 0.45f), formato),
        shape = formato,
        colors = CardDefaults.cardColors(containerColor = Color(0xFF153F70)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = nomeDoItem(venda),
                color = Branco,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (venda.aquario != null) "Aquário vendido" else "Espécime vendido",
                color = Ciano,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = formatarPreco(venda.valor),
                color = Branco,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Comprador: ${venda.comprador.nome}",
                color = CinzaTexto,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = venda.observacoes
                    ?.takeIf { it.isNotBlank() }
                    ?.let { "Observações: $it" }
                    .orEmpty(),
                color = CinzaTexto,
                fontSize = 12.sp,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(4.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f), thickness = 1.dp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconeAcaoVenda(
                    icone = IcoLapis,
                    descricao = "Editar observações",
                    aoClicar = aoEditar
                )
                Spacer(Modifier.width(10.dp))
                IconeAcaoVenda(
                    icone = IcoLixeira,
                    descricao = "Excluir venda",
                    cor = RosaErro,
                    aoClicar = aoExcluir
                )
            }
        }
    }
}

@Composable
private fun IconeAcaoVenda(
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

private fun nomeDoItem(venda: VendaResponseDto): String {
    return venda.aquario?.nome
        ?: venda.especime?.identificacao
        ?: "Item não identificado"
}

private fun formatarPreco(valor: Double): String {
    val centavos = round(valor * 100).toLong()
    val inteiro = centavos / 100
    val resto = centavos % 100
    return "R$ $inteiro,${resto.toString().padStart(2, '0')}"
}
