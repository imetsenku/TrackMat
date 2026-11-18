package com.example.atry.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
object MaterialDashboard : NavKey

@Serializable
data class MaterialDetails(val id: Int) : NavKey

@Serializable
data class MaterialEdit(val id: Int? = null) : NavKey
