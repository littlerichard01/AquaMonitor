package projeto.integrador.sexto.ui.screens.leituratemperatura

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import projeto.integrador.sexto.data.dto.AquarioResponseDto
import projeto.integrador.sexto.data.dto.DispositivoIoTResponseDto
import projeto.integrador.sexto.data.dto.LeituraTemperaturaRequestDto
import projeto.integrador.sexto.data.dto.LeituraTemperaturaResponseDto
import projeto.integrador.sexto.data.remote.ResultadoApi
import projeto.integrador.sexto.data.repository.AquarioRepositorioRemoto
import projeto.integrador.sexto.data.repository.DispositivoIoTRepositorioRemoto
import projeto.integrador.sexto.data.repository.LeituraTemperaturaRepositorioRemoto
import projeto.integrador.sexto.di.ProvedorDependencias

/** Rotulo exibido no dropdown de aquarios: "Nome (ID 2)". */
private fun rotuloAquario(aquario: AquarioResponseDto): String = "${aquario.nome} (ID ${aquario.id})"

/** Rotulo exibido no dropdown de dispositivos: "Nome (ID 4)". */
private fun rotuloDispositivo(dispositivo: DispositivoIoTResponseDto): String =
    "${dispositivo.nome} (ID ${dispositivo.id})"

class LeituraTemperaturaFormularioViewModel(
    private val repositorio: LeituraTemperaturaRepositorioRemoto = ProvedorDependencias.leituraTemperaturaRepositorio,
    private val aquarioRepositorio: AquarioRepositorioRemoto = ProvedorDependencias.aquarioRepositorio,
    private val dispositivoIoTRepositorio: DispositivoIoTRepositorioRemoto = ProvedorDependencias.dispositivoIoTRepositorio
) {

    data class UiState(
        val lista: List<LeituraTemperaturaResponseDto> = emptyList(),
        val idEmEdicao: Long? = null,
        val temperatura: String = "",
        val aquarioId: String = "",
        val dispositivoIoTId: String = "",
        val aquarios: List<AquarioResponseDto> = emptyList(),
        val dispositivos: List<DispositivoIoTResponseDto> = emptyList(),
        val carregando: Boolean = false,
        val erroTemperatura: String? = null,
        val erroAquarioId: String? = null,
        val erroDispositivoIoTId: String? = null,
        val erroGeral: String? = null,
        val mensagemSucesso: String? = null
    ) {
        /** Rotulos disponiveis no dropdown de aquarios. */
        val opcoesAquario: List<String>
            get() = aquarios.map(::rotuloAquario)

        /** Rotulos disponiveis no dropdown de dispositivos IoT. */
        val opcoesDispositivo: List<String>
            get() = dispositivos.map(::rotuloDispositivo)

        /** Rotulo correspondente ao aquario atualmente selecionado. */
        val rotuloAquarioSelecionado: String
            get() = aquarios.firstOrNull { it.id.toString() == aquarioId }?.let(::rotuloAquario)
                ?: if (aquarioId.isBlank()) "" else "ID $aquarioId"

        /** Rotulo correspondente ao dispositivo atualmente selecionado. */
        val rotuloDispositivoSelecionado: String
            get() = dispositivos.firstOrNull { it.id.toString() == dispositivoIoTId }?.let(::rotuloDispositivo)
                ?: if (dispositivoIoTId.isBlank()) "" else "ID $dispositivoIoTId"
    }

    var uiState by mutableStateOf(UiState())
        private set

    private val scope = CoroutineScope(Dispatchers.Main.immediate + SupervisorJob())

    init {
        carregarListas()
    }

    /** Carrega os aquarios e dispositivos IoT usados nos dropdowns de selecao. */
    fun carregarListas() {
        scope.launch {
            val resultadoAquarios = async { aquarioRepositorio.listar() }
            val resultadoDispositivos = async { dispositivoIoTRepositorio.listar() }

            val aquarios = when (val resultado = resultadoAquarios.await()) {
                is ResultadoApi.Sucesso -> resultado.dados
                is ResultadoApi.Falha -> uiState.aquarios
            }

            val dispositivos = when (val resultado = resultadoDispositivos.await()) {
                is ResultadoApi.Sucesso -> resultado.dados
                is ResultadoApi.Falha -> uiState.dispositivos
            }

            uiState = uiState.copy(aquarios = aquarios, dispositivos = dispositivos)
        }
    }

    fun aoMudarTemperatura(valor: String) {
        uiState = uiState.copy(temperatura = valor, erroTemperatura = null, erroGeral = null, mensagemSucesso = null)
    }

    fun aoSelecionarAquario(rotulo: String) {
        val id = uiState.aquarios.firstOrNull { rotuloAquario(it) == rotulo }?.id
        uiState = uiState.copy(
            aquarioId = id?.toString() ?: "",
            erroAquarioId = null,
            erroGeral = null,
            mensagemSucesso = null
        )
    }

    fun aoSelecionarDispositivoIoT(rotulo: String) {
        val id = uiState.dispositivos.firstOrNull { rotuloDispositivo(it) == rotulo }?.id
        uiState = uiState.copy(
            dispositivoIoTId = id?.toString() ?: "",
            erroDispositivoIoTId = null,
            erroGeral = null,
            mensagemSucesso = null
        )
    }

    fun limparCampos() {
        uiState = uiState.copy(
            idEmEdicao = null,
            temperatura = "",
            aquarioId = "",
            dispositivoIoTId = "",
            erroTemperatura = null,
            erroAquarioId = null,
            erroDispositivoIoTId = null,
            erroGeral = null,
            mensagemSucesso = null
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

    fun aoEditar(item: LeituraTemperaturaResponseDto) {
        uiState = uiState.copy(
            idEmEdicao = item.id,
            temperatura = item.temperatura.toString(),
            aquarioId = item.aquario.id.toString(),
            dispositivoIoTId = item.dispositivoIoT.id.toString(),
            erroTemperatura = null,
            erroAquarioId = null,
            erroDispositivoIoTId = null,
            erroGeral = null,
            mensagemSucesso = null
        )
    }

    /** Carrega uma leitura existente para edicao. */
    fun carregarPorId(id: Long) {
        if (id <= 0L || uiState.carregando) return
        if (uiState.idEmEdicao == id && uiState.erroGeral == null) return

        scope.launch {
            uiState = uiState.copy(carregando = true, erroGeral = null, mensagemSucesso = null)

            when (val resultado = repositorio.buscarPorId(id)) {
                is ResultadoApi.Sucesso -> {
                    aoEditar(resultado.dados)
                    uiState = uiState.copy(carregando = false)
                }

                is ResultadoApi.Falha -> {
                    uiState = uiState.copy(carregando = false, erroGeral = resultado.mensagem)
                }
            }
        }
    }

    fun apagar(id: Long) {
        if (uiState.carregando) return

        scope.launch {
            uiState = uiState.copy(carregando = true, erroGeral = null, mensagemSucesso = null)

            when (val resultado = repositorio.apagar(id)) {
                is ResultadoApi.Sucesso -> {
                    uiState = uiState.copy(
                        carregando = false,
                        mensagemSucesso = "Leitura de temperatura removida com sucesso!"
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

        val tempDouble = uiState.temperatura.replace(',', '.').toDoubleOrNull()
        if (tempDouble == null) {
            erros["temperatura"] = "Informe uma temperatura medida válida."
        }

        val aqIdLong = uiState.aquarioId.toLongOrNull()
        if (aqIdLong == null || aqIdLong <= 0) {
            erros["aquarioId"] = "Selecione um aquário."
        }

        val dispIdLong = uiState.dispositivoIoTId.toLongOrNull()
        if (dispIdLong == null || dispIdLong <= 0) {
            erros["dispositivoIoTId"] = "Selecione um dispositivo IoT."
        }

        if (erros.isNotEmpty()) {
            uiState = uiState.copy(
                erroTemperatura = erros["temperatura"],
                erroAquarioId = erros["aquarioId"],
                erroDispositivoIoTId = erros["dispositivoIoTId"]
            )
            return
        }

        scope.launch {
            uiState = uiState.copy(
                carregando = true,
                erroGeral = null,
                mensagemSucesso = null
            )

            val request = LeituraTemperaturaRequestDto(
                temperatura = tempDouble!!,
                aquarioId = aqIdLong!!,
                dispositivoIoTId = dispIdLong!!,
                dataHora = null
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
                            "Leitura de temperatura cadastrada com sucesso!"
                        } else {
                            "Leitura de temperatura atualizada com sucesso!"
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