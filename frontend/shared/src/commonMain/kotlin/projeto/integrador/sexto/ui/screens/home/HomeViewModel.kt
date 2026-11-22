package projeto.integrador.sexto.ui.screens.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import projeto.integrador.sexto.data.dto.AlertaResponseDto
import projeto.integrador.sexto.data.dto.ConfiguracaoTemperaturaResponseDto
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.data.repository.AlertaRepositorioRemoto
import projeto.integrador.sexto.data.repository.AquarioRepositorioRemoto
import projeto.integrador.sexto.data.repository.ConfiguracaoTemperaturaRepositorioRemoto
import projeto.integrador.sexto.data.repository.DispositivoIoTRepositorioRemoto
import projeto.integrador.sexto.data.repository.LeituraTemperaturaRepositorioRemoto
import projeto.integrador.sexto.di.ProvedorDependencias
import kotlin.math.round
import kotlin.math.roundToInt

/** Intervalo entre as atualizacoes automaticas do dashboard. */
private const val INTERVALO_ATUALIZACAO_MS = 5 * 60 * 1000L

/** Faixa usada quando o aquario nao tem configuracao de temperatura. */
private const val TEMPERATURA_PADRAO_MINIMA = 25.0
private const val TEMPERATURA_PADRAO_MAXIMA = 27.0

/** Limites verticais da area util do grafico (viewBox 1200x218). */
private const val PLOT_TOPO_Y = 40.0
private const val PLOT_BASE_Y = 170.0

enum class TipoAlertaDashboard { ALERTA, ALIMENTACAO }

/**
 * Faixa ideal do grafico, montada a partir da configuracao de temperatura do
 * aquario selecionado, ja convertida para as coordenadas do grafico.
 */
data class FaixaIdealDashboard(
    val texto: String,
    val rotuloTopo: String,
    val rotuloBase: String,
    val yTopo: Float,
    val yBase: Float
)

/** Ponto do grafico: posicao vertical, leitura e o horario real da medicao. */
data class PontoTemperaturaDashboard(
    val y: Float,
    val temperatura: String,
    val hora: String
)

/** Marcador do eixo vertical: valor em °C e a posicao correspondente no grafico. */
data class MarcadorEscalaDashboard(
    val texto: String,
    val y: Float
)

data class AquarioDashboard(
    val nome: String,
    val temperatura: String,
    val observacaoTemperatura: String,
    val foraDoIdeal: Boolean,
    val ativo: Boolean,
    val possuiDispositivo: Boolean,
    val monitorado: Boolean,
    val tipo: String,
    val volumeLitros: Int,
    val pontos: List<PontoTemperaturaDashboard>,
    val escala: List<MarcadorEscalaDashboard>,
    val faixaIdeal: FaixaIdealDashboard?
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
    private val alertaRepositorio: AlertaRepositorioRemoto = ProvedorDependencias.alertaRepositorio,
    private val dispositivoRepositorio: DispositivoIoTRepositorioRemoto = ProvedorDependencias.dispositivoIoTRepositorio
) {

    data class UiState(
        val saudacao: String = "",
        val subtitulo: String = "",
        val aquarios: List<AquarioDashboard> = emptyList(),
        val alertas: List<AlertaDashboard> = emptyList(),
        val totalAquariosAtivos: Int = 0,
        val totalMonitorados: Int = 0,
        val totalAlertasAtivos: Int = 0,
        val indiceSelecionado: Int = 0,
        val carregando: Boolean = false,
        val erro: String? = null
    ) {
        /**
         * Aquarios com dispositivo IoT associado. Alimentam o carrossel, o
         * grafico e o bloco de temperatura atual; os sem dispositivo aparecem
         * apenas em "Meus Aquarios".
         */
        val aquariosMonitorados: List<AquarioDashboard>
            get() = aquarios.filter { it.possuiDispositivo }

        /**
         * Ha aquarios cadastrados, porem nenhum possui dispositivo IoT
         * associado. Nesse caso o dashboard exibe apenas os blocos de
         * aquarios ativos, alertas pendentes, meus aquarios e ultimos alertas.
         */
        val semAquarioMonitorado: Boolean
            get() = aquarios.isNotEmpty() && aquariosMonitorados.isEmpty()
    }

    var uiState by mutableStateOf(UiState())
        private set

    private val scope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())
    private var jobCarregamento: Job? = null

    init {
        carregarDados()
        iniciarAtualizacaoPeriodica()
    }

    /**
     * Recarrega tudo do backend. Em [exibirLoading] falso (atualizacao
     * periodica) os dados antigos continuam na tela e uma falha nao troca o
     * dashboard por uma tela de erro.
     */
    fun carregarDados(exibirLoading: Boolean = true) {
        if (jobCarregamento?.isActive == true) return

        jobCarregamento = scope.launch {
            if (exibirLoading) {
                uiState = uiState.copy(carregando = true, erro = null)
            }

            val aquarios = when (val resultado = aquarioRepositorio.listar()) {
                is ResultadoApi.Sucesso -> resultado.dados
                is ResultadoApi.Falha -> {
                    if (exibirLoading) uiState = uiState.copy(carregando = false, erro = resultado.mensagem)
                    return@launch
                }
            }

            val leituras = when (val resultado = leituraRepositorio.listar()) {
                is ResultadoApi.Sucesso -> resultado.dados
                is ResultadoApi.Falha -> {
                    if (exibirLoading) uiState = uiState.copy(carregando = false, erro = resultado.mensagem)
                    return@launch
                }
            }

            val configuracoes = when (val resultado = configuracaoRepositorio.listar()) {
                is ResultadoApi.Sucesso -> resultado.dados
                is ResultadoApi.Falha -> {
                    if (exibirLoading) uiState = uiState.copy(carregando = false, erro = resultado.mensagem)
                    return@launch
                }
            }

            val alertas = when (val resultado = alertaRepositorio.listar()) {
                is ResultadoApi.Sucesso -> resultado.dados
                is ResultadoApi.Falha -> {
                    if (exibirLoading) uiState = uiState.copy(carregando = false, erro = resultado.mensagem)
                    return@launch
                }
            }

            val dispositivos = when (val resultado = dispositivoRepositorio.listar()) {
                is ResultadoApi.Sucesso -> resultado.dados
                is ResultadoApi.Falha -> {
                    if (exibirLoading) uiState = uiState.copy(carregando = false, erro = resultado.mensagem)
                    return@launch
                }
            }

            val leiturasPorAquario = leituras.groupBy { it.aquario.id }
            val configuracoesPorAquario = configuracoes.associateBy { it.aquario.id }
            val dispositivosPorAquario = dispositivos
                .mapNotNull { dispositivo -> dispositivo.aquario?.id?.let { it to dispositivo } }
                .groupBy({ it.first }, { it.second })
            val alertasAtivos = alertas
                .filter { it.ativo }
                .sortedByDescending { it.criadoEm }

            val aquariosUi = aquarios.map { aquario ->
                val leiturasDoAquario = leiturasPorAquario[aquario.id]
                    .orEmpty()
                    .sortedBy { it.dataHora }
                val ultimaLeitura = leiturasDoAquario.lastOrNull()?.temperatura
                val configuracao = configuracoesPorAquario[aquario.id]

                val dispositivosDoAquario = dispositivosPorAquario[aquario.id].orEmpty()
                val possuiDispositivo = dispositivosDoAquario.isNotEmpty()
                val monitorado = dispositivosDoAquario.any { it.status.equals("ONLINE", ignoreCase = true) }

                // A escala e simetrica em torno do meio da faixa: passo = metade
                // da amplitude. base = min-passo, topo = max+passo, deixando as 5
                // marcacoes (base, min, meio, max, topo) igualmente espacadas.
                val temperaturaMinima = configuracao?.temperaturaMinima ?: TEMPERATURA_PADRAO_MINIMA
                val temperaturaMaxima = configuracao?.temperaturaMaxima ?: TEMPERATURA_PADRAO_MAXIMA
                val passo = ((temperaturaMaxima - temperaturaMinima) / 2.0).takeIf { it > 0.0 } ?: 1.0
                val escalaBase = temperaturaMinima - passo
                val escalaTopo = temperaturaMaxima + passo

                AquarioDashboard(
                    nome = aquario.nome,
                    temperatura = if (monitorado) {
                        ultimaLeitura?.let { formatarTemperatura(it) } ?: "-"
                    } else {
                        "N/A"
                    },
                    observacaoTemperatura = when {
                        !possuiDispositivo -> "Sem dispositivo IoT"
                        !monitorado -> "Dispositivo offline"
                        else -> descreverFaixa(ultimaLeitura, configuracao)
                    },
                    foraDoIdeal = monitorado && estaForaDoIdeal(ultimaLeitura, configuracao),
                    ativo = aquario.status.equals("ATIVO", ignoreCase = true),
                    possuiDispositivo = possuiDispositivo,
                    monitorado = monitorado,
                    tipo = descreverTipoAquario(aquario.tipo),
                    volumeLitros = (aquario.volumeLitros ?: 0.0).roundToInt(),
                    pontos = leiturasDoAquario.takeLast(9).map { leitura ->
                        PontoTemperaturaDashboard(
                            y = temperaturaParaY(leitura.temperatura, escalaBase, escalaTopo),
                            temperatura = formatarTemperatura(leitura.temperatura),
                            hora = formatarHora(leitura.dataHora)
                        )
                    },
                    escala = gerarEscala(escalaBase, escalaTopo).map { valor ->
                        MarcadorEscalaDashboard(
                            texto = "${formatarNumero(valor)}°C",
                            y = temperaturaParaY(valor, escalaBase, escalaTopo)
                        )
                    },
                    faixaIdeal = configuracao?.let { montarFaixaIdeal(it, escalaBase, escalaTopo) }
                )
            }

            uiState = uiState.copy(
                saudacao = "Olá, $nomeUsuario!",
                subtitulo = "Acompanhe seus aquários e monitoramentos",
                aquarios = aquariosUi,
                alertas = alertasAtivos.take(3).map { mapearAlerta(it) },
                totalAquariosAtivos = aquarios.count { it.status.equals("ATIVO", ignoreCase = true) },
                totalMonitorados = aquariosUi.count { it.monitorado },
                totalAlertasAtivos = alertasAtivos.size,
                indiceSelecionado = uiState.indiceSelecionado.coerceIn(
                    0,
                    maxOf(0, aquariosUi.count { it.possuiDispositivo } - 1)
                ),
                carregando = false,
                erro = null
            )
        }
    }

    private fun iniciarAtualizacaoPeriodica() {
        scope.launch {
            while (isActive) {
                delay(INTERVALO_ATUALIZACAO_MS)
                carregarDados(exibirLoading = false)
            }
        }
    }

    fun aquarioAnterior() {
        selecionarAquario(uiState.indiceSelecionado - 1)
    }

    fun proximoAquario() {
        selecionarAquario(uiState.indiceSelecionado + 1)
    }

    fun selecionarAquario(indice: Int) {
        val total = uiState.aquariosMonitorados.size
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

private fun montarFaixaIdeal(
    configuracao: ConfiguracaoTemperaturaResponseDto,
    escalaBase: Double,
    escalaTopo: Double
): FaixaIdealDashboard {
    val minima = configuracao.temperaturaMinima
    val maxima = configuracao.temperaturaMaxima
    val faixa = "${formatarNumero(minima)}-${formatarNumero(maxima)}°C"

    return FaixaIdealDashboard(
        texto = "Faixa Ideal ($faixa)",
        rotuloTopo = "${formatarNumero(maxima)}°C",
        rotuloBase = "${formatarNumero(minima)}°C",
        yTopo = temperaturaParaY(maxima, escalaBase, escalaTopo),
        yBase = temperaturaParaY(minima, escalaBase, escalaTopo)
    )
}

// Converte a temperatura na coordenada Y do grafico (viewBox 1200x218). A
// escala segue a configuracao do aquario: [escalaBase, escalaTopo] ocupa a area
// util [PLOT_TOPO_Y, PLOT_BASE_Y]. Leituras fora da escala ficam presas aos
// limites para nunca ultrapassarem o bloco.
private fun temperaturaParaY(
    temperatura: Double,
    escalaBase: Double,
    escalaTopo: Double
): Float {
    val amplitude = (escalaTopo - escalaBase).takeIf { it > 0.0 } ?: 1.0
    val proporcao = (escalaTopo - temperatura) / amplitude
    val y = PLOT_TOPO_Y + proporcao * (PLOT_BASE_Y - PLOT_TOPO_Y)
    return y.coerceIn(PLOT_TOPO_Y, PLOT_BASE_Y).toFloat()
}

// Extrai apenas o horario (HH:mm) de uma data/hora ISO-8601.
private fun formatarHora(dataHora: String): String {
    val separador = dataHora.indexOf('T').takeIf { it >= 0 } ?: dataHora.indexOf(' ')
    if (separador < 0) return dataHora
    return dataHora.substring(separador + 1).take(5)
}

// Marcadores neutros do eixo vertical: os limites da escala (base e topo, um
// passo fora dos limites da faixa ideal) e o ponto medio entre eles. Os dois
// limites da faixa ideal (min e max) sao desenhados em verde, por cima,
// resultando em 5 marcacoes igualmente espacadas.
private fun gerarEscala(base: Double, topo: Double): List<Double> {
    if (topo - base <= 0.0) return emptyList()
    return listOf(base, (base + topo) / 2.0, topo)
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
