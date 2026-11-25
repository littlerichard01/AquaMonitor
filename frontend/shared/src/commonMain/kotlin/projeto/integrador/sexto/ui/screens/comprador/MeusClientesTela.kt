package projeto.integrador.sexto.ui.screens.comprador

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import projeto.integrador.sexto.data.dto.CompradorResponseDto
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
fun MeusClientesTela(
    nomeUsuario: String,
    aoNovoCliente: () -> Unit,
    aoEditarCliente: (Long) -> Unit,
    aoSair: () -> Unit,
    aoSelecionarEntidade: (String) -> Unit
) {
    val viewModel = remember { MeusClientesViewModel() }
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
                        itemAtivo = EntidadeNav.CLIENTES,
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
                        ConteudoMeusClientes(
                            state = state,
                            viewModel = viewModel,
                            aoNovoCliente = aoNovoCliente,
                            aoEditarCliente = aoEditarCliente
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
                        itemAtivo = EntidadeNav.CLIENTES,
                        modifier = Modifier.fillMaxWidth(),
                        compacta = true
                    )
                    ConteudoMeusClientes(
                        state = state,
                        viewModel = viewModel,
                        aoNovoCliente = aoNovoCliente,
                        aoEditarCliente = aoEditarCliente
                    )
                }
            }
        }
    }
}

@Composable
private fun ConteudoMeusClientes(
    state: MeusClientesViewModel.UiState,
    viewModel: MeusClientesViewModel,
    aoNovoCliente: () -> Unit,
    aoEditarCliente: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var clienteParaExcluir by remember { mutableStateOf<CompradorResponseDto?>(null) }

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
                        CabecalhoMeusClientes(total = state.clientes.size)

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CampoBuscaClientes(
                                valor = state.busca,
                                aoMudarValor = viewModel::aoMudarBusca,
                                modifier = Modifier.width(260.dp)
                            )
                            Botao(
                                texto = "Novo Cliente",
                                onClick = aoNovoCliente,
                                modifier = Modifier.width(170.dp)
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CabecalhoMeusClientes(total = state.clientes.size)

                        CampoBuscaClientes(
                            valor = state.busca,
                            aoMudarValor = viewModel::aoMudarBusca,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Botao(
                            texto = "Novo Cliente",
                            onClick = aoNovoCliente,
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
                            onClick = { viewModel.carregarClientes() },
                            modifier = Modifier.widthIn(max = 220.dp)
                        )
                    }
                }

                state.clientesFiltrados.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (state.busca.isBlank()) {
                                "Nenhum cliente cadastrado ainda."
                            } else {
                                "Nenhum cliente encontrado para \"${state.busca}\"."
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

                        val linhas = state.clientesFiltrados.chunked(colunas)

                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            linhas.forEach { grupo ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                                ) {
                                    grupo.forEach { cliente ->
                                        CardCliente(
                                            cliente = cliente,
                                            aoEditar = { aoEditarCliente(cliente.id) },
                                            aoExcluir = { clienteParaExcluir = cliente },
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

    clienteParaExcluir?.let { cliente ->
        AlertDialog(
            onDismissRequest = { clienteParaExcluir = null },
            shape = RoundedCornerShape(18.dp),
            containerColor = Color(0xFF153F70),
            title = {
                Text(
                    text = "Excluir Cliente",
                    color = Branco,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Tem certeza que deseja excluir o cliente \"${cliente.nome}\"?",
                    color = CinzaTexto,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.apagar(cliente.id)
                        clienteParaExcluir = null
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
                TextButton(onClick = { clienteParaExcluir = null }) {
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
private fun CabecalhoMeusClientes(total: Int) {
    Column {
        Text(
            text = "Meus Clientes",
            color = Branco,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = if (total == 1) {
                "1 cliente cadastrado"
            } else {
                "$total clientes cadastrados"
            },
            color = CinzaTexto,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun CampoBuscaClientes(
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
                text = "Buscar clientes...",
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
private fun CardCliente(
    cliente: CompradorResponseDto,
    aoEditar: () -> Unit,
    aoExcluir: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formato = RoundedCornerShape(16.dp)

    Card(
        modifier = modifier.border(1.dp, Color.White.copy(alpha = 0.08f), formato),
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
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(AzulCampo)
                        .border(1.dp, Ciano.copy(alpha = 0.35f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = cliente.nome.trim().firstOrNull()?.uppercase() ?: "?",
                        color = Ciano,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.width(12.dp))

                Text(
                    text = cliente.nome,
                    color = Branco,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = cliente.cpf?.takeIf { it.isNotBlank() } ?: "CPF não informado",
                    color = Ciano,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = cliente.email?.takeIf { it.isNotBlank() } ?: "Email não informado",
                color = CinzaTexto,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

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
                        text = cliente.telefone?.takeIf { it.isNotBlank() } ?: "Sem telefone",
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
                        descricao = "Editar cliente",
                        aoClicar = aoEditar
                    )

                    IconeAcao(
                        icone = IcoLixeira,
                        descricao = "Excluir cliente",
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
