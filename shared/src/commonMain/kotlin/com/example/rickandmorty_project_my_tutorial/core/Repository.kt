package com.example.rickandmorty_project_my_tutorial.core

import com.example.rickandmorty_project_my_tutorial.datasource.storage.CharacterStorage
import com.example.rickandmorty_project_my_tutorial.datasource.network.CharacterLoader
import com.example.rickandmorty_project_my_tutorial.domain.Character

class RickRepository(
    private val loader: CharacterLoader,
    private val storage: CharacterStorage
) {

    suspend fun getCharacters(forceReload: Boolean = false): List<Character> {

        val cached = storage.getAll()

        if (cached.isNotEmpty() && !forceReload) {
            return cached
        }

        val fresh = loader.getAllCharacters()

        storage.saveAll(fresh)

        return fresh
    }
}