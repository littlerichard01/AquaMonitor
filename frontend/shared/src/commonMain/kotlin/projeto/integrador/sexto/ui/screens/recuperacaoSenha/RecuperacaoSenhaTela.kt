package projeto.integrador.sexto.ui.screens.recuperacaoSenha

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import projeto.integrador.sexto.generated.resources.Res
import projeto.integrador.sexto.generated.resources.email
import projeto.integrador.sexto.ui.components.Botao
import projeto.integrador.sexto.ui.components.CampoTexto
import projeto.integrador.sexto.ui.theme.AzulEscuro
import projeto.integrador.sexto.ui.theme.AzulFundo
import projeto.integrador.sexto.ui.theme.Ciano
import projeto.integrador.sexto.ui.theme.CinzaTexto
import projeto.integrador.sexto.ui.theme.RosaErro

@Composable
fun RecuperacaoSenhaTela(
    aoVoltarParaLogin: () -> Unit
) {
    var email by remember { mutableStateOf("") }

    val fundoDegrade = Brush.verticalGradient(
        colors = listOf(
            AzulEscuro,
            Color(0xFF0A345B),
            AzulFundo
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(fundoDegrade)
            .padding(horizontal = 24.dp, vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Canvas(Modifier.size(64.dp)) {
                drawCircle(
                    color = RosaErro,
                    style = Stroke(width = 1.5.dp.toPx())
                )
                drawCircle(
                    color = RosaErro,
                    radius = 11.dp.toPx(),
                    style = Stroke(width = 1.5.dp.toPx())
                )

                val centro = size.width / 2
                val metadeTraco = 3.dp.toPx()
                drawLine(
                    color = RosaErro,
                    start = Offset(centro - metadeTraco, centro - metadeTraco),
                    end = Offset(centro + metadeTraco, centro + metadeTraco),
                    strokeWidth = 1.5.dp.toPx()
                )
                drawLine(
                    color = RosaErro,
                    start = Offset(centro + metadeTraco, centro - metadeTraco),
                    end = Offset(centro - metadeTraco, centro + metadeTraco),
                    strokeWidth = 1.5.dp.toPx()
                )
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = "Recuperação de Acesso",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Insira seu e-mail e enviaremos um link para\nredefinição da sua senha",
                color = CinzaTexto,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(24.dp))

            CampoTexto(
                valor = email,
                aoMudarValor = { email = it },
                rotulo = "E-MAIL:",
                placeholder = "peixoto@gmail.com",
                iconeEsquerda = Res.drawable.email,
                tecladoOpcoes = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Done
                )
            )

            Spacer(Modifier.height(36.dp))

            Botao(
                texto = "Enviar link",
                onClick = { }
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Faça seu login",
                color = Ciano,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { aoVoltarParaLogin() }
            )
        }
    }
}
