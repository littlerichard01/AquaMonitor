package projeto.integrador.sexto.ui.screens.venda

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import projeto.integrador.sexto.generated.resources.Res
import projeto.integrador.sexto.generated.resources.voltar
import projeto.integrador.sexto.ui.components.Botao
import projeto.integrador.sexto.ui.components.CampoTexto
import projeto.integrador.sexto.ui.theme.AzulEscuro
import projeto.integrador.sexto.ui.theme.AzulFundo
import projeto.integrador.sexto.ui.theme.Branco
import projeto.integrador.sexto.ui.theme.Ciano
import projeto.integrador.sexto.ui.theme.CinzaTexto
import projeto.integrador.sexto.ui.theme.RosaErro

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendaFormularioTela(
    aoVoltar: () -> Unit
) {
    val viewModel = remember { VendaFormularioViewModel() }
    DisposableEffect(Unit) {
        onDispose { viewModel.onCleared() }
    }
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
                .padding(horizontal = 20.dp, vertical = 28.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Nova Venda",
                    color = Branco,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Registre a venda de um aquário ou espécime",
                    color = CinzaTexto,
                    fontSize = 13.sp
                )

                Spacer(Modifier.height(28.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFF153F70)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            if (maxWidth >= 500.dp) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CampoTexto(
                                        valor = state.valor,
                                        aoMudarValor = viewModel::aoMudarValor,
                                        rotulo = "VALOR (R$)",
                                        placeholder = "Ex.: 150,00",
                                        mensagemErro = state.erroValor,
                                        tecladoOpcoes = KeyboardOptions(
                                            keyboardType = KeyboardType.Decimal,
                                            imeAction = ImeAction.Next
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )

                                    CampoTexto(
                                        valor = state.compradorId,
                                        aoMudarValor = viewModel::aoMudarCompradorId,
                                        rotulo = "ID DO COMPRADOR",
                                        placeholder = "Ex.: 1",
                                        mensagemErro = state.erroCompradorId,
                                        tecladoOpcoes = KeyboardOptions(
                                            keyboardType = KeyboardType.Number,
                                            imeAction = ImeAction.Next
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                    CampoTexto(
                                        valor = state.valor,
                                        aoMudarValor = viewModel::aoMudarValor,
                                        rotulo = "VALOR (R$)",
                                        placeholder = "Ex.: 150,00",
                                        mensagemErro = state.erroValor,
                                        tecladoOpcoes = KeyboardOptions(
                                            keyboardType = KeyboardType.Decimal,
                                            imeAction = ImeAction.Next
                                        )
                                    )

                                    CampoTexto(
                                        valor = state.compradorId,
                                        aoMudarValor = viewModel::aoMudarCompradorId,
                                        rotulo = "ID DO COMPRADOR",
                                        placeholder = "Ex.: 1",
                                        mensagemErro = state.erroCompradorId,
                                        tecladoOpcoes = KeyboardOptions(
                                            keyboardType = KeyboardType.Number,
                                            imeAction = ImeAction.Next
                                        )
                                    )
                                }
                            }
                        }

                        Text(
                            text = "Informe apenas um dos itens abaixo.",
                            color = CinzaTexto,
                            fontSize = 12.sp
                        )

                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            if (maxWidth >= 500.dp) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CampoTexto(
                                        valor = state.especimeId,
                                        aoMudarValor = viewModel::aoMudarEspecimeId,
                                        rotulo = "ID DO ESPÉCIME",
                                        placeholder = "Ex.: 12",
                                        tecladoOpcoes = KeyboardOptions(
                                            keyboardType = KeyboardType.Number,
                                            imeAction = ImeAction.Next
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )

                                    CampoTexto(
                                        valor = state.aquarioId,
                                        aoMudarValor = viewModel::aoMudarAquarioId,
                                        rotulo = "ID DO AQUÁRIO",
                                        placeholder = "Ex.: 3",
                                        tecladoOpcoes = KeyboardOptions(
                                            keyboardType = KeyboardType.Number,
                                            imeAction = ImeAction.Next
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                    CampoTexto(
                                        valor = state.especimeId,
                                        aoMudarValor = viewModel::aoMudarEspecimeId,
                                        rotulo = "ID DO ESPÉCIME",
                                        placeholder = "Ex.: 12",
                                        tecladoOpcoes = KeyboardOptions(
                                            keyboardType = KeyboardType.Number,
                                            imeAction = ImeAction.Next
                                        )
                                    )

                                    CampoTexto(
                                        valor = state.aquarioId,
                                        aoMudarValor = viewModel::aoMudarAquarioId,
                                        rotulo = "ID DO AQUÁRIO",
                                        placeholder = "Ex.: 3",
                                        tecladoOpcoes = KeyboardOptions(
                                            keyboardType = KeyboardType.Number,
                                            imeAction = ImeAction.Next
                                        )
                                    )
                                }
                            }
                        }

                        state.erroItem?.let { mensagem ->
                            Text(
                                text = mensagem,
                                color = RosaErro,
                                fontSize = 13.sp
                            )
                        }

                        CampoTexto(
                            valor = state.observacoes,
                            aoMudarValor = viewModel::aoMudarObservacoes,
                            rotulo = "OBSERVAÇÕES",
                            placeholder = "Opcional",
                            tecladoOpcoes = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Done
                            )
                        )

                        state.erroGeral?.let { mensagem ->
                            Text(
                                text = mensagem,
                                color = RosaErro,
                                fontSize = 13.sp
                            )
                        }

                        state.mensagemSucesso?.let { mensagem ->
                            Text(
                                text = mensagem,
                                color = Ciano,
                                fontSize = 13.sp
                            )
                        }

                        Spacer(Modifier.height(4.dp))

                        Botao(
                            texto = if (state.carregando) {
                                "Registrando..."
                            } else {
                                "Registrar Venda"
                            },
                            onClick = viewModel::gravar,
                            habilitado = !state.carregando
                        )

                        TextButton(
                            onClick = viewModel::limparCampos,
                            enabled = !state.carregando,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        ) {
                            Text(
                                text = "Limpar campos",
                                color = CinzaTexto
                            )
                        }

                        if (state.carregando) {
                            CircularProgressIndicator(
                                color = Ciano,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
