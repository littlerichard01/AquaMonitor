package projeto.integrador.sexto.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import projeto.integrador.sexto.ui.screens.home.IcoCalendario
import projeto.integrador.sexto.ui.screens.home.IcoFechar
import projeto.integrador.sexto.ui.theme.AzulCampo
import projeto.integrador.sexto.ui.theme.Borda
import projeto.integrador.sexto.ui.theme.Branco
import projeto.integrador.sexto.ui.theme.Ciano
import projeto.integrador.sexto.ui.theme.CinzaTexto
import projeto.integrador.sexto.ui.theme.Painel

/**
 * Campo de data com seletor via calendario.
 *
 * O valor trafegado e uma data ISO "AAAA-MM-DD" (ou vazio quando nao ha data
 * selecionada), enquanto o usuario ve o formato "DD/MM/AAAA".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampoData(
    valor: String,
    aoSelecionar: (String) -> Unit,
    rotulo: String,
    modifier: Modifier = Modifier,
    placeholder: String = "Selecione uma data"
) {
    var mostrarDialogo by remember { mutableStateOf(false) }
    val formato = RoundedCornerShape(10.dp)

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
            modifier = Modifier.padding(start = 2.dp, bottom = 6.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(formato)
                .background(AzulCampo)
                .border(1.dp, Borda, formato)
                .clickable { mostrarDialogo = true }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                painter = IcoCalendario,
                contentDescription = rotulo,
                tint = CinzaTexto,
                modifier = Modifier.size(18.dp)
            )

            Text(
                text = if (valor.isBlank()) placeholder else formatarDataBr(valor),
                color = if (valor.isBlank()) CinzaTexto.copy(alpha = 0.85f) else Branco,
                fontSize = 13.sp,
                modifier = Modifier.weight(1f)
            )

            if (valor.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .clickable { aoSelecionar("") },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = IcoFechar,
                        contentDescription = "Limpar data",
                        tint = CinzaTexto,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }

    if (mostrarDialogo) {
        val estado = rememberDatePickerState(
            initialSelectedDateMillis = dataIsoParaMillis(valor)
        )

        DatePickerDialog(
            onDismissRequest = { mostrarDialogo = false },
            colors = DatePickerDefaults.colors(containerColor = Painel),
            confirmButton = {
                TextButton(
                    onClick = {
                        estado.selectedDateMillis?.let { aoSelecionar(millisParaDataIso(it)) }
                        mostrarDialogo = false
                    }
                ) {
                    Text(text = "Confirmar", color = Ciano, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogo = false }) {
                    Text(text = "Cancelar", color = CinzaTexto)
                }
            }
        ) {
            DatePicker(state = estado)
        }
    }
}

/** Converte "AAAA-MM-DD" para milissegundos UTC (meia-noite), formato do DatePicker. */
private fun dataIsoParaMillis(valor: String): Long? {
    val partes = valor.split("-")
    if (partes.size != 3) return null
    val ano = partes[0].toIntOrNull() ?: return null
    val mes = partes[1].toIntOrNull() ?: return null
    val dia = partes[2].toIntOrNull() ?: return null
    return diasDesdeEpoch(ano, mes, dia) * 86_400_000L
}

/** Converte os milissegundos UTC do DatePicker para "AAAA-MM-DD". */
private fun millisParaDataIso(millis: Long): String {
    var dias = millis / 86_400_000L
    dias += 719_468
    val era = if (dias >= 0) dias else dias - 146_096
    val doe = era / 146_097
    val aoe = dias - doe * 146_097
    val yoe = (aoe - aoe / 1460 + aoe / 36_524 - aoe / 146_096) / 365
    val anoBase = yoe + doe * 400
    val doy = aoe - 365 * yoe - yoe / 4 + yoe / 100
    val mp = (5 * doy + 2) / 153
    val dia = doy - (153 * mp + 2) / 5 + 1
    val mes = mp + if (mp < 10) 3 else -9
    val ano = anoBase + if (mes <= 2) 1 else 0
    return "${ano.toString().padStart(4, '0')}-${mes.toString().padStart(2, '0')}-${
        dia.toString().padStart(2, '0')
    }"
}

/** Converte a data ISO "AAAA-MM-DD" para o formato de exibicao "DD/MM/AAAA". */
private fun formatarDataBr(iso: String): String {
    val partes = iso.split("-")
    return if (partes.size == 3) "${partes[2]}/${partes[1]}/${partes[0]}" else iso
}

/** Dias desde 1970-01-01 (algoritmo civil_from_days de Howard Hinnant). */
private fun diasDesdeEpoch(ano: Int, mes: Int, dia: Int): Long {
    val y = if (mes <= 2) ano - 1 else ano
    val era = if (y >= 0) y else y - 399
    val yoe = era / 400
    val anoNaEra = y - yoe * 400
    val mp = if (mes > 2) mes - 3 else mes + 9
    val doy = (153 * mp + 2) / 5 + dia - 1
    val doe = anoNaEra * 365 + anoNaEra / 4 - anoNaEra / 100 + doy
    return (yoe * 146_097 + doe - 719_468).toLong()
}
