
package projeto.integrador.sexto.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import projeto.integrador.sexto.ui.theme.AzulCampo
import projeto.integrador.sexto.ui.theme.Ciano
import projeto.integrador.sexto.ui.theme.CinzaTexto
import projeto.integrador.sexto.ui.theme.RosaErro

@Composable
fun CampoTexto(
    valor: String,
    aoMudarValor: (String) -> Unit,
    rotulo: String,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    iconeEsquerda: DrawableResource? = null,
    eSenha: Boolean = false,
    mensagemErro: String? = null,
    tecladoOpcoes: KeyboardOptions = KeyboardOptions.Default,
    acoesTeclado: KeyboardActions = KeyboardActions.Default
) {
    val temErro = !mensagemErro.isNullOrBlank()
    var senhaVisivel by remember { mutableStateOf(false) }

    val formato = RoundedCornerShape(10.dp)
    val corBorda = if (temErro) RosaErro else Color.White.copy(alpha = 0.08f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = rotulo.uppercase(),
            color = CinzaTexto,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(
                start = 2.dp,
                bottom = 6.dp
            )
        )

        TextField(
            value = valor,
            onValueChange = aoMudarValor,
            placeholder = {
                Text(
                    text = placeholder,
                    color = CinzaTexto.copy(alpha = 0.85f),
                    fontSize = 13.sp
                )
            },
            leadingIcon = if (iconeEsquerda != null) {
                {
                    Icon(
                        painter = painterResource(iconeEsquerda),
                        contentDescription = rotulo,
                        tint = CinzaTexto
                    )
                }
            } else null,
            trailingIcon = if (eSenha) {
                {
                    Text(
                        text = if (senhaVisivel) "Ocultar" else "Ver",
                        color = CinzaTexto,
                        fontSize = 11.sp,
                        modifier = Modifier
                            .clickable {
                                senhaVisivel = !senhaVisivel
                            }
                            .padding(end = 8.dp)
                    )
                }
            } else null,
            visualTransformation = if (eSenha && !senhaVisivel) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            keyboardOptions = tecladoOpcoes,
            keyboardActions = acoesTeclado,
            singleLine = true,
            shape = formato,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = AzulCampo,
                unfocusedContainerColor = AzulCampo,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                cursorColor = Ciano
            ),
            modifier = Modifier
                .fillMaxWidth()
                .background(AzulCampo, formato)
                .border(1.dp, corBorda, formato)
        )

        if (temErro) {
            Text(
                text = mensagemErro.orEmpty(),
                color = RosaErro,
                fontSize = 11.sp,
                modifier = Modifier.padding(
                    start = 8.dp,
                    top = 4.dp
                )
            )
        }
    }
}
