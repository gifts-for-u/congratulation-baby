package com.happygraduationbaby.navigation

sealed class Destination(val route: String) {
    data object Splash : Destination("splash")
    data object Main : Destination("main")
    data object Congrats : Destination("congrats")
    data object Filter : Destination("filter")
}

val Splash = Destination.Splash
val Main = Destination.Main
val Congrats = Destination.Congrats
val Filter = Destination.Filter
