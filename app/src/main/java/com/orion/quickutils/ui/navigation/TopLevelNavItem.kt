package com.orion.quickutils.ui.navigation

import com.orion.quickutils.feature.main.MainNavKey

data object TopLevelNavItem

val MAIN = TopLevelNavItem

val TOP_LEVEL_NAV_ITEMS = mapOf(
    MainNavKey to MAIN,
)