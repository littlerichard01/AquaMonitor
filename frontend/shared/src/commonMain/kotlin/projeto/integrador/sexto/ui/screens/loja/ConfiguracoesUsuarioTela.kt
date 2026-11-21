package projeto.integrador.sexto.ui.screens.loja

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import projeto.integrador.sexto.generated.resources.Res
import projeto.integrador.sexto.generated.resources.email
import projeto.integrador.sexto.generated.resources.lock
import projeto.integrador.sexto.generated.resources.usuario
import projeto.integrador.sexto.generated.resources.voltar
import projeto.integrador.sexto.ui.components.Botao
import projeto.integrador.sexto.ui.components.CampoTexto
import projeto.integrador.sexto.ui.theme.AzulCampo
import projeto.integrador.sexto.ui.theme.AzulEscuro
import projeto.integrador.sexto.ui.theme.AzulFundo
import projeto.integrador.sexto.ui.theme.Branco
import projeto.integrador.sexto.ui.theme.Ciano
import projeto.integrador.sexto.ui.theme.CinzaTexto
import projeto.integrador.sexto.ui.theme.RosaErro

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfiguracoesUsuarioTela(
    aoVoltar: () -> Unit,
    aoSair: () -> Unit
) {
    val viewModel = remember { ConfiguracoesUsuarioViewModel() }
    val state = viewModel.uiState
    val scrollState = rememberScrollState()

    val fundoDegrade = Brush.verticalGradient(
        colors = listOf(
            AzulEscuro,
            Color(0xFF0A345B),
            AzulFundo
        )
    )

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Configurações do Usuário",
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
                .background(fundoDegrade)
                .padding(paddingInterno)
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp, vertical = 28.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 1040.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                if (state.carregandoPerfil) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Ciano)
                    }
                } else {
                    CardCabecalhoPerfil(
                        iniciais = state.iniciais,
                        nome = state.nome.ifBlank { "Usuário" },
                        email = state.email,
                        onSair = {
                            viewModel.sairDaConta()
                            aoSair()
                        }
                    )

                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        if (maxWidth >= 760.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(20.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(20.dp)
                                ) {
                                    CardDadosPessoais(state = state, viewModel = viewModel)
                                    CardSobreAquaMonitor()
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(20.dp)
                                ) {
                                    CardConfiguracoesAlerta(state = state, viewModel = viewModel)
                                    CardPreferenciasSistema()
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(20.dp)
                            ) {
                                CardDadosPessoais(state = state, viewModel = viewModel)
                                CardConfiguracoesAlerta(state = state, viewModel = viewModel)
                                CardPreferenciasSistema()
                                CardSobreAquaMonitor()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CardCabecalhoPerfil(
    iniciais: String,
    nome: String,
    email: String,
    onSair: () -> Unit
) {
    val formatoCard = RoundedCornerShape(18.dp)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(alpha = 0.08f), formatoCard),
        shape = formatoCard,
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF153F70)
        )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp)
        ) {
            if (maxWidth >= 520.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    InfoAvatarPerfil(
                        iniciais = iniciais,
                        nome = nome,
                        email = email,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(Modifier.width(16.dp))

                    BotaoSairConta(onClick = onSair)
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    InfoAvatarPerfil(
                        iniciais = iniciais,
                        nome = nome,
                        email = email
                    )

                    BotaoSairConta(
                        onClick = onSair,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun InfoAvatarPerfil(
    iniciais: String,
    nome: String,
    email: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(AzulCampo)
                .border(1.dp, Ciano.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = iniciais,
                color = Ciano,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Column {
            Text(
                text = nome,
                color = Branco,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (email.isNotBlank()) {
                    "$email • Curador do Ecossistema Principal"
                } else {
                    "Curador do Ecossistema Principal"
                },
                color = CinzaTexto,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun BotaoSairConta(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = RosaErro,
            contentColor = Branco
        ),
        modifier = modifier
    ) {
        Text(
            text = "Sair da Conta",
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun CardDadosPessoais(
    state: ConfiguracoesUsuarioViewModel.UiState,
    viewModel: ConfiguracoesUsuarioViewModel
) {
    val formatoCard = RoundedCornerShape(18.dp)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(alpha = 0.08f), formatoCard),
        shape = formatoCard,
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF153F70)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Dados Pessoais",
                color = Branco,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            CampoTexto(
                valor = state.nome,
                aoMudarValor = viewModel::aoMudarNome,
                rotulo = "NOME",
                placeholder = "Nemo Peixoto",
                iconeEsquerda = Res.drawable.usuario,
                mensagemErro = state.erroNome,
                tecladoOpcoes = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                )
            )

            CampoTexto(
                valor = state.email,
                aoMudarValor = viewModel::aoMudarEmail,
                rotulo = "E-MAIL",
                placeholder = "nemo@biolume.tech",
                iconeEsquerda = Res.drawable.email,
                mensagemErro = state.erroEmail,
                tecladoOpcoes = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                )
            )

            CampoTexto(
                valor = state.novaSenha,
                aoMudarValor = viewModel::aoMudarNovaSenha,
                rotulo = "NOVA SENHA (OPCIONAL)",
                placeholder = "••••••••",
                iconeEsquerda = Res.drawable.lock,
                eSenha = true,
                mensagemErro = state.erroSenha,
                tecladoOpcoes = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                )
            )

            state.erroGeral?.let { msg ->
                Text(
                    text = msg,
                    color = RosaErro,
                    fontSize = 12.sp
                )
            }

            state.mensagemSucesso?.let { msg ->
                Text(
                    text = msg,
                    color = Ciano,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.height(4.dp))

            Botao(
                texto = if (state.salvando) "Salvando..." else "Salvar Alterações",
                onClick = { viewModel.salvarAlteracoes() },
                habilitado = !state.salvando
            )
        }
    }
}

@Composable
private fun CardSobreAquaMonitor() {
    val formatoCard = RoundedCornerShape(18.dp)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(alpha = 0.08f), formatoCard),
        shape = formatoCard,
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF153F70)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Sobre o AquaMonitor",
                color = Branco,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Versão do Software",
                    color = CinzaTexto,
                    fontSize = 13.sp
                )
                Text(
                    text = "v2.4.0",
                    color = Branco,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Status do Hardware Biolume",
                    color = CinzaTexto,
                    fontSize = 13.sp
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF1CE882))
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Online",
                        color = Color(0xFF1CE882),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun CardConfiguracoesAlerta(
    state: ConfiguracoesUsuarioViewModel.UiState,
    viewModel: ConfiguracoesUsuarioViewModel
) {
    val formatoCard = RoundedCornerShape(18.dp)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(alpha = 0.08f), formatoCard),
        shape = formatoCard,
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF153F70)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Configurações de Alerta",
                color = Branco,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            ItemSwitchAlerta(
                titulo = "Alertas Críticos de pH",
                subtitulo = "Notificar instantaneamente em variações",
                marcado = state.alertaPhCritico,
                aoMudar = viewModel::aoMudarAlertaPhCritico
            )

            ItemSwitchAlerta(
                titulo = "Flutuação de Temperatura",
                subtitulo = "Alertar acima de 1.5°C de diferença",
                marcado = state.alertaFlutuacaoTemp,
                aoMudar = viewModel::aoMudarAlertaFlutuacaoTemp
            )

            ItemSwitchAlerta(
                titulo = "Relatórios Semanais por E-mail",
                subtitulo = "Compilado geral de estabilidade",
                marcado = state.relatorioSemanalEmail,
                aoMudar = viewModel::aoMudarRelatorioSemanalEmail
            )
        }
    }
}

@Composable
private fun ItemSwitchAlerta(
    titulo: String,
    subtitulo: String,
    marcado: Boolean,
    aoMudar: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = titulo,
                color = Branco,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitulo,
                color = CinzaTexto,
                fontSize = 12.sp
            )
        }

        Spacer(Modifier.width(12.dp))

        Switch(
            checked = marcado,
            onCheckedChange = aoMudar,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Branco,
                checkedTrackColor = Ciano,
                uncheckedThumbColor = CinzaTexto,
                uncheckedTrackColor = AzulCampo
            )
        )
    }
}

@Composable
private fun CardPreferenciasSistema() {
    val formatoCard = RoundedCornerShape(18.dp)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(alpha = 0.08f), formatoCard),
        shape = formatoCard,
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF153F70)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Preferências do Sistema",
                color = Branco,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Unidade de Temperatura",
                    color = CinzaTexto,
                    fontSize = 13.sp
                )
                Text(
                    text = "Celsius (°C)",
                    color = Branco,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Estilo Visual",
                    color = CinzaTexto,
                    fontSize = 13.sp
                )
                Text(
                    text = "Neon Biolume",
                    color = Ciano,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}