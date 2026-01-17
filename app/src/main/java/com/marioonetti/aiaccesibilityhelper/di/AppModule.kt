package com.marioonetti.aiaccesibilityhelper.di

import com.marioonetti.aiaccesibilityhelper.data.datasource.LlmService
import com.marioonetti.aiaccesibilityhelper.presentation.viewmodel.MainViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module


val dataModule = module {
    single { LlmService(get()) }
}


/*
val domainModule = module {
    factory { GetMainStateUseCase(get()) }
    factory { UpdateFabClickedUseCase(get()) }
}
*/

val presentationModule = module {
    viewModel { MainViewModel(get()) }
}

val appModule = listOf(dataModule, presentationModule)