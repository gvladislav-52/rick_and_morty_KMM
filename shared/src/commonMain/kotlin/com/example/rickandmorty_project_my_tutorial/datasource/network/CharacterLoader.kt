package com.example.rickandmorty_project_my_tutorial.datasource.network

import com.example.rickandmorty_project_my_tutorial.domain.Character
import com.example.rickandmorty_project_my_tutorial.domain.CharacterResponse
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*

class CharacterLoader(
    private val httpClient: HttpClient
) {

    private val baseUrl = "https://rickandmortyapi.com/api"

    suspend fun getAllCharacters(): List<Character> {
        val response = httpClient
            .get("$baseUrl/character")
            .body<CharacterResponse>()

        println("getAllCharacters response = $response")

        return response.results
    }

    suspend fun getCharacter(id: Int): Character {
        val response = httpClient
            .get("$baseUrl/character/$id")
            .body<Character>()

        println("getCharacter response = $response")

        return response
    }
}