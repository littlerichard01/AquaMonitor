package projeto.integrador.sexto.di

import projeto.integrador.sexto.data.local.AuthStore
import projeto.integrador.sexto.data.remote.AquaMonitorApi
import projeto.integrador.sexto.data.repository.AlertaRepositorioRemoto
import projeto.integrador.sexto.data.repository.AquarioRepositorioRemoto
import projeto.integrador.sexto.data.repository.CompradorRepositorioRemoto
import projeto.integrador.sexto.data.repository.ConfiguracaoTemperaturaRepositorioRemoto
import projeto.integrador.sexto.data.repository.DispositivoIoTRepositorioRemoto
import projeto.integrador.sexto.data.repository.EspecieRepositorioRemoto
import projeto.integrador.sexto.data.repository.EspecimeRepositorioRemoto
import projeto.integrador.sexto.data.repository.LeituraTemperaturaRepositorioRemoto
import projeto.integrador.sexto.data.repository.LojaRepositorioRemoto
import projeto.integrador.sexto.data.repository.ProgramacaoAlimentacaoRepositorioRemoto
import projeto.integrador.sexto.data.repository.VendaRepositorioRemoto

object ProvedorDependencias {

    val api: AquaMonitorApi by lazy { AquaMonitorApi() }
    val authStore: AuthStore by lazy { AuthStore() }

    val aquarioRepositorio: AquarioRepositorioRemoto by lazy { AquarioRepositorioRemoto(api) }
    val especieRepositorio: EspecieRepositorioRemoto by lazy { EspecieRepositorioRemoto(api) }
    val dispositivoIoTRepositorio: DispositivoIoTRepositorioRemoto by lazy { DispositivoIoTRepositorioRemoto(api) }
    val lojaRepositorio: LojaRepositorioRemoto by lazy { LojaRepositorioRemoto(api) }
    val configuracaoTemperaturaRepositorio: ConfiguracaoTemperaturaRepositorioRemoto by lazy { ConfiguracaoTemperaturaRepositorioRemoto(api) }
    val leituraTemperaturaRepositorio: LeituraTemperaturaRepositorioRemoto by lazy { LeituraTemperaturaRepositorioRemoto(api) }
    val especimeRepositorio: EspecimeRepositorioRemoto by lazy { EspecimeRepositorioRemoto(api) }
    val alertaRepositorio: AlertaRepositorioRemoto by lazy { AlertaRepositorioRemoto(api) }
    val compradorRepositorio: CompradorRepositorioRemoto by lazy { CompradorRepositorioRemoto(api) }
    val programacaoAlimentacaoRepositorio: ProgramacaoAlimentacaoRepositorioRemoto by lazy { ProgramacaoAlimentacaoRepositorioRemoto(api) }
    val vendaRepositorio: VendaRepositorioRemoto by lazy { VendaRepositorioRemoto(api) }
}
