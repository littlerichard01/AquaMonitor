package projeto.integrador.sexto.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import projeto.integrador.sexto.di.ProvedorDependencias
import projeto.integrador.sexto.ui.screens.alerta.AlertaFormularioTela
import projeto.integrador.sexto.ui.screens.aquario.AquarioFormularioTela
import projeto.integrador.sexto.ui.screens.aquario.MeusAquariosTela
import projeto.integrador.sexto.ui.screens.cadastro.CadastroTela
import projeto.integrador.sexto.ui.screens.comprador.CompradorFormularioTela
import projeto.integrador.sexto.ui.screens.configuracaotemperatura.ConfiguracaoTemperaturaFormularioTela
import projeto.integrador.sexto.ui.screens.dispositivoiot.DispositivoIoTFormularioTela
import projeto.integrador.sexto.ui.screens.especie.EspecieFormularioTela
import projeto.integrador.sexto.ui.screens.especime.EspecimeFormularioTela
import projeto.integrador.sexto.ui.screens.home.HomeTela
import projeto.integrador.sexto.ui.screens.leituratemperatura.LeituraTemperaturaFormularioTela
import projeto.integrador.sexto.ui.screens.login.LoginTela
import projeto.integrador.sexto.ui.screens.loja.ConfiguracoesUsuarioTela
import projeto.integrador.sexto.ui.screens.loja.LojaFormularioTela
import projeto.integrador.sexto.ui.screens.programacaoAlimentacao.ProgramacaoAlimentacaoFormularioTela
import projeto.integrador.sexto.ui.screens.venda.VendaFormularioTela

class AppNavController {

    val pilha: NavBackStack<RotaApp> = NavBackStack<RotaApp>(RotaApp.Login())

    fun navegarPara(rota: RotaApp) {
        pilha.add(rota)
    }

    fun voltar(): Boolean {
        return if (pilha.size > 1) {
            pilha.removeLast()
            true
        } else {
            false
        }
    }

    fun navegarELimpar(rota: RotaApp) {
        pilha.clear()
        pilha.add(rota)
    }
}

@Composable
fun AppNavHost(navController: AppNavController) {
    NavDisplay(
        backStack = navController.pilha,
        entryProvider = entryProvider<NavKey> {

            entry<RotaApp.Login> {
                LoginTela(
                    aoLogarComSucesso = { nomeUsuario: String ->
                        navController.navegarELimpar(RotaApp.Home(nomeUsuario))
                    },
                    aoNavegarParaCadastro = {
                        navController.navegarPara(RotaApp.Cadastro)
                    }
                )
            }

            entry<RotaApp.Cadastro> {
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

            entry<RotaApp.Home> { rota ->
                HomeTela(
                    nomeUsuario = rota.nomeUsuario,
                    aoSair = {
                        ProvedorDependencias.authStore.limparSessao()
                        navController.navegarELimpar(RotaApp.Login())
                    },
                    aoSelecionarEntidade = { entidade ->
                        when (entidade) {
                            "Configuracoes de Temperatura" ->
                                navController.navegarPara(ConfiguracaoTemperaturaRotas.formulario)
                            "Leituras de Temperatura" ->
                                navController.navegarPara(LeituraTemperaturaRotas.formulario)
                            "Cadastrar Loja" ->
                                navController.navegarPara(LojaRotas.formulario)
                            "Configuracoes do Usuario" ->
                                navController.navegarPara(LojaRotas.configuracoes)
                            "Aquarios" ->
                                navController.navegarPara(AquarioRotas.meusAquarios)
                            "Compradores" ->
                                navController.navegarPara(CompradorRotas.formulario)
                            "Programacoes de Alimentacao" ->
                                navController.navegarPara(ProgramacaoAlimentacaoRotas.formulario)
                            "Vendas" ->
                                navController.navegarPara(VendaRotas.formulario)
                            "Especies" ->
                                navController.navegarPara(EspecieRotas.formulario)
                            "Dispositivos IoT" ->
                                navController.navegarPara(DispositivoIoTRotas.formulario)
                            "Especimes" ->
                                navController.navegarPara(EspecimeRotas.formulario)
                            "Alertas" ->
                                navController.navegarPara(AlertaRotas.formulario)
                        }
                    }
                )
            }

            entry<LojaRotas.formulario> {
                LojaFormularioTela(
                    aoVoltar = { navController.voltar() }
                )
            }

            entry<LojaRotas.configuracoes> {
                ConfiguracoesUsuarioTela(
                    aoVoltar = { navController.voltar() },
                    aoSair = {
                        navController.navegarELimpar(RotaApp.Login())
                    }
                )
            }

            entry<AquarioRotas.meusAquarios> {
                MeusAquariosTela(
                    aoVoltar = { navController.voltar() },
                    aoNovoAquario = { navController.navegarPara(AquarioRotas.formulario) }
                )
            }

            entry<AquarioRotas.formulario> {
                AquarioFormularioTela(
                    aoVoltar = { navController.voltar() }
                )
            }

            entry<ConfiguracaoTemperaturaRotas.formulario> {
                ConfiguracaoTemperaturaFormularioTela(
                    aoVoltar = { navController.voltar() }
                )
            }

            entry<EspecimeRotas.formulario> {
                EspecimeFormularioTela(
                    aoVoltar = { navController.voltar() }
                )
            }

            entry<EspecieRotas.formulario> {
                EspecieFormularioTela(
                    aoVoltar = { navController.voltar() }
                )
            }

            entry<LeituraTemperaturaRotas.formulario> {
                LeituraTemperaturaFormularioTela(
                    aoVoltar = { navController.voltar() }
                )
            }

            entry<CompradorRotas.formulario> {
                CompradorFormularioTela(
                    aoVoltar = { navController.voltar() }
                )
            }

            entry<ProgramacaoAlimentacaoRotas.formulario> {
                ProgramacaoAlimentacaoFormularioTela(
                    aoVoltar = { navController.voltar() }
                )
            }

            entry<VendaRotas.formulario> {
                VendaFormularioTela(
                    aoVoltar = { navController.voltar() }
                )
            }

            entry<DispositivoIoTRotas.formulario> {
                DispositivoIoTFormularioTela(
                    aoVoltar = { navController.voltar() }
                )
            }

            entry<AlertaRotas.formulario> {
                AlertaFormularioTela(
                    aoVoltar = { navController.voltar() }
                )
            }
        }
    )
}