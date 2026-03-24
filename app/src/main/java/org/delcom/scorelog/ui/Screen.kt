package org.delcom.scorelog.ui

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object MatchList : Screen("match_list")
    object MatchCreate : Screen("match_create")
    object MatchDetail : Screen("match_detail/{matchId}") {
        fun createRoute(matchId: String) = "match_detail/$matchId"
    }
    object MatchEdit : Screen("match_edit/{matchId}") {
        fun createRoute(matchId: String) = "match_edit/$matchId"
    }
}
