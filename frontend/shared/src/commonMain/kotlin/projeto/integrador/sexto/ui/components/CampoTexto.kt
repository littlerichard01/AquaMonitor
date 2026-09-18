package projeto.integrador.sexto.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import projeto.integrador.sexto.ui.theme.BiolumeCyan
import projeto.integrador.sexto.ui.theme.LiquidSlate
import projeto.integrador.sexto.ui.theme.OceanBlueContainer

// Componente de campo de texto reutilizavel com estilo padronizado.
// Use para inputs de login, cadastro, formularios em geral.
//
// Parametros:
//   valor -> texto atual do campo (estado controlado pelo caller).
//   aoMudarValor -> funcao chamada sempre que o texto mudar.
//   rotulo -> texto acima do campo (label).
//   placeholder -> texto de dica dentro do campo quando estiver vazio.
//   modifier -> modificador opcional.
//   iconeEsquerda -> icone opcional posicionado no inicio do campo.
//   eSenha -> se true, aplica mascara de senha e adiciona controle de revelacao.
//   mensagemErro -> se nao-nula/vazia, mostra a mensagem em vermelho abaixo.
//   tecladoOpcoes -> configuracoes de teclado (tipo de entrada, action).
//   acoesTeclado -> acoes executadas pelos botoes do teclado.
@Composable
fun CampoTexto(
    valor: String,
    aoMudarValor: (String) -> Unit,
    rotulo: String,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    iconeEsquerda: ImageVector? = null,
    eSenha: Boolean = false,
    mensagemErro: String? = null,
    tecladoOpcoes: KeyboardOptions = KeyboardOptions.Default,
    acoesTeclado: KeyboardActions = KeyboardActions.Default
) {
    val temErro = !mensagemErro.isNullOrBlank()

    // Controla o estado de revelacao do conteudo protegido por senha.
    var senhaVisivel by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        // Label fixada acima do campo com formatacao superior em caixa alta.
        if (rotulo.isNotBlank()) {
            Text(
                text = rotulo.uppercase(),
                color = LiquidSlate,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 6.dp, start = 2.dp)
            )
        }

        OutlinedTextField(
            value = valor,
            onValueChange = aoMudarValor,
            placeholder = {
                if (placeholder.isNotBlank()) {
                    Text(
                        text = placeholder,
                        color = LiquidSlate.copy(alpha = 0.6f),
                        fontSize = 14.sp
                    )
                }
            },
            isError = temErro,
            // Icone a esquerda estilizado com a cor LiquidSlate.
            leadingIcon = if (iconeEsquerda != null) {
                {
                    Icon(
                        imageVector = iconeEsquerda,
                        contentDescription = null,
                        tint = LiquidSlate
                    )
                }
            } else null,
            // Alternador de senha textual e compativel com todas as plataformas.
            trailingIcon = if (eSenha) {
                {
                    Text(
                        text = if (senhaVisivel) "Ocultar" else "Ver",
                        color = LiquidSlate,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clickable { senhaVisivel = !senhaVisivel }
                            .padding(end = 12.dp)
                    )
                }
            } else null,
            // Alterna entre mascara de bolinhas e texto aberto.
            visualTransformation = if (eSenha && !senhaVisivel) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = tecladoOpcoes,
            keyboardActions = acoesTeclado,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = OceanBlueContainer,
                unfocusedContainerColor = OceanBlueContainer,
                errorContainerColor = OceanBlueContainer,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                cursorColor = BiolumeCyan,
                errorCursorColor = MaterialTheme.colorScheme.error,
                focusedBorderColor = BiolumeCyan,
                unfocusedBorderColor = Color.Transparent,
                errorBorderColor = MaterialTheme.colorScheme.error
            )
        )

        // Mensagem de validacao exibida logo abaixo do campo caso haja erro.
        if (temErro) {
            Text(
                text = mensagemErro.orEmpty(),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, top = 4.dp)
            )
        }
    }
}