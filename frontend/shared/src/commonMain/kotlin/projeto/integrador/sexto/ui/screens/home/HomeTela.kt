package projeto.integrador.sexto.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import projeto.integrador.sexto.ui.components.Botao
import projeto.integrador.sexto.ui.theme.AzulFundo
import projeto.integrador.sexto.ui.theme.Ciano
import projeto.integrador.sexto.ui.theme.CinzaTexto

private val entidadesDashboard = listOf(
    "Cadastrar Loja",
    "Especies",
    "Aquarios",
    "Compradores",
    "Especimes",
    "Configuracoes de Temperatura",
    "Programacoes de Alimentacao",
    "Alertas",
    "Dispositivos IoT",
    "Leituras de Temperatura",
    "Vendas"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTela(
    aoSair: () -> Unit,
    aoSelecionarEntidade: (String) -> Unit
) {
    val viewModel = remember { HomeViewModel() }
    val state = viewModel.uiState

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "AquaMonitor") }
            )
        },
        containerColor = AzulFundo
    ) { paddingInterno ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingInterno),
            contentAlignment = Alignment.Center
        ) {
            when {
                state.carregando -> {
                    CircularProgressIndicator(color = Ciano)
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = state.saudacao,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Escolha uma entidade para testar as rotas:",
                            fontSize = 16.sp,
                            color = CinzaTexto
                        )

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(entidadesDashboard) { entidade ->
                                Botao(
                                    texto = entidade,
                                    onClick = {
                                        viewModel.abrirEntidade(entidade)
                                        aoSelecionarEntidade(entidade)
                                    }
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        Botao(
                            texto = "Sair",
                            onClick = {
                                viewModel.pedirParaSair()
                                aoSair()
                            }
                        )
                    }
                }
            }
        }
    }
}