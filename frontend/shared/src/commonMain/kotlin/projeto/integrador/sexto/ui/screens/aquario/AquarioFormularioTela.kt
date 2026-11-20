
package projeto.integrador.sexto.ui.screens.aquario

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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import projeto.integrador.sexto.generated.resources.Res
import projeto.integrador.sexto.generated.resources.voltar
import projeto.integrador.sexto.ui.components.Botao
import projeto.integrador.sexto.ui.components.CampoSelect
import projeto.integrador.sexto.ui.components.CampoTexto
import projeto.integrador.sexto.ui.theme.AzulFundo
import projeto.integrador.sexto.ui.theme.AzulCampo
import projeto.integrador.sexto.ui.theme.AzulEscuro
import projeto.integrador.sexto.ui.theme.Ciano
import projeto.integrador.sexto.ui.theme.CinzaTexto
import projeto.integrador.sexto.ui.theme.RosaErro
import projeto.integrador.sexto.ui.theme.Branco

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AquarioFormularioTela(
    aoVoltar: () -> Unit
) {
    val viewModel = remember { AquarioFormularioViewModel() }
    val state = viewModel.uiState
    val scrollState = rememberScrollState()

    val tiposAquario = listOf(
        "AGUA_DOCE",
        "AGUA_SALGADA"
    )

    val statusAquario = listOf(
        "ATIVO",
        "INATIVO",
        "VENDIDO"
    )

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
                    text = "Novo Aquário",
                    color = Branco,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Cadastre e configure um novo aquário",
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
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 5.dp
                    )
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {

                        CampoTexto(
                            valor = state.nome,
                            aoMudarValor = viewModel::aoMudarNome,
                            rotulo = "NOME DO AQUÁRIO",
                            placeholder = "Ex.: Recife de Coral",
                            mensagemErro = state.erroNome,
                            tecladoOpcoes = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Next
                            )
                        )

                        BoxWithConstraints(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (maxWidth >= 500.dp) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CampoSelect(
                                        valor = state.tipo,
                                        opcoes = tiposAquario,
                                        aoSelecionar = viewModel::aoMudarTipo,
                                        rotulo = "TIPO DE ÁGUA",
                                        placeholder = "Selecione o tipo",
                                        mensagemErro = state.erroTipo,
                                        modifier = Modifier.weight(1f)
                                    )

                                    CampoTexto(
                                        valor = state.volumeLitros,
                                        aoMudarValor = viewModel::aoMudarVolumeLitros,
                                        rotulo = "VOLUME (LITROS)",
                                        placeholder = "Ex.: 250",
                                        mensagemErro = state.erroVolumeLitros,
                                        tecladoOpcoes = KeyboardOptions(
                                            keyboardType = KeyboardType.Decimal,
                                            imeAction = ImeAction.Next
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            } else {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    CampoSelect(
                                        valor = state.tipo,
                                        opcoes = tiposAquario,
                                        aoSelecionar = viewModel::aoMudarTipo,
                                        rotulo = "TIPO DE ÁGUA",
                                        placeholder = "Selecione o tipo",
                                        mensagemErro = state.erroTipo
                                    )

                                    CampoTexto(
                                        valor = state.volumeLitros,
                                        aoMudarValor = viewModel::aoMudarVolumeLitros,
                                        rotulo = "VOLUME (LITROS)",
                                        placeholder = "Ex.: 250",
                                        mensagemErro = state.erroVolumeLitros,
                                        tecladoOpcoes = KeyboardOptions(
                                            keyboardType = KeyboardType.Decimal,
                                            imeAction = ImeAction.Next
                                        )
                                    )
                                }
                            }
                        }

                        BoxWithConstraints(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (maxWidth >= 500.dp) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CampoTexto(
                                        valor = state.localizacao,
                                        aoMudarValor = viewModel::aoMudarLocalizacao,
                                        rotulo = "LOCALIZAÇÃO",
                                        placeholder = "Ex.: Sala de estar",
                                        modifier = Modifier.weight(1f),
                                        tecladoOpcoes = KeyboardOptions(
                                            keyboardType = KeyboardType.Text,
                                            imeAction = ImeAction.Next
                                        )
                                    )

                                    CampoTexto(
                                        valor = state.preco,
                                        aoMudarValor = viewModel::aoMudarPreco,
                                        rotulo = "PREÇO (R$)",
                                        placeholder = "Ex.: 1200,00",
                                        mensagemErro = state.erroPreco,
                                        modifier = Modifier.weight(1f),
                                        tecladoOpcoes = KeyboardOptions(
                                            keyboardType = KeyboardType.Decimal,
                                            imeAction = ImeAction.Next
                                        )
                                    )
                                }
                            } else {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    CampoTexto(
                                        valor = state.localizacao,
                                        aoMudarValor = viewModel::aoMudarLocalizacao,
                                        rotulo = "LOCALIZAÇÃO",
                                        placeholder = "Ex.: Sala de estar",
                                        tecladoOpcoes = KeyboardOptions(
                                            keyboardType = KeyboardType.Text,
                                            imeAction = ImeAction.Next
                                        )
                                    )

                                    CampoTexto(
                                        valor = state.preco,
                                        aoMudarValor = viewModel::aoMudarPreco,
                                        rotulo = "PREÇO (R$)",
                                        placeholder = "Ex.: 1200,00",
                                        mensagemErro = state.erroPreco,
                                        tecladoOpcoes = KeyboardOptions(
                                            keyboardType = KeyboardType.Decimal,
                                            imeAction = ImeAction.Next
                                        )
                                    )
                                }
                            }
                        }

                        CampoTexto(
                            valor = state.descricao,
                            aoMudarValor = viewModel::aoMudarDescricao,
                            rotulo = "DESCRIÇÃO",
                            placeholder = "Descreva as características do aquário...",
                            tecladoOpcoes = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Done
                            )
                        )

                        CampoSelect(
                            valor = state.status,
                            opcoes = statusAquario,
                            aoSelecionar = viewModel::aoMudarStatus,
                            rotulo = "STATUS",
                            placeholder = "Selecione o status"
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
                                "Cadastrando..."
                            } else {
                                "Cadastrar Aquário"
                            },
                            onClick = {
                                viewModel.gravar()
                            },
                            habilitado = !state.carregando
                        )

                        TextButton(
                            onClick = {
                                viewModel.limparCampos()
                            },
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
                                modifier = Modifier.align(
                                    Alignment.CenterHorizontally
                                )
                            )
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
