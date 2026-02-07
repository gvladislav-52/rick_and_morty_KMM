package com.example.rickandmorty_project_my_tutorial.datasource.storage

import com.example.rickandmorty_project_my_tutorial.domain.Character
import com.russhwolf.settings.Settings
import com.russhwolf.settings.set
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

class CharacterStorage(
    private val settings: Settings,
    private val json: Json
) {

    private companion object {
        const val KEY_CACHE = "character_cache"
    }

    private var diskCache: List<Character>
        get() = settings.getStringOrNull(KEY_CACHE)?.let {
            json.decodeFromString(ListSerializer(Character.serializer()), it)
        } ?: emptyList()

        set(value) {
            settings[KEY_CACHE] =
                json.encodeToString(ListSerializer(Character.serializer()), value)
        }

    private val memCache by lazy { diskCache.toMutableList() }

    suspend fun getAll(): List<Character> = memCache

    suspend fun saveAll(list: List<Character>) {
        memCache.clear()
        memCache.addAll(list)
        diskCache = memCache
    }
}
