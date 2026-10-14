package projeto.integrador.sexto.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import projeto.integrador.sexto.data.BASE_URL_BACKEND
import projeto.integrador.sexto.data.dto.AquarioRequestDto
import projeto.integrador.sexto.data.dto.AquarioResponseDto
import projeto.integrador.sexto.data.dto.LojaLoginRequestDto
import projeto.integrador.sexto.data.dto.LojaRequestDto
import projeto.integrador.sexto.data.dto.LojaResponseDto
import projeto.integrador.sexto.data.dto.LoginResponseDto
import projeto.integrador.sexto.data.dto.EspecieRequestDto
import projeto.integrador.sexto.data.dto.EspecieResponseDto
import projeto.integrador.sexto.data.dto.DispositivoIoTRequestDto
import projeto.integrador.sexto.data.dto.DispositivoIoTResponseDto

class AquaMonitorApi {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        prettyPrint = false
    }

    val client: HttpClient = HttpClient {
        install(ContentNegotiation) {
            json(json)
        }
        defaultRequest {
            url(BASE_URL_BACKEND)
        }
    }

    suspend fun login(email: String, senha: String): ResultadoApi<LoginResponseDto> {
        return executarChamadaPost(
            caminho = "/api/auth/signin",
            corpo = LojaLoginRequestDto(email = email.trim().lowercase(), senha = senha)
        )
    }

    suspend fun cadastrarLoja(
        nome: String,
        email: String,
        senha: String
    ): ResultadoApi<LojaResponseDto> {
        return executarChamadaPost(
            caminho = "/api/auth/signup",
            corpo = LojaRequestDto(
                nome = nome.trim(),
                email = email.trim().lowercase(),
                senha = senha
            )
        )
    }

    suspend fun criarAquario(
        request: AquarioRequestDto
    ): ResultadoApi<AquarioResponseDto> {
        return executarChamadaPost(
            caminho = "/api/aquarios",
            corpo = request
        )
    }

    suspend fun criarEspecie(
        request: EspecieRequestDto
    ): ResultadoApi<EspecieResponseDto> {
        return executarChamadaPost(
            caminho = "/api/especies",
            corpo = request
        )
    }

    suspend fun criarDispositivoIoT(
        request: DispositivoIoTRequestDto
    ): ResultadoApi<DispositivoIoTResponseDto> {
        return executarChamadaPost(
            caminho = "/api/dispositivos-iot",
            corpo = request
        )
    }

    private suspend inline fun <reified T : Any> executarChamadaPost(
        caminho: String,
        corpo: Any
    ): ResultadoApi<T> {
        return try {
            val response: HttpResponse = client.post(caminho) {
                contentType(ContentType.Application.Json)
                setBody(corpo)
            }
            when (response.status) {
                HttpStatusCode.OK,
                HttpStatusCode.Created -> ResultadoApi.Sucesso(response.body<T>())
                HttpStatusCode.BadRequest -> {
                    val mensagem = extrairMensagemErro(response)
                        ?: "Dados invalidos. Verifique os campos e tente novamente."
                    ResultadoApi.Falha(codigo = 400, mensagem = mensagem)
                }
                HttpStatusCode.Unauthorized -> {
                    val mensagem = extrairMensagemErro(response)
                        ?: "Email ou senha incorretos, ou conta inativa."
                    ResultadoApi.Falha(codigo = 401, mensagem = mensagem)
                }
                HttpStatusCode.NotFound -> ResultadoApi.Falha(
                    codigo = 404,
                    mensagem = "Recurso nao encontrado no servidor."
                )
                HttpStatusCode.InternalServerError -> ResultadoApi.Falha(
                    codigo = 500,
                    mensagem = "Erro interno no servidor. Tente novamente mais tarde."
                )
                else -> ResultadoApi.Falha(
                    codigo = response.status.value,
                    mensagem = "Falha na requisicao (codigo ${response.status.value})."
                )
            }
        } catch (ex: Exception) {
            val mensagem = when {
                ex.message?.contains("Connection refused", ignoreCase = true) == true ->
                    "Nao foi possivel conectar ao servidor. Verifique se o backend esta rodando na porta 8081."
                else -> "Falha de comunicacao: ${ex.message ?: "erro desconhecido"}"
            }
            ResultadoApi.Falha(codigo = 0, mensagem = mensagem)
        }
    }

    private suspend fun extrairMensagemErro(response: HttpResponse): String? {
        return runCatching {
            val texto = response.body<String>()
            if (texto.isBlank()) return null
            val possivelJson = runCatching { json.parseToJsonElement(texto) }.getOrNull()
                ?: return texto.take(250)
            val obj = possivelJson.jsonObject

            fun extrairTexto(chave: String): String? {
                val elemento = obj[chave] as? JsonPrimitive ?: return null
                return if (elemento.isString) elemento.content else elemento.toString()
            }

            extrairTexto("mensagem")
                ?: extrairTexto("message")
                ?: extrairTexto("error")
                ?: extrairTexto("erro")
                ?: texto.take(250)
        }.getOrNull()
    }
}

sealed interface ResultadoApi<out T> {
    data class Sucesso<T>(val dados: T) : ResultadoApi<T>
    data class Falha(val codigo: Int, val mensagem: String) : ResultadoApi<Nothing>
}
