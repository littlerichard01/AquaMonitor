package projeto.integrador.sexto.ui.screens.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import projeto.integrador.sexto.data.dto.AlertaResponseDto
import projeto.integrador.sexto.data.dto.ConfiguracaoTemperaturaResponseDto
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.data.repository.AlertaRepositorioRemoto
import projeto.integrador.sexto.data.repository.AquarioRepositorioRemoto
import projeto.integrador.sexto.data.repository.ConfiguracaoTemperaturaRepositorioRemoto
import projeto.integrador.sexto.data.repository.LeituraTemperaturaRepositorioRemoto
import projeto.integrador.sexto.di.ProvedorDependencias
import kotlin.math.round
import kotlin.math.roundToInt

enum class TipoAlertaDashboard { ALERTA, ALIMENTACAO }

data class AquarioDashboard(
    val nome: String,
    val temperatura: String,
    val observacaoTemperatura: String,
    val foraDoIdeal: Boolean,
    val tipo: String,
    val volumeLitros: Int,
    val pontos: List<Float>
)

data class AlertaDashboard(
    val titulo: String,
    val detalhe: String,
    val tipo: TipoAlertaDashboard
)

class HomeViewModel(
    val nomeUsuario: String,
    private val aquarioRepositorio: AquarioRepositorioRemoto = ProvedorDependencias.aquarioRepositorio,
    private val leituraRepositorio: LeituraTemperaturaRepositorioRemoto = ProvedorDependencias.leituraTemperaturaRepositorio,
    private val configuracaoRepositorio: ConfiguracaoTemperaturaRepositorioRemoto = ProvedorDependencias.configuracaoTemperaturaRepositorio,
    private val alertaRepositorio: AlertaRepositorioRemoto = ProvedorDependencias.alertaRepositorio
) {

    data class UiState(
        val saudacao: String = "",
        val subtitulo: String = "",
        val aquarios: List<AquarioDashboard> = emptyList(),
        val alertas: List<AlertaDashboard> = emptyList(),
        val totalAquariosAtivos: Int = 0,
        val totalAlertasAtivos: Int = 0,
        val indiceSelecionado: Int = 0,
        val carregando: Boolean = false,
        val erro: String? = null
    )

    var uiState by mutableStateOf(UiState())
        private set

    private val scope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())

    init {
        carregarDados()
    }

    fun carregarDados() {
        if (uiState.carregando) return

        scope.launch {
            uiState = uiState.copy(carregando = true, erro = null)

            val aquarios = when (val resultado = aquarioRepositorio.listar()) {
                is ResultadoApi.Sucesso -> resultado.dados
                is ResultadoApi.Falha -> {
                    uiState = uiState.copy(carregando = false, erro = resultado.mensagem)
                    return@launch
                }
            }

            val leituras = when (val resultado = leituraRepositorio.listar()) {
                is ResultadoApi.Sucesso -> resultado.dados
                is ResultadoApi.Falha -> {
                    uiState = uiState.copy(carregando = false, erro = resultado.mensagem)
                    return@launch
                }
            }

            val configuracoes = when (val resultado = configuracaoRepositorio.listar()) {
                is ResultadoApi.Sucesso -> resultado.dados
                is ResultadoApi.Falha -> {
                    uiState = uiState.copy(carregando = false, erro = resultado.mensagem)
                    return@launch
                }
            }

            val alertas = when (val resultado = alertaRepositorio.listar()) {
                is ResultadoApi.Sucesso -> resultado.dados
                is ResultadoApi.Falha -> {
                    uiState = uiState.copy(carregando = false, erro = resultado.mensagem)
                    return@launch
                }
            }

            val leiturasPorAquario = leituras.groupBy { it.aquario.id }
            val configuracoesPorAquario = configuracoes.associateBy { it.aquario.id }
            val alertasAtivos = alertas
                .filter { it.ativo }
                .sortedByDescending { it.criadoEm }

            val aquariosUi = aquarios.map { aquario ->
                val leiturasDoAquario = leiturasPorAquario[aquario.id]
                    .orEmpty()
                    .sortedBy { it.dataHora }
                val ultimaLeitura = leiturasDoAquario.lastOrNull()?.temperatura
                val configuracao = configuracoesPorAquario[aquario.id]

                AquarioDashboard(
                    nome = aquario.nome,
                    temperatura = ultimaLeitura?.let { formatarTemperatura(it) } ?: "-",
                    observacaoTemperatura = descreverFaixa(ultimaLeitura, configuracao),
                    foraDoIdeal = estaForaDoIdeal(ultimaLeitura, configuracao),
                    tipo = descreverTipoAquario(aquario.tipo),
                    volumeLitros = (aquario.volumeLitros ?: 0.0).roundToInt(),
                    pontos = leiturasDoAquario.takeLast(9).map { temperaturaParaY(it.temperatura) }
                )
            }

            uiState = uiState.copy(
                saudacao = "Olá, $nomeUsuario!",
                subtitulo = "Acompanhe seus aquários e monitoramentos",
                aquarios = aquariosUi,
                alertas = alertasAtivos.take(3).map { mapearAlerta(it) },
                totalAquariosAtivos = aquarios.count { it.status.equals("ATIVO", ignoreCase = true) },
                totalAlertasAtivos = alertasAtivos.size,
                indiceSelecionado = uiState.indiceSelecionado.coerceIn(0, maxOf(0, aquariosUi.size - 1)),
                carregando = false,
                erro = null
            )
        }
    }

    fun aquarioAnterior() {
        selecionarAquario(uiState.indiceSelecionado - 1)
    }

    fun proximoAquario() {
        selecionarAquario(uiState.indiceSelecionado + 1)
    }

    fun selecionarAquario(indice: Int) {
        val total = uiState.aquarios.size
        if (total == 0) return

        val normalizado = ((indice % total) + total) % total
        uiState = uiState.copy(indiceSelecionado = normalizado)
    }

    fun onCleared() {
        scope.cancel()
    }
}

// ---------------------------------------------------------------------------
// Mapeamento DTO -> modelos do dashboard
// ---------------------------------------------------------------------------

private fun mapearAlerta(dto: AlertaResponseDto): AlertaDashboard {
    return if (dto.tipo.equals("ALIMENTACAO", ignoreCase = true)) {
        AlertaDashboard(
            titulo = "Horário de alimentação",
            detalhe = "Alimente os peixes · ${dto.aquario.nome}",
            tipo = TipoAlertaDashboard.ALIMENTACAO
        )
    } else {
        AlertaDashboard(
            titulo = "Alerta: temperatura fora do ideal",
            detalhe = "Severidade ${rotuloSeveridade(dto.severidade)} · ${dto.aquario.nome}",
            tipo = TipoAlertaDashboard.ALERTA
        )
    }
}

private fun rotuloSeveridade(severidade: String): String = when (severidade.uppercase()) {
    "ALTA" -> "alta"
    "MEDIA" -> "média"
    "BAIXA" -> "baixa"
    else -> severidade.lowercase()
}

private fun descreverTipoAquario(tipo: String): String = when (tipo.uppercase()) {
    "AGUA_SALGADA" -> "Água Salgada"
    "AGUA_DOCE" -> "Água Doce"
    else -> tipo
}

private fun descreverFaixa(
    temperatura: Double?,
    configuracao: ConfiguracaoTemperaturaResponseDto?
): String {
    if (temperatura == null) return "Sem leituras registradas"
    if (configuracao == null) return "Sem faixa ideal configurada"

    val faixa = "${formatarNumero(configuracao.temperaturaMinima)}-${formatarNumero(configuracao.temperaturaMaxima)}°C"
    return when {
        temperatura < configuracao.temperaturaMinima -> "Abaixo do ideal ($faixa)"
        temperatura > configuracao.temperaturaMaxima -> "Acima do ideal ($faixa)"
        else -> "Dentro do ideal ($faixa)"
    }
}

private fun estaForaDoIdeal(
    temperatura: Double?,
    configuracao: ConfiguracaoTemperaturaResponseDto?
): Boolean {
    if (temperatura == null || configuracao == null) return false
    return temperatura < configuracao.temperaturaMinima || temperatura > configuracao.temperaturaMaxima
}

// Converte a temperatura na coordenada Y do grafico (viewBox 1200x218),
// em que 27 °C corresponde a y=79 e 25 °C a y=147.
private fun temperaturaParaY(temperatura: Double): Float {
    return (997.0 - 34.0 * temperatura).toFloat()
}

private fun formatarTemperatura(valor: Double): String {
    return "${formatarNumero(valor)} °C"
}

private fun formatarNumero(valor: Double): String {
    val decimos = round(valor * 10).toLong()
    val inteiro = decimos / 10
    val decimal = decimos - inteiro * 10
    return "$inteiro.$decimal"
}
