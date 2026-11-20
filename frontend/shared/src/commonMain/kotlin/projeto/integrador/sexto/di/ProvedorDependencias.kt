package projeto.integrador.sexto.di

import projeto.integrador.sexto.data.local.AuthStore
import projeto.integrador.sexto.data.remote.AquaMonitorApi
import projeto.integrador.sexto.data.repository.AquarioRepositorioRemoto
import projeto.integrador.sexto.data.repository.DispositivoIoTRepositorioRemoto
import projeto.integrador.sexto.data.repository.EspecieRepositorioRemoto
import projeto.integrador.sexto.data.repository.LojaRepositorioRemoto

object ProvedorDependencias {

    val api: AquaMonitorApi by lazy { AquaMonitorApi() }
    val authStore: AuthStore by lazy { AuthStore() }

    val aquarioRepositorio: AquarioRepositorioRemoto by lazy { AquarioRepositorioRemoto(api) }
    val especieRepositorio: EspecieRepositorioRemoto by lazy { EspecieRepositorioRemoto(api) }
    val dispositivoIoTRepositorio: DispositivoIoTRepositorioRemoto by lazy { DispositivoIoTRepositorioRemoto(api) }
    val lojaRepositorio: LojaRepositorioRemoto by lazy { LojaRepositorioRemoto(api) }
}
