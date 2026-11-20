package projeto.integrador.sexto.di

import projeto.integrador.sexto.data.local.AuthStore
import projeto.integrador.sexto.data.remote.AquaMonitorApi
import projeto.integrador.sexto.data.repository.AquarioRepositorioRemoto
import projeto.integrador.sexto.data.repository.CompradorRepositorioRemoto
import projeto.integrador.sexto.data.repository.LojaRepositorioRemoto
import projeto.integrador.sexto.data.repository.ProgramacaoAlimentacaoRepositorioRemoto
import projeto.integrador.sexto.data.repository.VendaRepositorioRemoto

object ProvedorDependencias {

    val api: AquaMonitorApi by lazy { AquaMonitorApi() }
    val authStore: AuthStore by lazy { AuthStore() }

    val aquarioRepositorio: AquarioRepositorioRemoto by lazy { AquarioRepositorioRemoto(api) }
    val lojaRepositorio: LojaRepositorioRemoto by lazy { LojaRepositorioRemoto(api) }
    val compradorRepositorio: CompradorRepositorioRemoto by lazy { CompradorRepositorioRemoto(api) }
    val programacaoAlimentacaoRepositorio: ProgramacaoAlimentacaoRepositorioRemoto by lazy { ProgramacaoAlimentacaoRepositorioRemoto(api) }
    val vendaRepositorio: VendaRepositorioRemoto by lazy { VendaRepositorioRemoto(api) }

}
