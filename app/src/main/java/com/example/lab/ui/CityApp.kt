package com.example.lab.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.integerResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.lab.R
import com.example.lab.data.CityData
import com.example.lab.ui.components.DrawerContent
import com.example.lab.ui.screens.AboutScreen
import com.example.lab.ui.screens.CategoriesOverviewScreen
import com.example.lab.ui.screens.CategoryScreen
import com.example.lab.ui.screens.FavoritesScreen
import com.example.lab.ui.screens.HomeScreen
import com.example.lab.ui.screens.RecommendationDetailScreen
import com.example.lab.ui.screens.RoutesScreen
import com.example.lab.ui.screens.SettingsScreen
import com.example.lab.ui.screens.SimpleMessageScreen
import kotlinx.coroutines.launch
import androidx.compose.runtime.remember
import androidx.navigation.NavDestination.Companion.hierarchy
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

sealed class BottomDestination(
    val route: String,
    @param:StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    data object Home : BottomDestination("home", R.string.nav_home, Icons.Filled.Home)
    data object Categories : BottomDestination("categories", R.string.nav_categories, Icons.Filled.Category)
    data object Routes : BottomDestination("routes", R.string.nav_routes, Icons.Filled.Map)
    data object Favorites : BottomDestination("favorites", R.string.nav_favorites, Icons.Filled.Bookmarks)

    companion object {
        val items: List<BottomDestination> = listOf(Home, Categories, Routes, Favorites)
    }
}

object CityDestinations {
    @Serializable
    @SerialName("category")
    data class Category(val categoryId: String)

    @Serializable
    @SerialName("detail")
    data class Detail(
        val categoryId: String,
        val recommendationId: String,
    )

    const val aboutRoute = "about"
    const val settingsRoute = "settings"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityApp(
    uiStateViewModel: CityUiStateViewModel = viewModel(),
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route
    val currentDetailArgs = navBackStackEntry?.let { entry ->
        runCatching { entry.toRoute<CityDestinations.Detail>() }.getOrNull()
    }
    val currentCategoryArgs = navBackStackEntry?.let { entry ->
        runCatching { entry.toRoute<CityDestinations.Category>() }.getOrNull()
    }
    val isDetailRoute = currentDetailArgs != null
    val isCategoryRoute = currentCategoryArgs != null
    val currentCategoryId = currentCategoryArgs?.categoryId ?: currentDetailArgs?.categoryId
    val currentRecommendationId = currentDetailArgs?.recommendationId

    val tabletMinWidthDp = integerResource(R.integer.tablet_min_width_dp)
    val isTabletLayout =
        androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp >= tabletMinWidthDp

    val drawerState = rememberDrawerState(
        initialValue = if (uiStateViewModel.isDrawerOpen) {
            DrawerValue.Open
        } else {
            DrawerValue.Closed
        },
    )
    val scope = rememberCoroutineScope()

    val bottomDestinations = remember {
        listOf(
            BottomDestination.Home,
            BottomDestination.Categories,
            BottomDestination.Routes,
            BottomDestination.Favorites,
        )
    }
    val bottomRoutes = remember(bottomDestinations) {
        bottomDestinations.map { it.route }
    }

    LaunchedEffect(drawerState.currentValue) {
        uiStateViewModel.updateDrawerState(drawerState.currentValue == DrawerValue.Open)
    }

    val cityName = CityData.cityName
    val title = when {
        currentRoute == BottomDestination.Home.route -> stringResource(R.string.title_city, cityName)
        currentRoute == BottomDestination.Categories.route -> stringResource(R.string.title_categories)
        currentRoute == BottomDestination.Routes.route -> stringResource(R.string.title_routes)
        currentRoute == BottomDestination.Favorites.route -> stringResource(R.string.title_favorites)
        currentRoute == CityDestinations.aboutRoute -> stringResource(R.string.title_about)
        currentRoute == CityDestinations.settingsRoute -> stringResource(R.string.title_settings)
        isCategoryRoute -> {
            CityData.categoryById(currentCategoryId.orEmpty())?.title
                ?: stringResource(R.string.title_category_default)
        }

        isDetailRoute -> {
            CityData.recommendationById(
                categoryId = currentCategoryId.orEmpty(),
                recommendationId = currentRecommendationId.orEmpty(),
            )?.title ?: stringResource(R.string.title_detail_default)
        }

        else -> stringResource(R.string.title_city, cityName)
    }

    val showBottomBar = !isDetailRoute
    val canNavigateBack = isDetailRoute

    val navigateToBottomOrDrawer: (String) -> Unit = { route ->
        navController.navigate(route) {
            launchSingleTop = true
            restoreState = true

            if (route in bottomRoutes) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
            }
        }
    }
    val navigateToCategory: (String) -> Unit = { categoryId ->
        navController.navigate(CityDestinations.Category(categoryId)) {
            launchSingleTop = true
        }
    }
    val navigateToDetail: (String, String) -> Unit = { categoryId, recommendationId ->
        navController.navigate(CityDestinations.Detail(categoryId, recommendationId)) {
            launchSingleTop = true
        }
    }

    val scaffoldContent: @Composable () -> Unit = {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(text = title) },
                    navigationIcon = {
                        when {
                            canNavigateBack -> {
                                IconButton(onClick = { navController.popBackStack() }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = stringResource(R.string.cd_back),
                                    )
                                }
                            }

                            !isTabletLayout -> {
                                IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                    Icon(
                                        imageVector = Icons.Filled.Menu,
                                        contentDescription = stringResource(R.string.cd_open_menu),
                                    )
                                }
                            }
                        }
                    },
                )
            },
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar {
                        bottomDestinations.forEach { destination ->
                            val itemLabel = stringResource(destination.labelRes)

                            val isSelected =
                                currentDestination
                                    ?.hierarchy
                                    ?.any { navDestination ->
                                        navDestination.route == destination.route
                                    } == true ||
                                        (
                                                destination.route == BottomDestination.Categories.route &&
                                                        (isCategoryRoute || isDetailRoute)
                                                )

                            NavigationBarItem(
                                selected = isSelected,
                                onClick = {
                                    navigateToBottomOrDrawer(destination.route)
                                },
                                icon = {
                                    Icon(
                                        imageVector = destination.icon,
                                        contentDescription = itemLabel,
                                    )
                                },
                                label = { Text(text = itemLabel) },
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = BottomDestination.Home.route,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                composable(BottomDestination.Home.route) {
                    HomeScreen(
                        onCategoryClick = { category ->
                            navigateToCategory(category.id)
                        },
                        onRecommendationClick = { categoryId, recommendationId ->
                            navigateToDetail(categoryId, recommendationId)
                        },
                    )
                }

                composable(BottomDestination.Categories.route) {
                    CategoriesOverviewScreen(
                        categories = CityData.categories,
                        onCategoryClick = { category ->
                            navigateToCategory(category.id)
                        },
                    )
                }

                composable(BottomDestination.Routes.route) {
                    RoutesScreen()
                }

                composable(BottomDestination.Favorites.route) {
                    FavoritesScreen(
                        favorites = CityData.favoriteRecommendations(),
                        onRecommendationClick = { categoryId, recommendationId ->
                            navigateToDetail(categoryId, recommendationId)
                        },
                    )
                }

                composable<CityDestinations.Category> { backStackEntry ->
                    val categoryId = backStackEntry.toRoute<CityDestinations.Category>().categoryId
                    val category = CityData.categoryById(categoryId)
                    val recommendations = CityData.recommendationsByCategory(categoryId)

                    if (category == null) {
                        SimpleMessageScreen(
                            title = stringResource(R.string.msg_category_not_found_title),
                            text = stringResource(R.string.msg_category_not_found_text),
                        )
                    } else {
                        CategoryScreen(
                            category = category,
                            recommendations = recommendations,
                            onRecommendationClick = { recommendation ->
                                navigateToDetail(category.id, recommendation.id)
                            },
                        )
                    }
                }

                composable<CityDestinations.Detail> { backStackEntry ->
                    val detailRoute = backStackEntry.toRoute<CityDestinations.Detail>()
                    val categoryId = detailRoute.categoryId
                    val recommendationId = detailRoute.recommendationId

                    val category = CityData.categoryById(categoryId)
                    val recommendation = CityData.recommendationById(categoryId, recommendationId)

                    if (category == null || recommendation == null) {
                        SimpleMessageScreen(
                            title = stringResource(R.string.msg_detail_unavailable_title),
                            text = stringResource(R.string.msg_detail_unavailable_text),
                        )
                    } else {
                        RecommendationDetailScreen(
                            category = category,
                            recommendation = recommendation,
                        )
                    }
                }

                composable(CityDestinations.aboutRoute) {
                    AboutScreen()
                }

                composable(CityDestinations.settingsRoute) {
                    SettingsScreen()
                }
            }
        }
    }

    if (isTabletLayout) {
        PermanentNavigationDrawer(
            drawerContent = {
                PermanentDrawerSheet {
                    DrawerContent(
                        currentRoute = currentRoute,
                        currentCategoryId = currentCategoryId,
                        isCategoryFlowRoute = isCategoryRoute || isDetailRoute,
                        onCategoryClick = navigateToCategory,
                        onDestinationClick = { route ->
                            navigateToBottomOrDrawer(route)
                        },
                    )
                }
            },
            content = scaffoldContent,
        )
    } else {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet {
                    DrawerContent(
                        currentRoute = currentRoute,
                        currentCategoryId = currentCategoryId,
                        isCategoryFlowRoute = isCategoryRoute || isDetailRoute,
                        onCategoryClick = { categoryId ->
                            scope.launch { drawerState.close() }
                            navigateToCategory(categoryId)
                        },
                        onDestinationClick = { route ->
                            scope.launch { drawerState.close() }
                            navigateToBottomOrDrawer(route)
                        },
                    )
                }
            },
            content = scaffoldContent,
        )
    }
}
