
package projeto.integrador.sexto.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import projeto.integrador.sexto.di.ProvedorDependencias
import projeto.integrador.sexto.ui.screens.alerta.AlertaFormularioTela
import projeto.integrador.sexto.ui.screens.alerta.AlertasTela
import projeto.integrador.sexto.ui.screens.aquario.AquarioFormularioTela
import projeto.integrador.sexto.ui.screens.aquario.MeusAquariosTela
import projeto.integrador.sexto.ui.screens.cadastro.CadastroTela
import projeto.integrador.sexto.ui.screens.comprador.CompradorFormularioTela
import projeto.integrador.sexto.ui.screens.comprador.MeusClientesTela
import projeto.integrador.sexto.ui.screens.configuracaotemperatura.ConfiguracaoTemperaturaFormularioTela
import projeto.integrador.sexto.ui.screens.configuracaotemperatura.ConfiguracaoTemperaturaListagemTela
import projeto.integrador.sexto.ui.screens.dispositivoiot.DispositivoIoTFormularioTela
import projeto.integrador.sexto.ui.screens.dispositivoiot.DispositivosIoTTela
import projeto.integrador.sexto.ui.screens.especie.EspecieFormularioTela
import projeto.integrador.sexto.ui.screens.especie.MinhasEspeciesTela
import projeto.integrador.sexto.ui.screens.especime.EspecimeFormularioTela
import projeto.integrador.sexto.ui.screens.especime.MeusPeixesTela
import projeto.integrador.sexto.ui.screens.home.HomeTela
import projeto.integrador.sexto.ui.screens.leituratemperatura.LeituraTemperaturaFormularioTela
import projeto.integrador.sexto.ui.screens.login.LoginTela
import projeto.integrador.sexto.ui.screens.loja.ConfiguracoesUsuarioTela
import projeto.integrador.sexto.ui.screens.loja.LojaFormularioTela
import projeto.integrador.sexto.ui.screens.monitoramento.MonitoramentoTela
import projeto.integrador.sexto.ui.screens.programacaoAlimentacao.ProgramacaoAlimentacaoFormularioTela
import projeto.integrador.sexto.ui.screens.programacaoAlimentacao.MinhasProgramacoesAlimentacaoTela
import projeto.integrador.sexto.ui.screens.recuperacaoSenha.RecuperacaoSenhaTela
import projeto.integrador.sexto.ui.screens.venda.VendaFormularioTela
import projeto.integrador.sexto.ui.screens.venda.MinhasVendasTela

class AppNavController {

    val pilha: NavBackStack<RotaApp> =
        NavBackStack<RotaApp>(RotaApp.Login())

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

    /** Resolve o destino de um item da barra lateral. */
    fun abrirEntidade(entidade: String, nomeUsuario: String) {
        when (entidade) {
            "Dashboard" -> navegarELimpar(RotaApp.Home(nomeUsuario))
            "Configuracoes de Temperatura" -> navegarPara(ConfiguracaoTemperaturaRotas.listagem)
            "Leituras de Temperatura" -> navegarPara(MonitoramentoRotas.listagem)
            "Cadastrar Loja" -> navegarPara(LojaRotas.formulario)
            "Configuracoes do Usuario" -> navegarPara(LojaRotas.configuracoes)
            "Aquarios" -> navegarPara(AquarioRotas.meusAquarios)
            "Compradores" -> navegarPara(CompradorRotas.listagem)
            "Programacoes de Alimentacao" -> navegarPara(ProgramacaoAlimentacaoRotas.listagem)
            "Vendas" -> navegarPara(VendaRotas.listagem)
            "Especies" -> navegarPara(EspecieRotas.minhasEspecies)
            "Dispositivos IoT" -> navegarPara(DispositivoIoTRotas.listagem)
            "Especimes" -> navegarPara(EspecimeRotas.listagem)
            "Alertas" -> navegarPara(AlertaRotas.listagem)
        }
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
                    },
                    aoNavegarParaRecuperacaoSenha = {
                        navController.navegarPara(RotaApp.RecuperacaoSenha)
                    }
                )
            }

            entry<RotaApp.Cadastro> {
                CadastroTela(
                    aoVoltarParaLogin = {
                        navController.voltar()
                    },
                    aoRegistrarComSucesso = { nomeUsuario: String ->
                        val mensagem =
                            "Cadastro concluido, $nomeUsuario! Efetue login abaixo."
                        navController.navegarELimpar(
                            RotaApp.Login(mensagemExito = mensagem)
                        )
                    }
                )
            }

            entry<RotaApp.RecuperacaoSenha> {
                RecuperacaoSenhaTela(
                    aoVoltarParaLogin = {
                        navController.voltar()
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
                        navController.abrirEntidade(entidade, rota.nomeUsuario)
                    }
                )
            }

            entry<LojaRotas.formulario> {
                LojaFormularioTela(
                    aoVoltar = { navController.voltar() }
                )
            }

            entry<LojaRotas.configuracoes> {
                val nomeUsuario =
                    ProvedorDependencias.authStore.obterNomeLoja() ?: "Usuário"

                ConfiguracoesUsuarioTela(
                    nomeUsuario = nomeUsuario,
                    aoSair = {
                        ProvedorDependencias.authStore.limparSessao()
                        navController.navegarELimpar(RotaApp.Login())
                    },
                    aoSelecionarEntidade = { entidade ->
                        navController.abrirEntidade(entidade, nomeUsuario)
                    }
                )
            }

            entry<AquarioRotas.meusAquarios> {
                val nomeUsuario =
                    ProvedorDependencias.authStore.obterNomeLoja() ?: "Usuário"

                MeusAquariosTela(
                    nomeUsuario = nomeUsuario,
                    aoNovoAquario = {
                        navController.navegarPara(AquarioRotas.formulario)
                    },
                    aoSair = {
                        ProvedorDependencias.authStore.limparSessao()
                        navController.navegarELimpar(RotaApp.Login())
                    },
                    aoSelecionarEntidade = { entidade ->
                        navController.abrirEntidade(entidade, nomeUsuario)
                    },
                    aoEditarAquario = { id ->
                        navController.navegarPara(AquarioRotas.edicao(id))
                    }
                )
            }

            // Formulário de cadastro de aquário
            entry<AquarioRotas.formulario> {
                val nomeUsuario =
                    ProvedorDependencias.authStore.obterNomeLoja() ?: "Usuário"

                AquarioFormularioTela(
                    aoVoltar = { navController.voltar() },
                    nomeUsuario = nomeUsuario,
                    aoSair = {
                        ProvedorDependencias.authStore.limparSessao()
                        navController.navegarELimpar(RotaApp.Login())
                    },
                    aoSelecionarEntidade = { entidade ->
                        navController.abrirEntidade(entidade, nomeUsuario)
                    }
                )
            }

            // Formulário de edição de aquário
            entry<AquarioRotas.edicao> { rota ->
                val nomeUsuario =
                    ProvedorDependencias.authStore.obterNomeLoja() ?: "Usuário"

                AquarioFormularioTela(
                    aoVoltar = { navController.voltar() },
                    nomeUsuario = nomeUsuario,
                    aoSair = {
                        ProvedorDependencias.authStore.limparSessao()
                        navController.navegarELimpar(RotaApp.Login())
                    },
                    aoSelecionarEntidade = { entidade ->
                        navController.abrirEntidade(entidade, nomeUsuario)
                    },
                    idParaEditar = rota.id
                )
            }

            entry<MonitoramentoRotas.listagem> {
                val nomeUsuario =
                    ProvedorDependencias.authStore.obterNomeLoja() ?: "Usuário"

                MonitoramentoTela(
                    nomeUsuario = nomeUsuario,
                    aoSair = {
                        ProvedorDependencias.authStore.limparSessao()
                        navController.navegarELimpar(RotaApp.Login())
                    },
                    aoSelecionarEntidade = { entidade ->
                        navController.abrirEntidade(entidade, nomeUsuario)
                    },
                    aoNovaLeitura = {
                        navController.navegarPara(LeituraTemperaturaRotas.formulario)
                    },
                    aoEditarLeitura = { id ->
                        navController.navegarPara(LeituraTemperaturaRotas.edicao(id))
                    },
                    aoProgramarAlimentacao = {
                        navController.navegarPara(ProgramacaoAlimentacaoRotas.listagem)
                    }
                )
            }

            entry<ConfiguracaoTemperaturaRotas.listagem> {
                val nomeUsuario =
                    ProvedorDependencias.authStore.obterNomeLoja() ?: "Usuário"

                ConfiguracaoTemperaturaListagemTela(
                    nomeUsuario = nomeUsuario,
                    aoNovaConfiguracao = {
                        navController.navegarPara(
                            ConfiguracaoTemperaturaRotas.formulario
                        )
                    },
                    aoSair = {
                        ProvedorDependencias.authStore.limparSessao()
                        navController.navegarELimpar(RotaApp.Login())
                    },
                    aoSelecionarEntidade = { entidade ->
                        navController.abrirEntidade(entidade, nomeUsuario)
                    },
                    aoEditarConfiguracao = { config ->
                        navController.navegarPara(
                            ConfiguracaoTemperaturaRotas.edicao(config.id)
                        )
                    }
                )
            }

            entry<ConfiguracaoTemperaturaRotas.formulario> {
                val nomeUsuario = ProvedorDependencias.authStore.obterNomeLoja() ?: "Usuário"
                ConfiguracaoTemperaturaFormularioTela(
                    nomeUsuario = nomeUsuario,
                    aoVoltar = { navController.voltar() },
                    aoSair = {
                        ProvedorDependencias.authStore.limparSessao()
                        navController.navegarELimpar(RotaApp.Login())
                    },
                    aoSelecionarEntidade = { entidade ->
                        navController.abrirEntidade(entidade, nomeUsuario)
                    },
                    aoConcluir = { navController.voltar() }
                )
            }

            entry<ConfiguracaoTemperaturaRotas.edicao> { rota ->
                val nomeUsuario = ProvedorDependencias.authStore.obterNomeLoja() ?: "Usuário"
                ConfiguracaoTemperaturaFormularioTela(
                    nomeUsuario = nomeUsuario,
                    aoVoltar = { navController.voltar() },
                    aoSair = {
                        ProvedorDependencias.authStore.limparSessao()
                        navController.navegarELimpar(RotaApp.Login())
                    },
                    aoSelecionarEntidade = { entidade ->
                        navController.abrirEntidade(entidade, nomeUsuario)
                    },
                    idParaEditar = rota.id,
                    aoConcluir = { navController.voltar() }
                )
            }

            entry<EspecimeRotas.listagem> {
                val nomeUsuario = ProvedorDependencias.authStore.obterNomeLoja() ?: "Usuário"
                MeusPeixesTela(
                    nomeUsuario = nomeUsuario,
                    aoSair = {
                        ProvedorDependencias.authStore.limparSessao()
                        navController.navegarELimpar(RotaApp.Login())
                    },
                    aoSelecionarEntidade = { entidade ->
                        navController.abrirEntidade(entidade, nomeUsuario)
                    },
                    aoVoltar = { navController.voltar() },
                    aoNovoPeixe = {
                        navController.navegarPara(EspecimeRotas.formulario)
                    },
                    aoEditarPeixe = { id ->
                        navController.navegarPara(EspecimeRotas.edicao(id))
                    }
                )
            }

            // Formulário de cadastro de espécime
            entry<EspecimeRotas.formulario> {
                val nomeUsuario =
                    ProvedorDependencias.authStore.obterNomeLoja() ?: "Usuário"

                EspecimeFormularioTela(
                    aoVoltar = { navController.voltar() },
                    nomeUsuario = nomeUsuario,
                    aoSair = {
                        ProvedorDependencias.authStore.limparSessao()
                        navController.navegarELimpar(RotaApp.Login())
                    },
                    aoSelecionarEntidade = { entidade ->
                        navController.abrirEntidade(entidade, nomeUsuario)
                    },
                    aoConcluir = { navController.voltar() }
                )
            }

            // Formulário de edição de espécime
            entry<EspecimeRotas.edicao> { rota ->
                val nomeUsuario =
                    ProvedorDependencias.authStore.obterNomeLoja() ?: "Usuário"

                EspecimeFormularioTela(
                    aoVoltar = { navController.voltar() },
                    nomeUsuario = nomeUsuario,
                    aoSair = {
                        ProvedorDependencias.authStore.limparSessao()
                        navController.navegarELimpar(RotaApp.Login())
                    },
                    aoSelecionarEntidade = { entidade ->
                        navController.abrirEntidade(entidade, nomeUsuario)
                    },
                    idParaEditar = rota.id,
                    aoConcluir = { navController.voltar() }
                )
            }

            entry<EspecieRotas.minhasEspecies> {
                val nomeUsuario =
                    ProvedorDependencias.authStore.obterNomeLoja() ?: "Usuário"

                MinhasEspeciesTela(
                    nomeUsuario = nomeUsuario,
                    aoNovaEspecie = {
                        navController.navegarPara(EspecieRotas.formulario)
                    },
                    aoSair = {
                        ProvedorDependencias.authStore.limparSessao()
                        navController.navegarELimpar(RotaApp.Login())
                    },
                    aoSelecionarEntidade = { entidade ->
                        navController.abrirEntidade(entidade, nomeUsuario)
                    },
                    aoEditarEspecie = { especie ->
                        navController.navegarPara(
                            EspecieRotas.edicao(especie.id)
                        )
                    }
                )
            }

            entry<EspecieRotas.formulario> {
                val nomeUsuario = ProvedorDependencias.authStore.obterNomeLoja() ?: "Usuário"
                EspecieFormularioTela(
                    nomeUsuario = nomeUsuario,
                    aoVoltar = { navController.voltar() },
                    aoSair = {
                        ProvedorDependencias.authStore.limparSessao()
                        navController.navegarELimpar(RotaApp.Login())
                    },
                    aoSelecionarEntidade = { entidade ->
                        navController.abrirEntidade(entidade, nomeUsuario)
                    },
                    aoConcluir = { navController.voltar() }
                )
            }

            entry<EspecieRotas.edicao> { rota ->
                val nomeUsuario = ProvedorDependencias.authStore.obterNomeLoja() ?: "Usuário"
                EspecieFormularioTela(
                    nomeUsuario = nomeUsuario,
                    aoVoltar = { navController.voltar() },
                    aoSair = {
                        ProvedorDependencias.authStore.limparSessao()
                        navController.navegarELimpar(RotaApp.Login())
                    },
                    aoSelecionarEntidade = { entidade ->
                        navController.abrirEntidade(entidade, nomeUsuario)
                    },
                    idParaEditar = rota.id,
                    aoConcluir = { navController.voltar() }
                )
            }

            entry<LeituraTemperaturaRotas.formulario> {
                val nomeUsuario =
                    ProvedorDependencias.authStore.obterNomeLoja() ?: "Usuário"

                LeituraTemperaturaFormularioTela(
                    nomeUsuario = nomeUsuario,
                    aoVoltar = { navController.voltar() },
                    aoSair = {
                        ProvedorDependencias.authStore.limparSessao()
                        navController.navegarELimpar(RotaApp.Login())
                    },
                    aoSelecionarEntidade = { entidade ->
                        navController.abrirEntidade(entidade, nomeUsuario)
                    },
                    aoConcluir = { navController.voltar() }
                )
            }

            entry<LeituraTemperaturaRotas.edicao> { rota ->
                val nomeUsuario =
                    ProvedorDependencias.authStore.obterNomeLoja() ?: "Usuário"

                LeituraTemperaturaFormularioTela(
                    nomeUsuario = nomeUsuario,
                    aoVoltar = { navController.voltar() },
                    aoSair = {
                        ProvedorDependencias.authStore.limparSessao()
                        navController.navegarELimpar(RotaApp.Login())
                    },
                    aoSelecionarEntidade = { entidade ->
                        navController.abrirEntidade(entidade, nomeUsuario)
                    },
                    idParaEditar = rota.id,
                    aoConcluir = { navController.voltar() }
                )
            }

            entry<CompradorRotas.listagem> {
                val nomeUsuario = ProvedorDependencias.authStore.obterNomeLoja() ?: "Usuário"
                MeusClientesTela(
                    nomeUsuario = nomeUsuario,
                    aoNovoCliente = { navController.navegarPara(CompradorRotas.formulario) },
                    aoEditarCliente = { id ->
                        navController.navegarPara(CompradorRotas.edicao(id))
                    },
                    aoSair = {
                        ProvedorDependencias.authStore.limparSessao()
                        navController.navegarELimpar(RotaApp.Login())
                    },
                    aoSelecionarEntidade = { entidade ->
                        navController.abrirEntidade(entidade, nomeUsuario)
                    }
                )
            }

            entry<CompradorRotas.formulario> {
                val nomeUsuario = ProvedorDependencias.authStore.obterNomeLoja() ?: "Usuário"
                CompradorFormularioTela(
                    nomeUsuario = nomeUsuario,
                    aoVoltar = { navController.voltar() },
                    aoSair = {
                        ProvedorDependencias.authStore.limparSessao()
                        navController.navegarELimpar(RotaApp.Login())
                    },
                    aoSelecionarEntidade = { entidade ->
                        navController.abrirEntidade(entidade, nomeUsuario)
                    },
                    aoConcluir = { navController.voltar() }
                )
            }

            entry<CompradorRotas.edicao> { rota ->
                val nomeUsuario = ProvedorDependencias.authStore.obterNomeLoja() ?: "Usuário"
                CompradorFormularioTela(
                    nomeUsuario = nomeUsuario,
                    aoVoltar = { navController.voltar() },
                    aoSair = {
                        ProvedorDependencias.authStore.limparSessao()
                        navController.navegarELimpar(RotaApp.Login())
                    },
                    aoSelecionarEntidade = { entidade ->
                        navController.abrirEntidade(entidade, nomeUsuario)
                    },
                    idParaEditar = rota.id,
                    aoConcluir = { navController.voltar() }
                )
            }

            entry<ProgramacaoAlimentacaoRotas.listagem> {
                val nomeUsuario = ProvedorDependencias.authStore.obterNomeLoja() ?: "Usuário"
                MinhasProgramacoesAlimentacaoTela(
                    nomeUsuario = nomeUsuario,
                    aoNovaProgramacao = {
                        navController.navegarPara(ProgramacaoAlimentacaoRotas.formulario)
                    },
                    aoEditarProgramacao = { id ->
                        navController.navegarPara(ProgramacaoAlimentacaoRotas.edicao(id))
                    },
                    aoSair = {
                        ProvedorDependencias.authStore.limparSessao()
                        navController.navegarELimpar(RotaApp.Login())
                    },
                    aoSelecionarEntidade = { entidade ->
                        navController.abrirEntidade(entidade, nomeUsuario)
                    }
                )
            }

            entry<ProgramacaoAlimentacaoRotas.formulario> {
                val nomeUsuario = ProvedorDependencias.authStore.obterNomeLoja() ?: "Usuário"
                ProgramacaoAlimentacaoFormularioTela(
                    nomeUsuario = nomeUsuario,
                    aoVoltar = { navController.voltar() },
                    aoSair = {
                        ProvedorDependencias.authStore.limparSessao()
                        navController.navegarELimpar(RotaApp.Login())
                    },
                    aoSelecionarEntidade = { entidade ->
                        navController.abrirEntidade(entidade, nomeUsuario)
                    }
                )
            }

            entry<ProgramacaoAlimentacaoRotas.edicao> { rota ->
                val nomeUsuario = ProvedorDependencias.authStore.obterNomeLoja() ?: "Usuário"
                ProgramacaoAlimentacaoFormularioTela(
                    nomeUsuario = nomeUsuario,
                    aoVoltar = { navController.voltar() },
                    aoSair = {
                        ProvedorDependencias.authStore.limparSessao()
                        navController.navegarELimpar(RotaApp.Login())
                    },
                    aoSelecionarEntidade = { entidade ->
                        navController.abrirEntidade(entidade, nomeUsuario)
                    },
                    idParaEditar = rota.id
                )
            }

            entry<VendaRotas.listagem> {
                val nomeUsuario = ProvedorDependencias.authStore.obterNomeLoja() ?: "Usuário"
                MinhasVendasTela(
                    nomeUsuario = nomeUsuario,
                    aoNovaVenda = { navController.navegarPara(VendaRotas.formulario) },
                    aoSair = {
                        ProvedorDependencias.authStore.limparSessao()
                        navController.navegarELimpar(RotaApp.Login())
                    },
                    aoSelecionarEntidade = { entidade ->
                        navController.abrirEntidade(entidade, nomeUsuario)
                    }
                )
            }

            entry<VendaRotas.formulario> {
                val nomeUsuario = ProvedorDependencias.authStore.obterNomeLoja() ?: "Usuário"
                VendaFormularioTela(
                    nomeUsuario = nomeUsuario,
                    aoVoltar = { navController.voltar() },
                    aoSair = {
                        ProvedorDependencias.authStore.limparSessao()
                        navController.navegarELimpar(RotaApp.Login())
                    },
                    aoSelecionarEntidade = { entidade ->
                        navController.abrirEntidade(entidade, nomeUsuario)
                    }
                )
            }

            entry<DispositivoIoTRotas.listagem> {
                val nomeUsuario = ProvedorDependencias.authStore.obterNomeLoja() ?: "Usuário"
                DispositivosIoTTela(
                    nomeUsuario = nomeUsuario,
                    aoNovoDispositivo = { navController.navegarPara(DispositivoIoTRotas.formulario) },
                    aoEditarDispositivo = { id ->
                        navController.navegarPara(DispositivoIoTRotas.edicao(id))
                    },
                    aoSair = {
                        ProvedorDependencias.authStore.limparSessao()
                        navController.navegarELimpar(RotaApp.Login())
                    },
                    aoSelecionarEntidade = { entidade ->
                        navController.abrirEntidade(entidade, nomeUsuario)
                    }
                )
            }

            entry<DispositivoIoTRotas.formulario> {
                val nomeUsuario = ProvedorDependencias.authStore.obterNomeLoja() ?: "Usuário"
                DispositivoIoTFormularioTela(
                    nomeUsuario = nomeUsuario,
                    aoSair = {
                        ProvedorDependencias.authStore.limparSessao()
                        navController.navegarELimpar(RotaApp.Login())
                    },
                    aoSelecionarEntidade = { entidade ->
                        navController.abrirEntidade(entidade, nomeUsuario)
                    },
                    aoVoltar = { navController.voltar() },
                    aoConcluir = { navController.voltar() }
                )
            }

            entry<DispositivoIoTRotas.edicao> { rota ->
                val nomeUsuario = ProvedorDependencias.authStore.obterNomeLoja() ?: "Usuário"
                DispositivoIoTFormularioTela(
                    nomeUsuario = nomeUsuario,
                    aoSair = {
                        ProvedorDependencias.authStore.limparSessao()
                        navController.navegarELimpar(RotaApp.Login())
                    },
                    aoSelecionarEntidade = { entidade ->
                        navController.abrirEntidade(entidade, nomeUsuario)
                    },
                    aoVoltar = { navController.voltar() },
                    idParaEditar = rota.id,
                    aoConcluir = { navController.voltar() }
                )
            }

            entry<AlertaRotas.listagem> {
                val nomeUsuario = ProvedorDependencias.authStore.obterNomeLoja() ?: "Usuário"
                AlertasTela(
                    nomeUsuario = nomeUsuario,
                    aoNovoAlerta = { navController.navegarPara(AlertaRotas.formulario) },
                    aoEditarAlerta = { id ->
                        navController.navegarPara(AlertaRotas.edicao(id))
                    },
                    aoSair = {
                        ProvedorDependencias.authStore.limparSessao()
                        navController.navegarELimpar(RotaApp.Login())
                    },
                    aoSelecionarEntidade = { entidade ->
                        navController.abrirEntidade(entidade, nomeUsuario)
                    }
                )
            }

            entry<AlertaRotas.formulario> {
                val nomeUsuario = ProvedorDependencias.authStore.obterNomeLoja() ?: "Usuário"
                AlertaFormularioTela(
                    nomeUsuario = nomeUsuario,
                    aoSair = {
                        ProvedorDependencias.authStore.limparSessao()
                        navController.navegarELimpar(RotaApp.Login())
                    },
                    aoSelecionarEntidade = { entidade ->
                        navController.abrirEntidade(entidade, nomeUsuario)
                    },
                    aoVoltar = { navController.voltar() },
                    aoConcluir = { navController.voltar() }
                )
            }

            entry<AlertaRotas.edicao> { rota ->
                val nomeUsuario = ProvedorDependencias.authStore.obterNomeLoja() ?: "Usuário"
                AlertaFormularioTela(
                    nomeUsuario = nomeUsuario,
                    aoSair = {
                        ProvedorDependencias.authStore.limparSessao()
                        navController.navegarELimpar(RotaApp.Login())
                    },
                    aoSelecionarEntidade = { entidade ->
                        navController.abrirEntidade(entidade, nomeUsuario)
                    },
                    aoVoltar = { navController.voltar() },
                    idParaEditar = rota.id,
                    aoConcluir = { navController.voltar() }
                )
            }
        }
    )
}
