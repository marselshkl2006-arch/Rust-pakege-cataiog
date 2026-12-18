package app

import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.navigation3.ListDetailSceneStrategy
import androidx.compose.material3.adaptive.navigation3.rememberListDetailSceneStrategy
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import data.Cache
import data.CratesApi
import data.CratesRepository
import data.createCratesClient
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import locale.LocalizedContent
import navigation.Navigator
import navigation.Screen
import state.AppState
import state.FavoritesState
import theme.AppTheme
import ui.dependencies.DependenciesScreen
import ui.dependencies.DependenciesState
import ui.detail.DetailScreen
import ui.detail.DetailState
import ui.favorites.FavoritesScreen
import ui.list.ListScreen
import ui.list.ListState
import ui.owner.OwnerScreen
import ui.owner.OwnerState

private const val SLIDE_MS = 300

@OptIn(ExperimentalMaterial3AdaptiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun App() {
    val systemDark = isSystemInDarkTheme()
    val appState: AppState = viewModel { AppState() }
    val listState: ListState = viewModel { ListState() }
    val favoritesState: FavoritesState = viewModel { FavoritesState() }
    
    val navigator = remember { Navigator() }
    val sceneStrategy = rememberListDetailSceneStrategy<Screen>()

    val api = remember { CratesApi(createCratesClient(), Cache()) }
    DisposableEffect(api) { onDispose { api.close() } }
    val repository = remember(api) { CratesRepository(api = api) }

    LocalizedContent(language = appState.language) {
        AppTheme(darkTheme = appState.isDarkTheme) {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                NavDisplay(
                    backStack = navigator.backStack,
                    onBack = { navigator.goBack() },
                    sceneStrategies = listOf(sceneStrategy), // <-- ВОТ ЗДЕСЬ ИСПРАВЛЕНО
                    transitionSpec = {
                        slideInHorizontally(tween(SLIDE_MS)) { it } togetherWith
                            slideOutHorizontally(tween(SLIDE_MS)) { -it / 3 }
                    },
                    popTransitionSpec = {
                        slideInHorizontally(tween(SLIDE_MS)) { -it } togetherWith
                            slideOutHorizontally(tween(SLIDE_MS)) { it }
                    },
                    predictivePopTransitionSpec = {
                        slideInHorizontally(tween(SLIDE_MS)) { -it } togetherWith
                            slideOutHorizontally(tween(SLIDE_MS)) { it }
                    },
                    entryProvider = entryProvider {
                        entry<Screen.List>(
                            metadata = ListDetailSceneStrategy.listPane(
                                detailPlaceholder = { Text("Выберите крейт из списка слева") }
                            )
                        ) {
                            val scope = rememberCoroutineScope()
                            LaunchedEffect(listState.query) {
                                if (listState.needsReload()) {
                                    if (listState.query.isNotBlank()) delay(300)
                                    listState.loadFirstPage(repository)
                                }
                            }
                            ListScreen(
                                state = listState,
                                favoritesState = favoritesState,
                                language = appState.language,
                                onQueryChange = { listState.query = it },
                                onItemClick = { navigator.navigateTo(Screen.Detail(it.name)) },
                                onLoadMore = { scope.launch { listState.loadNextPage(repository) } },
                                onRetry = { scope.launch { listState.loadFirstPage(repository) } },
                                onToggleTheme = { appState.toggleTheme() },
                                onToggleLanguage = { appState.changeLanguage(if (appState.language == "ru") "en" else "ru") },
                                onOpenFavorites = { navigator.navigateTo(Screen.Favorites) },
                            )
                        }
                        entry<Screen.Favorites> {
                            FavoritesScreen(
                                state = favoritesState,
                                onCrateClick = { name -> navigator.navigateTo(Screen.Detail(name)) },
                                onBack = { navigator.goBack() }
                            )
                        }
                        entry<Screen.Detail>(
                            metadata = ListDetailSceneStrategy.detailPane()
                        ) { route ->
                            val state: DetailState = viewModel(key = route.crateName) { DetailState() }
                            var retry by remember { mutableIntStateOf(0) }
                            LaunchedEffect(route.crateName, retry) {
                                state.load(repository, route.crateName)
                            }
                            DetailScreen(
                                state = state,
                                onBack = { navigator.goBack() },
                                onDependencies = { navigator.navigateTo(Screen.Dependencies(route.crateName)) },
                                onOwner = { login -> navigator.navigateTo(Screen.Owner(login)) },
                                onRetry = { retry++ },
                            )
                        }
                        entry<Screen.Dependencies> { route ->
                            val state: DependenciesState = viewModel(key = route.crateName) { DependenciesState() }
                            var retry by remember { mutableIntStateOf(0) }
                            LaunchedEffect(route.crateName, retry) {
                                state.load(repository, route.crateName)
                            }
                            DependenciesScreen(
                                crateName = route.crateName,
                                state = state,
                                onBack = { navigator.goBack() },
                                onDependencyClick = { dep -> navigator.navigateTo(Screen.Detail(dep)) },
                                onRetry = { retry++ },
                            )
                        }
                        entry<Screen.Owner> { route ->
                            val state: OwnerState = viewModel(key = route.login) { OwnerState() }
                            var retry by remember { mutableIntStateOf(0) }
                            LaunchedEffect(route.login, retry) {
                                state.load(repository, route.login)
                            }
                            OwnerScreen(
                                login = route.login,
                                state = state,
                                onBack = { navigator.goBack() },
                                onRetry = { retry++ },
                            )
                        }
                    },
                )
            }
        }
    }
}
