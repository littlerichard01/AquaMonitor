package projeto.integrador.sexto.ui.screens.loja

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import projeto.integrador.sexto.generated.resources.Res
import projeto.integrador.sexto.generated.resources.email
import projeto.integrador.sexto.generated.resources.lock
import projeto.integrador.sexto.generated.resources.usuario
import projeto.integrador.sexto.ui.components.BarraLateral
import projeto.integrador.sexto.ui.components.Botao
import projeto.integrador.sexto.ui.components.CampoSelect
import projeto.integrador.sexto.ui.components.CampoTexto
import projeto.integrador.sexto.ui.components.EntidadeNav
import projeto.integrador.sexto.ui.theme.AzulCampo
import projeto.integrador.sexto.ui.theme.AzulEscuro
import projeto.integrador.sexto.ui.theme.AzulFundo
import projeto.integrador.sexto.ui.theme.Branco
import projeto.integrador.sexto.ui.theme.Ciano
import projeto.integrador.sexto.ui.theme.CinzaTexto
import projeto.integrador.sexto.ui.theme.RosaErro

@Composable
fun ConfiguracoesUsuarioTela(
    nomeUsuario: String,
    aoSair: () -> Unit,
    aoSelecionarEntidade: (String) -> Unit
) {
    val viewModel = remember { ConfiguracoesUsuarioViewModel() }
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
                        itemAtivo = EntidadeNav.CONFIGURACOES_USUARIO,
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
                        ConteudoConfiguracoesUsuario(
                            state = state,
                            viewModel = viewModel,
                            aoSair = aoSair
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
                        itemAtivo = EntidadeNav.CONFIGURACOES_USUARIO,
                        modifier = Modifier.fillMaxWidth(),
                        compacta = true
                    )
                    ConteudoConfiguracoesUsuario(
                        state = state,
                        viewModel = viewModel,
                        aoSair = aoSair
                    )
                }
            }
        }
    }
}

@Composable
private fun ConteudoConfiguracoesUsuario(
    state: ConfiguracoesUsuarioViewModel.UiState,
    viewModel: ConfiguracoesUsuarioViewModel,
    aoSair: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                    val larguraDisponivel = maxWidth
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        if (larguraDisponivel >= 760.dp) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                                horizontalArrangement = Arrangement.spacedBy(20.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                CardDadosPessoais(
                                    state = state,
                                    viewModel = viewModel,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )

                                CardPreferenciasSistema(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                        } else {
                            CardDadosPessoais(state = state, viewModel = viewModel)
                            CardPreferenciasSistema()
                        }

                        CardSobreAquaMonitor()
                    }
                }

                if (state.dialogoExclusao) {
                    DialogoExclusaoConta(
                        senha = state.senhaConfirmacao,
                        erro = state.erroSenhaConfirmacao,
                        excluindo = state.excluindo,
                        aoMudarSenha = viewModel::aoMudarSenhaConfirmacao,
                        aoConfirmar = { viewModel.confirmarExclusao(aoSucesso = aoSair) },
                        aoCancelar = viewModel::fecharDialogoExclusao
                    )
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
            if (email.isNotBlank()) {
                Text(
                    text = email,
                    color = CinzaTexto,
                    fontSize = 12.sp
                )
            }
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
    viewModel: ConfiguracoesUsuarioViewModel,
    modifier: Modifier = Modifier
) {
    val formatoCard = RoundedCornerShape(18.dp)

    Card(
        modifier = modifier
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

            Button(
                onClick = { viewModel.abrirDialogoExclusao() },
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = RosaErro
                ),
                border = BorderStroke(1.dp, RosaErro.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Deletar Conta",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            }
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
                    text = "1.0",
                    color = Branco,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(4.dp))

            Botao(
                texto = "Entre em Contato",
                onClick = {}
            )
        }
    }
}

@Composable
private fun ItemSwitchAlerta(
    titulo: String,
    subtitulo: String,
    marcado: Boolean,
    aoMudar: (Boolean) -> Unit,
    habilitado: Boolean = true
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
            enabled = habilitado,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Branco,
                checkedTrackColor = Ciano,
                uncheckedThumbColor = CinzaTexto,
                uncheckedTrackColor = AzulCampo,
                disabledCheckedThumbColor = Branco,
                disabledCheckedTrackColor = Ciano,
                disabledUncheckedThumbColor = CinzaTexto,
                disabledUncheckedTrackColor = AzulCampo
            )
        )
    }
}

@Composable
private fun CardPreferenciasSistema(modifier: Modifier = Modifier) {
    val formatoCard = RoundedCornerShape(18.dp)
    var unidadeTemperatura by remember { mutableStateOf("Celsius (°C)") }

    Card(
        modifier = modifier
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
                text = "Preferências",
                color = Branco,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            CampoSelect(
                valor = unidadeTemperatura,
                opcoes = listOf("Celsius (°C)", "Fahrenheit (°F)"),
                aoSelecionar = { unidadeTemperatura = it },
                rotulo = "Unidade de Temperatura"
            )

            ItemSwitchAlerta(
                titulo = "Sons do Sistema",
                subtitulo = "Efeitos sonoros ao interagir com o sistema",
                marcado = false,
                aoMudar = {},
                habilitado = false
            )

            ItemSwitchAlerta(
                titulo = "Notificações no Aplicativo",
                subtitulo = "Avisos de alertas exibidos dentro do app",
                marcado = false,
                aoMudar = {},
                habilitado = false
            )

            ItemSwitchAlerta(
                titulo = "Relatórios Semanais",
                subtitulo = "Compilado geral de estabilidade dos aquários",
                marcado = false,
                aoMudar = {},
                habilitado = false
            )
        }
    }
}

@Composable
private fun DialogoExclusaoConta(
    senha: String,
    erro: String?,
    excluindo: Boolean,
    aoMudarSenha: (String) -> Unit,
    aoConfirmar: () -> Unit,
    aoCancelar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = aoCancelar,
        shape = RoundedCornerShape(18.dp),
        containerColor = Color(0xFF153F70),
        title = {
            Text(
                text = "Deletar Conta",
                color = Branco,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Esta ação é permanente e removerá todos os seus dados. Confirme sua senha para continuar.",
                    color = CinzaTexto,
                    fontSize = 13.sp
                )

                CampoTexto(
                    valor = senha,
                    aoMudarValor = aoMudarSenha,
                    rotulo = "SENHA",
                    placeholder = "••••••••",
                    iconeEsquerda = Res.drawable.lock,
                    eSenha = true,
                    mensagemErro = erro,
                    tecladoOpcoes = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    )
                )
            }
        },
        confirmButton = {
            TextButton(onClick = aoConfirmar, enabled = !excluindo) {
                Text(
                    text = if (excluindo) "Deletando..." else "Deletar",
                    color = RosaErro,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = aoCancelar, enabled = !excluindo) {
                Text(
                    text = "Cancelar",
                    color = CinzaTexto
                )
            }
        }
    )
}