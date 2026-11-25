package projeto.integrador.sexto.ui.screens.dispositivoiot

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import projeto.integrador.sexto.data.dto.AquarioResponseDto
import projeto.integrador.sexto.data.dto.DispositivoIoTRequestDto
import projeto.integrador.sexto.data.dto.DispositivoIoTResponseDto
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.data.repository.AquarioRepositorioRemoto
import projeto.integrador.sexto.data.repository.DispositivoIoTRepositorioRemoto
import projeto.integrador.sexto.di.ProvedorDependencias

class DispositivoIoTFormularioViewModel(
    private val repositorio: DispositivoIoTRepositorioRemoto = ProvedorDependencias.dispositivoIoTRepositorio,
    private val aquarioRepositorio: AquarioRepositorioRemoto = ProvedorDependencias.aquarioRepositorio
) {

    data class UiState(
        val lista: List<DispositivoIoTResponseDto> = emptyList(),
        val aquarios: List<AquarioResponseDto> = emptyList(),
        val busca: String = "",
        val idEmEdicao: Long? = null,
        val nome: String = "",
        val identificacao: String = "",
        val mqttTopic: String = "",
        val status: String = "OFFLINE",
        val aquarioId: Long? = null,
        val carregando: Boolean = false,
        val erroNome: String? = null,
        val erroIdentificacao: String? = null,
        val erroMqttTopic: String? = null,
        val erroStatus: String? = null,
        val erroAquario: String? = null,
        val erroGeral: String? = null,
        val mensagemSucesso: String? = null
    ) {
        val listaFiltrada: List<DispositivoIoTResponseDto>
            get() = if (busca.isBlank()) lista else {
                val termo = busca.trim()
                lista.filter { dispositivo ->
                    dispositivo.nome.contains(termo, ignoreCase = true) ||
                            dispositivo.identificacao.contains(termo, ignoreCase = true) ||
                            dispositivo.mqttTopic.contains(termo, ignoreCase = true) ||
                            dispositivo.status.contains(termo, ignoreCase = true) ||
                            dispositivo.aquario?.nome?.contains(termo, ignoreCase = true) == true
                }
            }
    }

    var uiState by mutableStateOf(UiState())
        private set

    private val scope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())

    fun aoMudarBusca(valor: String) {
        uiState = uiState.copy(busca = valor)
    }

    fun aoMudarNome(valor: String) {
        uiState = uiState.copy(nome = valor, erroNome = null, erroGeral = null, mensagemSucesso = null)
    }

    fun aoMudarIdentificacao(valor: String) {
        uiState = uiState.copy(identificacao = valor, erroIdentificacao = null, erroGeral = null, mensagemSucesso = null)
    }

    fun aoMudarMqttTopic(valor: String) {
        uiState = uiState.copy(mqttTopic = valor, erroMqttTopic = null, erroGeral = null, mensagemSucesso = null)
    }

    fun aoMudarStatus(valor: String) {
        uiState = uiState.copy(status = valor, erroStatus = null, erroGeral = null, mensagemSucesso = null)
    }

    fun aoMudarAquario(id: Long?) {
        uiState = uiState.copy(
            aquarioId = id,
            erroAquario = null,
            erroGeral = null,
            mensagemSucesso = null
        )
    }

    fun limparCampos() {
        uiState = uiState.copy(
            idEmEdicao = null,
            nome = "",
            identificacao = "",
            mqttTopic = "",
            status = "OFFLINE",
            aquarioId = null,
            erroNome = null,
            erroIdentificacao = null,
            erroMqttTopic = null,
            erroStatus = null,
            erroAquario = null,
            erroGeral = null,
            mensagemSucesso = null
        )
    }

    fun inicializar(idParaEditar: Long? = null) {
        if (uiState.carregando) return

        scope.launch {
            uiState = uiState.copy(carregando = true, erroGeral = null)
            var erroInicializacao: String? = null

            when (val resultado = aquarioRepositorio.listar()) {
                is ResultadoApi.Sucesso -> uiState = uiState.copy(aquarios = resultado.dados)
                is ResultadoApi.Falha -> erroInicializacao = resultado.mensagem
            }

            if (idParaEditar != null) {
                when (val resultado = repositorio.buscarPorId(idParaEditar)) {
                    is ResultadoApi.Sucesso -> preencherEdicao(resultado.dados)
                    is ResultadoApi.Falha -> erroInicializacao = resultado.mensagem
                }
            }

            uiState = uiState.copy(
                carregando = false,
                erroGeral = erroInicializacao
            )
        }
    }

    private fun preencherEdicao(item: DispositivoIoTResponseDto) {
        uiState = uiState.copy(
            idEmEdicao = item.id,
            nome = item.nome,
            identificacao = item.identificacao,
            mqttTopic = item.mqttTopic,
            status = item.status,
            aquarioId = item.aquario?.id,
            erroNome = null,
            erroIdentificacao = null,
            erroMqttTopic = null,
            erroStatus = null,
            erroAquario = null
        )
    }

    fun carregar() {
        if (uiState.carregando) return

        scope.launch {
            uiState = uiState.copy(carregando = true, erroGeral = null)

            when (val resultado = repositorio.listar()) {
                is ResultadoApi.Sucesso -> {
                    uiState = uiState.copy(
                        carregando = false,
                        lista = resultado.dados
                    )
                }

                is ResultadoApi.Falha -> {
                    uiState = uiState.copy(
                        carregando = false,
                        erroGeral = resultado.mensagem
                    )
                }
            }
        }
    }

    fun aoEditar(item: DispositivoIoTResponseDto) {
        uiState = uiState.copy(
            idEmEdicao = item.id,
            nome = item.nome,
            identificacao = item.identificacao,
            mqttTopic = item.mqttTopic,
            status = item.status,
            aquarioId = item.aquario?.id,
            erroNome = null,
            erroIdentificacao = null,
            erroMqttTopic = null,
            erroStatus = null,
            erroAquario = null,
            erroGeral = null,
            mensagemSucesso = null
        )
    }

    fun apagar(id: Long) {
        if (uiState.carregando) return

        scope.launch {
            uiState = uiState.copy(carregando = true, erroGeral = null, mensagemSucesso = null)

            when (val resultado = repositorio.apagar(id)) {
                is ResultadoApi.Sucesso -> {
                    uiState = uiState.copy(
                        carregando = false,
                        mensagemSucesso = "Dispositivo IoT removido com sucesso!"
                    )
                    carregar()
                }

                is ResultadoApi.Falha -> {
                    uiState = uiState.copy(
                        carregando = false,
                        erroGeral = resultado.mensagem
                    )
                }
            }
        }
    }

    fun gravar() {
        if (uiState.carregando) return

        val erros = mutableMapOf<String, String>()

        if (uiState.nome.isBlank()) {
            erros["nome"] = "Informe o nome do dispositivo."
        }

        if (uiState.identificacao.isBlank()) {
            erros["identificacao"] = "Informe a identificação do dispositivo."
        }

        if (uiState.mqttTopic.isBlank()) {
            erros["mqttTopic"] = "Informe o tópico MQTT do dispositivo."
        }

        if (uiState.aquarioId == null) {
            erros["aquario"] = "Selecione o aquário associado ao dispositivo."
        }

        if (erros.isNotEmpty()) {
            uiState = uiState.copy(
                erroNome = erros["nome"],
                erroIdentificacao = erros["identificacao"],
                erroMqttTopic = erros["mqttTopic"],
                erroAquario = erros["aquario"]
            )
            return
        }

        scope.launch {
            uiState = uiState.copy(
                carregando = true,
                erroGeral = null,
                mensagemSucesso = null,
                erroAquario = null
            )

            val request = DispositivoIoTRequestDto(
                nome = uiState.nome.trim(),
                identificacao = uiState.identificacao.trim(),
                mqttTopic = uiState.mqttTopic.trim(),
                status = uiState.status,
                aquarioId = uiState.aquarioId
            )

            val idAtual = uiState.idEmEdicao
            val resultado = if (idAtual == null) {
                repositorio.criar(request)
            } else {
                repositorio.atualizar(idAtual, request)
            }

            when (resultado) {
                is ResultadoApi.Sucesso -> {
                    limparCampos()
                    uiState = uiState.copy(
                        carregando = false,
                        mensagemSucesso = if (idAtual == null) {
                            "Dispositivo IoT cadastrado com sucesso!"
                        } else {
                            "Dispositivo IoT atualizado com sucesso!"
                        }
                    )
                    carregar()
                }

                is ResultadoApi.Falha -> {
                    uiState = uiState.copy(
                        carregando = false,
                        erroGeral = resultado.mensagem
                    )
                }
            }
        }
    }

    fun onCleared() {
        scope.cancel()
    }
}