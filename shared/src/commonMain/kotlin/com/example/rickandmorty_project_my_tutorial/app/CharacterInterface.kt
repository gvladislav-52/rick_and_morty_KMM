package com.example.rickandmorty_project_my_tutorial.app

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

// интерфейсы для архитектуры, на которые опирается FeedStore
interface State
interface Action
interface Effect

interface Store<S : State, A : Action, E : Effect> {
    fun observeState(): StateFlow<S>
    fun observeSideEffect(): Flow<E>
    fun dispatch(action: A)
}