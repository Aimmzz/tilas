package com.aimcode.tilas.shared.navigation

import kotlinx.serialization.Serializable

// SPEC §10.

@Serializable
data object HomeRoute

@Serializable
data object FoldersRoute

@Serializable
data object SettingsRoute

@Serializable
data object LicensesRoute

@Serializable
data class EditorRoute(val documentId: String, val startPage: Int = 0)

@Serializable
data class CardResultRoute(val documentId: String)
