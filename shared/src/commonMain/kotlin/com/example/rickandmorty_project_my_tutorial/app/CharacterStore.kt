package com.example.rickandmorty_project_my_tutorial.app

import com.example.rickandmorty_project_my_tutorial.core.RickRepository
import com.example.rickandmorty_project_my_tutorial.domain.Character
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class CharacterState(
    val loading: Boolean,
    val characters: List<Character>
) : State

sealed class CharacterAction : Action {
    data class Load(val force: Boolean) : CharacterAction()
    data class Data(val characters: List<Character>) : CharacterAction()
    data class Error(val e: Exception) : CharacterAction()
}

sealed class CharacterEffect : Effect {
    data class Error(val e: Exception) : CharacterEffect()
}

class CharacterStore(
    private val repository: RickRepository
) : Store<CharacterState, CharacterAction, CharacterEffect>,
    CoroutineScope by CoroutineScope(Dispatchers.Main) {

    private val state = MutableStateFlow(CharacterState(false, emptyList()))
    private val effect = MutableSharedFlow<CharacterEffect>()

    override fun observeState(): StateFlow<CharacterState> = state
    override fun observeSideEffect(): Flow<CharacterEffect> = effect

    override fun dispatch(action: CharacterAction) {

        val old = state.value

        val new = when (action) {

            is CharacterAction.Load -> {
                if (old.loading) old
                else {
                    launch { load(action.force) }
                    old.copy(loading = true)
                }
            }

            is CharacterAction.Data -> {
                CharacterState(false, action.characters)
            }

            is CharacterAction.Error -> {
                launch { effect.emit(CharacterEffect.Error(action.e)) }
                old.copy(loading = false)
            }
        }

        if (old != new) {
           // Napier.d("CharacterStore", "NewState: $new")
            state.value = new
        }
    }

    private suspend fun load(force: Boolean) {
        try {
            val characters = repository.getCharacters(force)
            dispatch(CharacterAction.Data(characters))
        } catch (e: Exception) {
            dispatch(CharacterAction.Error(e))
        }
    }
}