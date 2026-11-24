package projeto.integrador.sexto.ui.screens.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import projeto.integrador.sexto.generated.resources.Res
import projeto.integrador.sexto.generated.resources.alerta_circulo
import projeto.integrador.sexto.generated.resources.alerta_triangulo
import projeto.integrador.sexto.generated.resources.alimentacao
import projeto.integrador.sexto.generated.resources.aquario
import projeto.integrador.sexto.generated.resources.carrinho
import projeto.integrador.sexto.generated.resources.clientes
import projeto.integrador.sexto.generated.resources.dashboard
import projeto.integrador.sexto.generated.resources.engrenagem
import projeto.integrador.sexto.generated.resources.lapis
import projeto.integrador.sexto.generated.resources.monitoramento
import projeto.integrador.sexto.generated.resources.seta_direita
import projeto.integrador.sexto.generated.resources.seta_esquerda
import projeto.integrador.sexto.generated.resources.sino
import projeto.integrador.sexto.generated.resources.termometro

val IcoGrade: Painter
    @Composable get() = painterResource(Res.drawable.dashboard)

val IcoAquario: Painter
    @Composable get() = painterResource(Res.drawable.aquario)

val IcoMonitor: Painter
    @Composable get() = painterResource(Res.drawable.monitoramento)

val IcoSino: Painter
    @Composable get() = painterResource(Res.drawable.sino)

val IcoClientes: Painter
    @Composable get() = painterResource(Res.drawable.clientes)

val IcoCarrinho: Painter
    @Composable get() = painterResource(Res.drawable.carrinho)

val IcoEngrenagem: Painter
    @Composable get() = painterResource(Res.drawable.engrenagem)

val IcoLapis: Painter
    @Composable get() = painterResource(Res.drawable.lapis)

val IcoSetaEsquerda: Painter
    @Composable get() = painterResource(Res.drawable.seta_esquerda)

val IcoSetaDireita: Painter
    @Composable get() = painterResource(Res.drawable.seta_direita)

val IcoChevronDireita: Painter
    @Composable get() = painterResource(Res.drawable.seta_direita)

val IcoTermometro: Painter
    @Composable get() = painterResource(Res.drawable.termometro)

val IcoAlertaTriangulo: Painter
    @Composable get() = painterResource(Res.drawable.alerta_triangulo)

val IcoAlertaCirculo: Painter
    @Composable get() = painterResource(Res.drawable.alerta_circulo)

val IcoAlimentacao: Painter
    @Composable get() = painterResource(Res.drawable.alimentacao)

// ---------------------------------------------------------------------------
// Icones sem equivalente no Material Symbols, desenhados como ImageVector.
// ---------------------------------------------------------------------------

private fun vetorIcone(
    nome: String,
    tracados: List<String> = emptyList(),
    preenchidos: List<String> = emptyList(),
    espessura: Float = 2f
): ImageVector {
    val construtor = ImageVector.Builder(
        name = nome,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    )

    tracados.forEach { caminho ->
        construtor.addPath(
            pathData = addPathNodes(caminho),
            fill = null,
            stroke = SolidColor(Color.White),
            strokeLineWidth = espessura,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
    }

    preenchidos.forEach { caminho ->
        construtor.addPath(
            pathData = addPathNodes(caminho),
            fill = SolidColor(Color.White)
        )
    }

    return construtor.build()
}

private val Peixe: ImageVector = vetorIcone(
    nome = "peixe",
    tracados = listOf("M3 12c3.5-5 10.5-7 15-3l3-3v12l-3-3c-4.5 4-11.5 2-15-3Z"),
    preenchidos = listOf("M14 9a1 1 0 1 0 0 2 1 1 0 1 0 0-2")
)

private val PeixeDoce: ImageVector = vetorIcone(
    nome = "peixeDoce",
    tracados = listOf(
        "M3 12c3-5 10-7 15-3l3-3v12l-3-3c-5 4-12 2-15-3Z",
        "M8 8 6 5m2 11-2 3"
    ),
    preenchidos = listOf("M14 9.2a.8 .8 0 1 0 0 1.6.8 .8 0 1 0 0-1.6")
)

// Peixe cortado por um traco: representa um aquario ativo cujo dispositivo
// existe, mas esta offline (sem monitoramento no momento).
private val PeixeOffline: ImageVector = vetorIcone(
    nome = "peixeOffline",
    tracados = listOf(
        "M3 12c3.5-5 10.5-7 15-3l3-3v12l-3-3c-4.5 4-11.5 2-15-3Z",
        "M4 4 20 20"
    )
)

private val Ph: ImageVector = vetorIcone(
    nome = "ph",
    tracados = listOf(
        "M12 3.5c-2.7 3.8-6.5 7.4-6.5 11a6.5 6.5 0 0 0 13 0c0-3.6-3.8-7.2-6.5-11Z",
        "m4 4 16 16"
    )
)

private val Coral: ImageVector = vetorIcone(
    nome = "coral",
    preenchidos = listOf("M12 4a8 8 0 1 0 0 16 8 8 0 0 0 0-16")
)

private val Lupa: ImageVector = vetorIcone(
    nome = "lupa",
    tracados = listOf(
        "M11 4a7 7 0 1 0 0 14 7 7 0 0 0 0-14Z",
        "m16.5 16.5 4.5 4.5"
    )
)

private val Lixeira: ImageVector = vetorIcone(
    nome = "lixeira",
    tracados = listOf(
        "M5 7h14",
        "M10 11v6",
        "M14 11v6",
        "M6 7l1 12a1 1 0 0 0 1 1h8a1 1 0 0 0 1-1l1-12",
        "M9 7V5a1 1 0 0 1 1-1h4a1 1 0 0 1 1 1v2"
    )
)

private val Calendario: ImageVector = vetorIcone(
    nome = "calendario",
    tracados = listOf(
        "M4 6a2 2 0 0 1 2-2h12a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6Z",
        "M4 10h16",
        "M8 3v4",
        "M16 3v4"
    )
)

private val Fechar: ImageVector = vetorIcone(
    nome = "fechar",
    tracados = listOf(
        "M6 6 18 18",
        "m18 6-12 12"
    )
)

val IcoPeixe: Painter
    @Composable get() = rememberVectorPainter(Peixe)

val IcoPeixeDoce: Painter
    @Composable get() = rememberVectorPainter(PeixeDoce)

val IcoPeixeOffline: Painter
    @Composable get() = rememberVectorPainter(PeixeOffline)

val IcoPh: Painter
    @Composable get() = rememberVectorPainter(Ph)

val IcoCoral: Painter
    @Composable get() = rememberVectorPainter(Coral)

val IcoLupa: Painter
    @Composable get() = rememberVectorPainter(Lupa)

val IcoLixeira: Painter
    @Composable get() = rememberVectorPainter(Lixeira)

val IcoCalendario: Painter
    @Composable get() = rememberVectorPainter(Calendario)

val IcoFechar: Painter
    @Composable get() = rememberVectorPainter(Fechar)
