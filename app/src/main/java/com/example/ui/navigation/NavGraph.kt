package com.example.ui.navigation

import androidx.compose.animation.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import kotlinx.coroutines.launch
import com.example.model.LayoutSetup
import com.example.model.UserProfile
import com.example.ui.components.BgmiHubBottomNavBar
import com.example.ui.components.BgmiHubTopAppBar
import com.example.ui.components.BottomTab
import com.example.ui.screens.*
import com.example.viewmodel.*

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val MAIN = "main"
    const val CONTROL_BUILDER = "control_builder"
    const val SENSITIVITY_EDITOR = "sensitivity_editor"
    const val LAYOUT_VIEWER = "layout_viewer"
    const val CREATOR_PROFILE = "creator_profile"
    const val ADMIN_PANEL = "admin_panel"
    const val STATIC_INFO = "static_info/{type}"
}

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController(),
    mainViewModel: MainViewModel = viewModel()
) {
    val homeViewModel = remember { HomeViewModel(mainViewModel.layoutRepo) }
    val exploreViewModel = remember { ExploreViewModel(mainViewModel.layoutRepo) }
    val builderViewModel = remember { BuilderViewModel() }

    val scope = rememberCoroutineScope()

    val currentUser by mainViewModel.currentUser.collectAsState(initial = null)
    val isGuest by mainViewModel.isGuest.collectAsState(initial = true)
    val selectedLayout by mainViewModel.selectedLayout.collectAsState(initial = null)
    val selectedCreator by mainViewModel.selectedCreator.collectAsState(initial = null)

    val featuredLayouts by homeViewModel.featuredLayouts.collectAsState(initial = emptyList())
    val trendingLayouts by homeViewModel.trendingLayouts.collectAsState(initial = emptyList())
    val allLayouts by homeViewModel.allLayouts.collectAsState(initial = emptyList())
    val topCreators by homeViewModel.topCreators.collectAsState(initial = emptyList())

    val exploreQuery by exploreViewModel.searchQuery.collectAsState(initial = "")
    val exploreSort by exploreViewModel.selectedSort.collectAsState(initial = "Trending")
    val exploreFinger by exploreViewModel.selectedFinger.collectAsState(initial = null)
    val exploreGyro by exploreViewModel.selectedGyro.collectAsState(initial = null)
    val filteredLayouts by exploreViewModel.filteredLayouts.collectAsState(initial = emptyList())

    val notifications by mainViewModel.notifRepo.notifications.collectAsState(initial = emptyList())
    val bookmarkedLayouts by mainViewModel.layoutRepo.bookmarkedLayouts.collectAsState(initial = emptyList())

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH
    ) {
        // Splash Screen
        composable(Routes.SPLASH) {
            SplashScreen(
                onSplashComplete = {
                    navController.navigate(Routes.MAIN) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        // Login Screen
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.MAIN) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onGuestLogin = {
                    navController.navigate(Routes.MAIN) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onGoToRegister = {
                    navController.navigate(Routes.REGISTER)
                }
            )
        }

        // Register Screen
        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Routes.MAIN) {
                        popUpTo(Routes.REGISTER) { inclusive = true }
                    }
                },
                onBackToLogin = {
                    navController.popBackStack()
                }
            )
        }

        // Main App Container (Bottom Tab Navigation)
        composable(Routes.MAIN) {
            var currentTab by remember { mutableStateOf(BottomTab.HOME) }

            Scaffold(
                topBar = {
                    BgmiHubTopAppBar(
                        title = when (currentTab) {
                            BottomTab.HOME -> "BGMI HUB"
                            BottomTab.EXPLORE -> "EXPLORE SETUPS"
                            BottomTab.UPLOAD -> "UPLOAD LAYOUT"
                            BottomTab.NOTIFICATIONS -> "NOTIFICATIONS"
                            BottomTab.PROFILE -> "MY PROFILE"
                        },
                        user = currentUser,
                        onSearchClick = {
                            currentTab = BottomTab.EXPLORE
                        },
                        onAdminClick = {
                            navController.navigate(Routes.ADMIN_PANEL)
                        },
                        onSettingsClick = {
                            currentTab = BottomTab.PROFILE
                        },
                        onProfileClick = {
                            currentTab = BottomTab.PROFILE
                        }
                    )
                },
                bottomBar = {
                    BgmiHubBottomNavBar(
                        currentRoute = currentTab.route,
                        unreadNotifsCount = notifications.count { !it.isRead },
                        onTabSelected = { tab -> currentTab = tab }
                    )
                }
            ) { innerPadding ->
                Box(modifier = Modifier.padding(innerPadding)) {
                    when (currentTab) {
                        BottomTab.HOME -> HomeScreen(
                            featuredLayouts = featuredLayouts,
                            trendingLayouts = trendingLayouts,
                            allLayouts = allLayouts,
                            topCreators = topCreators,
                            onLayoutClick = { layout ->
                                mainViewModel.selectLayout(layout)
                                navController.navigate(Routes.LAYOUT_VIEWER)
                            },
                            onCreatorClick = { creator ->
                                mainViewModel.selectCreator(creator)
                                navController.navigate(Routes.CREATOR_PROFILE)
                            },
                            onLikeClick = { mainViewModel.toggleLike(it) },
                            onBookmarkClick = { mainViewModel.toggleBookmark(it) },
                            onCategorySelected = { cat ->
                                exploreViewModel.updateCategory(cat)
                                currentTab = BottomTab.EXPLORE
                            }
                        )

                        BottomTab.EXPLORE -> ExploreScreen(
                            layouts = filteredLayouts,
                            topCreators = topCreators,
                            currentQuery = exploreQuery,
                            currentSort = exploreSort,
                            currentFinger = exploreFinger,
                            currentGyro = exploreGyro,
                            onQueryChange = { exploreViewModel.updateSearchQuery(it) },
                            onSortChange = { exploreViewModel.updateSort(it) },
                            onFingerFilterChange = { exploreViewModel.updateFingerFilter(it) },
                            onGyroFilterChange = { exploreViewModel.updateGyroFilter(it) },
                            onLayoutClick = { layout ->
                                mainViewModel.selectLayout(layout)
                                navController.navigate(Routes.LAYOUT_VIEWER)
                            },
                            onCreatorClick = { creator ->
                                mainViewModel.selectCreator(creator)
                                navController.navigate(Routes.CREATOR_PROFILE)
                            },
                            onLikeClick = { mainViewModel.toggleLike(it) },
                            onBookmarkClick = { mainViewModel.toggleBookmark(it) }
                        )

                        BottomTab.UPLOAD -> UploadScreen(
                            builderViewModel = builderViewModel,
                            currentUser = currentUser,
                            onPublishSuccess = { newSetup ->
                                scope.launch {
                                    mainViewModel.layoutRepo.saveNewLayout(newSetup)
                                }
                                currentTab = BottomTab.HOME
                            },
                            onOpenVisualBuilder = {
                                navController.navigate(Routes.CONTROL_BUILDER)
                            }
                        )

                        BottomTab.NOTIFICATIONS -> NotificationsScreen(
                            notifications = notifications,
                            onMarkAllRead = {
                                scope.launch {
                                    mainViewModel.notifRepo.markAllRead()
                                }
                            }
                        )

                        BottomTab.PROFILE -> SettingsScreen(
                            onNavigateToStatic = { type ->
                                navController.navigate("static_info/$type")
                            },
                            onLogout = {
                                mainViewModel.authRepo.logout()
                                navController.navigate(Routes.LOGIN) {
                                    popUpTo(Routes.MAIN) { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }

        // Interactive HUD Control Builder
        composable(Routes.CONTROL_BUILDER) {
            ControlBuilderScreen(
                viewModel = builderViewModel,
                onProceedToSensitivity = {
                    navController.navigate(Routes.SENSITIVITY_EDITOR)
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Sensitivity Editor
        composable(Routes.SENSITIVITY_EDITOR) {
            SensitivityEditorScreen(
                viewModel = builderViewModel,
                onProceedToUploadDetails = {
                    navController.popBackStack(Routes.MAIN, false)
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Layout Detail Viewer
        composable(Routes.LAYOUT_VIEWER) {
            val comments = remember(selectedLayout) {
                selectedLayout?.let { mainViewModel.layoutRepo.getCommentsForLayout(it.id) } ?: emptyList()
            }
            val isFollowing = remember(selectedLayout) {
                selectedLayout?.let { mainViewModel.layoutRepo.isUserFollowed(it.authorId) } ?: false
            }

            LayoutViewerScreen(
                layout = selectedLayout,
                comments = comments,
                isLiked = false,
                isBookmarked = false,
                isFollowingAuthor = isFollowing,
                onLikeClick = { selectedLayout?.id?.let { mainViewModel.toggleLike(it) } },
                onBookmarkClick = { selectedLayout?.id?.let { mainViewModel.toggleBookmark(it) } },
                onFollowClick = { selectedLayout?.authorId?.let { mainViewModel.layoutRepo.toggleFollowUser(it) } },
                onAddComment = { text ->
                    selectedLayout?.let { l ->
                        currentUser?.let { u ->
                            mainViewModel.layoutRepo.addComment(
                                com.example.model.Comment(
                                    id = "c_" + System.currentTimeMillis(),
                                    layoutId = l.id,
                                    userId = u.id,
                                    userName = u.displayName,
                                    userPhoto = u.photoUrl,
                                    userVerified = u.isVerified,
                                    content = text
                                )
                            )
                        }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Creator Profile
        composable(Routes.CREATOR_PROFILE) {
            val creatorLayouts = remember(selectedCreator, allLayouts) {
                allLayouts.filter { it.authorId == selectedCreator?.id }
            }
            val isFollowing = remember(selectedCreator) {
                selectedCreator?.let { mainViewModel.layoutRepo.isUserFollowed(it.id) } ?: false
            }

            CreatorProfileScreen(
                user = selectedCreator,
                userLayouts = creatorLayouts,
                isFollowing = isFollowing,
                onFollowToggle = {
                    selectedCreator?.id?.let { mainViewModel.layoutRepo.toggleFollowUser(it) }
                },
                onLayoutClick = { layout ->
                    mainViewModel.selectLayout(layout)
                    navController.navigate(Routes.LAYOUT_VIEWER)
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Admin Panel
        composable(Routes.ADMIN_PANEL) {
            AdminPanelScreen(
                onDeletePost = { layoutId ->
                    scope.launch {
                        mainViewModel.layoutRepo.deleteLayout(layoutId)
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        // Static Info Screens
        composable(
            route = Routes.STATIC_INFO,
            arguments = listOf(navArgument("type") { type = NavType.StringType })
        ) { backStackEntry ->
            val type = backStackEntry.arguments?.getString("type") ?: "about"
            StaticInfoScreen(
                type = type,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
