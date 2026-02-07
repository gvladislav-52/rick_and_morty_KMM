package com.example.rickandmorty_project_my_tutorial.app

import com.example.rickandmorty_project_my_tutorial.app.CharacterStore
import com.example.rickandmorty_project_my_tutorial.core.wrap

//Этот файл создаёт extension-функции для FeedStore, которые делают работу с потоками (Flow / StateFlow) проще.
//Он нужен, чтобы UI мог подписываться на состояние и эффекты Store удобным образом.

fun CharacterStore.watchState() = observeState().wrap()
fun CharacterStore.watchSideEffect() = observeSideEffect().wrap()