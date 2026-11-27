package com.aimcode.tilas.shared.navigation

import kotlinx.serialization.Serializable

// SPEC §10. Editor & CardResult ditambahkan saat layarnya ada (M4/M5/M7).

@Serializable
data object HomeRoute

@Serializable
data object FoldersRoute

@Serializable
data object SettingsRoute
