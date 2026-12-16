package com.example.my_first_application.ui.navigation

import com.example.my_first_application.R

enum class AppDestinations(
    val label: String,
    val icon: Int,
) {
    FEED("Стрічка", R.drawable.ic_home),
    MESSAGES("Чати", R.drawable.ic_message),
    SAVED("Збережене", R.drawable.ic_saved),
    PROFILE("Профіль", R.drawable.ic_account_box),
    SETTINGS("Налаштування", R.drawable.ic_settings)
}