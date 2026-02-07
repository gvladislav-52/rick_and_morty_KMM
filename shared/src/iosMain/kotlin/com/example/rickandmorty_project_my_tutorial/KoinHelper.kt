package com.example.rickandmorty_project_my_tutorial

import com.example.rickandmorty_project_my_tutorial.app.CharacterStore
import com.example.rickandmorty_project_my_tutorial.core.*
import com.example.rickandmorty_project_my_tutorial.datasource.network.CharacterLoader
import com.example.rickandmorty_project_my_tutorial.datasource.storage.CharacterStorage
import com.russhwolf.settings.NSUserDefaultsSettings
import kotlinx.serialization.json.Json
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.context.startKoin
import org.koin.dsl.module
import platform.Foundation.NSUserDefaults

private val appModule = module {

    single { HttpClient(true) }

    single {
        CharacterStorage(
            NSUserDefaultsSettings(NSUserDefaults.standardUserDefaults()),
            Json { ignoreUnknownKeys = true }
        )
    }

    single { CharacterLoader(get()) }

    single { RickRepository(get(), get()) }

    single { CharacterStore(get()) }
}

class KoinHelper : KoinComponent {
    val repository by inject<RickRepository>()
    val characterStore by inject<CharacterStore>()
}

fun initKoin() {
    startKoin {
        modules(appModule)
    }
}