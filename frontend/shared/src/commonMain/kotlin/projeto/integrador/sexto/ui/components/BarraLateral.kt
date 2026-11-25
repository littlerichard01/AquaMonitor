package projeto.integrador.sexto.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import projeto.integrador.sexto.ui.screens.home.IcoAquario
import projeto.integrador.sexto.ui.screens.home.IcoAlimentacao
import projeto.integrador.sexto.ui.screens.home.IcoCarrinho
import projeto.integrador.sexto.ui.screens.home.IcoChevronDireita
import projeto.integrador.sexto.ui.screens.home.IcoClientes
import projeto.integrador.sexto.ui.screens.home.IcoEngrenagem
import projeto.integrador.sexto.ui.screens.home.IcoGrade
import projeto.integrador.sexto.ui.screens.home.IcoLapis
import projeto.integrador.sexto.ui.screens.home.IcoMonitor
import projeto.integrador.sexto.ui.screens.home.IcoPeixe
import projeto.integrador.sexto.ui.screens.home.IcoSetaEsquerda
import projeto.integrador.sexto.ui.screens.home.IcoSino
import projeto.integrador.sexto.ui.theme.AzulCampo
import projeto.integrador.sexto.ui.theme.Borda
import projeto.integrador.sexto.ui.theme.Branco
import projeto.integrador.sexto.ui.theme.Ciano
import projeto.integrador.sexto.ui.theme.CinzaTexto
import projeto.integrador.sexto.ui.theme.Painel

private val CorNavInativo = Color(0xFF83A8C4)
private val CorNavAtivoFundo = Color(0xFF0C416D)
private val CorNavAtivoBorda = Color(0xFF135782)

/** Entidades-chave usadas para destacar o item ativo na barra lateral. */
object EntidadeNav {
    const val DASHBOARD = "Dashboard"
    const val AQUARIOS = "Aquarios"
    const val CONFIGURACOES_USUARIO = "Configuracoes do Usuario"
    const val MONITORAMENTO = "Leituras de Temperatura"
    const val CLIENTES = "Compradores"
    const val ALERTAS = "Alertas"
    const val PROGRAMACOES_ALIMENTACAO = "Programacoes de Alimentacao"
}

@Composable
fun BarraLateral(
    nomeUsuario: String,
    aoSair: () -> Unit,
    aoSelecionarEntidade: (String) -> Unit,
    modifier: Modifier = Modifier,
    compacta: Boolean = false,
    itemAtivo: String = EntidadeNav.DASHBOARD
) {
    Column(
        modifier = modifier
            .background(Painel)
            .drawBehind {
                // Borda na lateral direita, mesma cor das bordas dos blocos.
                if (!compacta) {
                    val largura = 1.dp.toPx()
                    drawLine(
                        color = Borda,
                        start = Offset(size.width - largura / 2f, 0f),
                        end = Offset(size.width - largura / 2f, size.height),
                        strokeWidth = largura
                    )
                }
            }
            .padding(22.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            ItemNav(
                icone = IcoGrade,
                texto = "Dashboard",
                ativo = itemAtivo == EntidadeNav.DASHBOARD
            ) { aoSelecionarEntidade(EntidadeNav.DASHBOARD) }

            ItemNav(
                icone = IcoAquario,
                texto = "Meus Aquários",
                ativo = itemAtivo == EntidadeNav.AQUARIOS
            ) { aoSelecionarEntidade(EntidadeNav.AQUARIOS) }

            ItemNavSubmenu(
                icone = IcoPeixe,
                texto = "Meus Peixes",
                ativo = itemAtivo == "Especimes" || itemAtivo == "Especies",
                opcoes = listOf(
                    OpcaoSubmenu("Minhas Espécimes") { aoSelecionarEntidade("Especimes") },
                    OpcaoSubmenu("Minhas Espécies") { aoSelecionarEntidade("Especies") }
                )
            )

            ItemNav(
                icone = IcoMonitor,
                texto = "Monitoramento",
                ativo = itemAtivo == EntidadeNav.MONITORAMENTO
            ) { aoSelecionarEntidade(EntidadeNav.MONITORAMENTO) }

            ItemNav(
                icone = IcoMonitor,
                texto = "Dispositivos IoT",
                ativo = itemAtivo == "Dispositivos IoT"
            ) { aoSelecionarEntidade("Dispositivos IoT") }

            ItemNav(
                icone = IcoAlimentacao,
                texto = "Programações de Alimentação",
                ativo = itemAtivo == EntidadeNav.PROGRAMACOES_ALIMENTACAO
            ) { aoSelecionarEntidade(EntidadeNav.PROGRAMACOES_ALIMENTACAO) }

            ItemNav(
                icone = IcoSino,
                texto = "Alertas",
                ativo = itemAtivo == "Alertas"
            ) { aoSelecionarEntidade("Alertas") }

            ItemNav(
                icone = IcoClientes,
                texto = "Meus Clientes",
                ativo = itemAtivo == EntidadeNav.CLIENTES
            ) { aoSelecionarEntidade(EntidadeNav.CLIENTES) }

            ItemNav(
                icone = IcoCarrinho,
                texto = "Minhas Vendas",
                ativo = itemAtivo == "Vendas"
            ) { aoSelecionarEntidade("Vendas") }

            ItemNav(
                icone = IcoEngrenagem,
                texto = "Configurações",
                ativo = itemAtivo == EntidadeNav.CONFIGURACOES_USUARIO
            ) { aoSelecionarEntidade(EntidadeNav.CONFIGURACOES_USUARIO) }

            ItemNav(icone = IcoSetaEsquerda, texto = "Sair", onClick = aoSair)
        }

        if (compacta) {
            Spacer(Modifier.height(16.dp))
        } else {
            Spacer(Modifier.weight(1f))
        }

        PerfilUsuario(
            nomeUsuario = nomeUsuario,
            aoEditar = { aoSelecionarEntidade(EntidadeNav.CONFIGURACOES_USUARIO) }
        )
    }
}

private data class OpcaoSubmenu(
    val rotulo: String,
    val aoSelecionar: () -> Unit
)

@Composable
private fun ItemNav(
    icone: Painter,
    texto: String,
    ativo: Boolean = false,
    onClick: () -> Unit
) {
    val fundo = if (ativo) CorNavAtivoFundo else Color.Transparent
    val borda = if (ativo) CorNavAtivoBorda else Color.Transparent
    val cor = if (ativo) Branco else CorNavInativo

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(fundo)
            .border(1.dp, borda, RoundedCornerShape(13.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(13.dp)
    ) {
        Icon(icone, contentDescription = null, tint = cor, modifier = Modifier.size(17.dp))
        Text(
            text = texto,
            color = cor,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (ativo) {
            Box(
                Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(Ciano)
            )
        }
    }
}

@Composable
private fun ItemNavSubmenu(
    icone: Painter,
    texto: String,
    opcoes: List<OpcaoSubmenu>,
    ativo: Boolean = false
) {
    var expandido by remember { mutableStateOf(false) }
    val destacado = ativo || expandido
    val cor = if (ativo) Branco else CorNavInativo

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(if (destacado) CorNavAtivoFundo else Color.Transparent)
                .clickable { expandido = !expandido }
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            Icon(icone, contentDescription = null, tint = cor, modifier = Modifier.size(17.dp))
            Text(
                text = texto,
                color = cor,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                IcoChevronDireita,
                contentDescription = null,
                tint = CorNavInativo,
                modifier = Modifier
                    .size(14.dp)
                    .rotate(if (expandido) 90f else 0f)
            )
        }

        if (expandido) {
            Column(
                modifier = Modifier.padding(start = 30.dp, top = 4.dp, bottom = 4.dp)
            ) {
                opcoes.forEach { opcao ->
                    Text(
                        text = opcao.rotulo,
                        color = CorNavInativo,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .clickable(onClick = opcao.aoSelecionar)
                            .padding(horizontal = 11.dp, vertical = 9.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PerfilUsuario(
    nomeUsuario: String,
    aoEditar: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CorNavAtivoFundo, RoundedCornerShape(15.dp))
            .border(1.dp, Color(0xFF134B6F), RoundedCornerShape(15.dp))
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Color(0xFF0B3C68)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = iniciais(nomeUsuario),
                color = Ciano,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Text(
            text = nomeUsuario,
            color = Branco,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(AzulCampo)
                .clickable(onClick = aoEditar),
            contentAlignment = Alignment.Center
        ) {
            Icon(IcoLapis, contentDescription = "Editar usuário", tint = CinzaTexto, modifier = Modifier.size(14.dp))
        }
    }
}

private fun iniciais(nome: String): String {
    return nome.trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { nome.take(2).uppercase() }
}
