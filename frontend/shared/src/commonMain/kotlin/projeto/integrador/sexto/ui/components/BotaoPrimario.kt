package projeto.integrador.sexto.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import projeto.integrador.sexto.ui.theme.BiolumeCyan

// Componente de botao principal reutilizavel.
// Use ele para acoes principais da tela, como "Entrar", "Salvar", "Deploy Profile".
//
// Parametros:
//   texto -> texto exibido dentro do botao.
//   onClick -> funcao chamada quando o usuario clicar no botao.
//   modifier -> modificador opcional para customizar tamanho/margens.
//   habilitado -> se false o botao fica acinzentado e bloqueia cliques.
@Composable
fun BotaoPrimario(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true
) {
    // Formato arredondado em pilula conforme prototipo do Figma.
    val formaBotao = RoundedCornerShape(26.dp)

    // Degradê horizontal utilizando a paleta oceanica de destaque (BiolumeCyan -> Azul Marinho).
    val pincelGradiente = Brush.horizontalGradient(
        colors = listOf(
            BiolumeCyan,
            Color(0xFF007599)
        )
    )

    Button(
        onClick = onClick,
        enabled = habilitado,
        shape = formaBotao,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(formaBotao)
                .then(
                    if (habilitado) Modifier.background(pincelGradiente)
                    else Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = texto,
                color = if (habilitado) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}