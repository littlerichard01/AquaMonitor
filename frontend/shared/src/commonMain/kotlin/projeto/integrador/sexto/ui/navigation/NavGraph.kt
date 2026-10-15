package projeto.integrador.sexto.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import projeto.integrador.sexto.di.ProvedorDependencias
import projeto.integrador.sexto.ui.screens.aquario.AquarioFormularioTela
import projeto.integrador.sexto.ui.screens.cadastro.CadastroTela
import projeto.integrador.sexto.ui.screens.dispositivoiot.DispositivoIoTFormularioTela
import projeto.integrador.sexto.ui.screens.especie.EspecieFormularioTela
import projeto.integrador.sexto.ui.screens.home.HomeTela
import projeto.integrador.sexto.ui.screens.login.LoginTela
import projeto.integrador.sexto.ui.screens.loja.LojaFormularioTela
import projeto.integrador.sexto.ui.screens.configuracaotemperatura.ConfiguracaoTemperaturaFormularioTela
import projeto.integrador.sexto.ui.screens.leituratemperatura.LeituraTemperaturaFormularioTela
import projeto.integrador.sexto.ui.screens.comprador.CompradorFormularioTela
import projeto.integrador.sexto.ui.screens.programacaoAlimentacao.ProgramacaoAlimentacaoFormularioTela
import projeto.integrador.sexto.ui.screens.venda.VendaFormularioTela
import projeto.integrador.sexto.ui.screens.especime.EspecimeFormularioTela
import projeto.integrador.sexto.ui.screens.alerta.AlertaFormularioTela

class AppNavController {

    private val pilha: SnapshotStateList<RotaApp> = mutableStateListOf(RotaApp.Login())

    var rotaAtual: RotaApp by mutableStateOf(pilha.last())
        private set

    fun navegarPara(rota: RotaApp) {
        pilha.add(rota)
        rotaAtual = pilha.last()
    }

    fun voltar(): Boolean {
        return if (pilha.size > 1) {
            pilha.removeLast()
            rotaAtual = pilha.last()
            true
        } else {
            false
        }
    }

    fun navegarELimpar(rota: RotaApp) {
        pilha.clear()
        pilha.add(rota)
        rotaAtual = pilha.last()
    }

    fun voltarAte(rotaAlvo: RotaApp, inclusive: Boolean = false) {
        val indiceAlvo = pilha.indexOfLast { it::class == rotaAlvo::class }
        if (indiceAlvo >= 0) {
            val removerAte = if (inclusive) indiceAlvo else indiceAlvo + 1
            while (pilha.size > removerAte) pilha.removeLast()
            if (pilha.isEmpty()) pilha.add(rotaAlvo)
            rotaAtual = pilha.last()
        }
    }
}

@Composable
fun AppNavHost(navController: AppNavController) {
    when (val rota = navController.rotaAtual) {

        is RotaApp.Login -> {
            LoginTela(
                aoLogarComSucesso = { nomeUsuario: String ->
                    navController.navegarELimpar(RotaApp.Home(nomeUsuario))
                },
                aoNavegarParaCadastro = {
                    navController.navegarPara(RotaApp.Cadastro)
                }
            )
        }

        is RotaApp.Cadastro -> {
            CadastroTela(
                aoVoltarParaLogin = {
                    navController.voltar()
                },
                aoRegistrarComSucesso = { nomeUsuario: String ->
                    val mensagem = "Cadastro concluido, $nomeUsuario! Efetue login abaixo."
                    navController.navegarELimpar(RotaApp.Login(mensagemExito = mensagem))
                }
            )
        }

        is RotaApp.Home -> {
            HomeTela(
                nomeUsuario = rota.nomeUsuario,
                aoSair = {
                    ProvedorDependencias.authStore.limparSessao()
                    navController.navegarELimpar(RotaApp.Login())
                },
                aoSelecionarEntidade = { entidade ->
                    when (entidade) {
                        "Configuracoes de Temperatura" -> navController.navegarPara(RotaApp.FormularioConfiguracaoTemperatura)
                        "Leituras de Temperatura" -> navController.navegarPara(RotaApp.FormularioLeituraTemperatura)
                        "Cadastrar Loja" -> navController.navegarPara(RotaApp.FormularioLoja)
                        "Aquarios" -> navController.navegarPara(RotaApp.FormularioAquario)
                        "Compradores" -> navController.navegarPara(RotaApp.FormularioComprador)
                        "Programacoes de Alimentacao" ->
                            navController.navegarPara(RotaApp.FormularioProgramacaoAlimentacao)
                        "Vendas" -> navController.navegarPara(RotaApp.FormularioVenda)
                        "Especies" -> navController.navegarPara(RotaApp.FormularioEspecie)
                        "Dispositivos IoT" -> navController.navegarPara(RotaApp.FormularioDispositivoIoT)
                        "Especimes" -> navController.navegarPara(RotaApp.FormularioEspecime)
                        "Alertas" -> navController.navegarPara(RotaApp.FormularioAlerta)
                    }
                }
            )
        }

        is RotaApp.FormularioLoja -> {
            LojaFormularioTela(
                aoVoltar = { navController.voltar() }
            )
        }

        is RotaApp.FormularioAquario -> {
            AquarioFormularioTela(
                aoVoltar = { navController.voltar() }
            )
        }

        is RotaApp.FormularioConfiguracaoTemperatura -> {
            ConfiguracaoTemperaturaFormularioTela(
                aoVoltar = { navController.voltar() }
            )
        }

        is RotaApp.FormularioEspecime -> {
            EspecimeFormularioTela(
                aoVoltar = { navController.voltar() }
            )
        }

        is RotaApp.FormularioEspecie -> {
            EspecieFormularioTela(
                aoVoltar = { navController.voltar() }
            )
        }

        is RotaApp.FormularioLeituraTemperatura -> {
            LeituraTemperaturaFormularioTela(
                aoVoltar = { navController.voltar() }
            )
        }

        is RotaApp.FormularioComprador -> {
            CompradorFormularioTela(
                aoVoltar = { navController.voltar() }
            )
        }

        is RotaApp.FormularioProgramacaoAlimentacao -> {
            ProgramacaoAlimentacaoFormularioTela(
                aoVoltar = { navController.voltar() }
            )
        }

        is RotaApp.FormularioVenda -> {
            VendaFormularioTela(
                aoVoltar = { navController.voltar() }
            )
        }

        is RotaApp.FormularioDispositivoIoT -> {
            DispositivoIoTFormularioTela(
                aoVoltar = { navController.voltar() }
            )
        }

        is RotaApp.FormularioAlerta -> {
            AlertaFormularioTela(
                aoVoltar = { navController.voltar() }
            )
        }
    }
}