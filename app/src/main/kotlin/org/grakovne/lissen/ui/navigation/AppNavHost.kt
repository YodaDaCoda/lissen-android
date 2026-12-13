package org.grakovne.lissen.ui.navigation

import android.annotation.SuppressLint
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import coil3.ImageLoader
import org.grakovne.lissen.common.NetworkService
import org.grakovne.lissen.persistence.preferences.OnboardingPreferences
import org.grakovne.lissen.persistence.preferences.PlaybackPreferences
import org.grakovne.lissen.persistence.preferences.SessionPreferences
import org.grakovne.lissen.ui.screens.entity.AuthorScreen
import org.grakovne.lissen.ui.screens.entity.SeriesScreen
import org.grakovne.lissen.ui.screens.home.HomeScreen
import org.grakovne.lissen.ui.screens.login.LoginScreen
import org.grakovne.lissen.ui.screens.onboarding.OnboardingScreen
import org.grakovne.lissen.ui.screens.onboarding.isOnboardingRequired
import org.grakovne.lissen.ui.screens.player.PlayerScreen
import org.grakovne.lissen.ui.screens.settings.SettingsScreen
import org.grakovne.lissen.ui.screens.settings.advanced.AdvancedSettingsComposable
import org.grakovne.lissen.ui.screens.settings.advanced.AppearancePreferencesScreen
import org.grakovne.lissen.ui.screens.settings.advanced.ClientCertificateSettingsScreen
import org.grakovne.lissen.ui.screens.settings.advanced.ConfigBackupSettingsScreen
import org.grakovne.lissen.ui.screens.settings.advanced.ConnectionSettingsScreen
import org.grakovne.lissen.ui.screens.settings.advanced.CustomHeadersSettingsScreen
import org.grakovne.lissen.ui.screens.settings.advanced.LocalUrlSettingsScreen
import org.grakovne.lissen.ui.screens.settings.advanced.PlaybackPreferencesScreen
import org.grakovne.lissen.ui.screens.settings.advanced.SeekSettingsScreen
import org.grakovne.lissen.ui.screens.settings.advanced.SleepTimerSettingsScreen
import org.grakovne.lissen.ui.screens.settings.advanced.cache.AutoCacheScreen
import org.grakovne.lissen.ui.screens.settings.advanced.cache.CacheSettingsScreen
import org.grakovne.lissen.ui.screens.settings.advanced.cache.CachedItemsSettingsScreen

private val enterTransition: EnterTransition =
  slideInHorizontally(initialOffsetX = { it }, animationSpec = tween()) +
    fadeIn(animationSpec = tween())

private val exitTransition: ExitTransition =
  slideOutHorizontally(targetOffsetX = { -it }, animationSpec = tween()) +
    fadeOut(animationSpec = tween())

private val popEnterTransition: EnterTransition =
  slideInHorizontally(initialOffsetX = { -it }, animationSpec = tween()) +
    fadeIn(animationSpec = tween())

private val popExitTransition: ExitTransition =
  slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween()) +
    fadeOut(animationSpec = tween())

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@Composable
fun AppNavHost(
  navController: NavHostController,
  playbackPreferences: PlaybackPreferences,
  sessionPreferences: SessionPreferences,
  onboardingPreferences: OnboardingPreferences,
  networkService: NetworkService,
  navigationService: AppNavigationService,
  imageLoader: ImageLoader,
  appLaunchAction: AppLaunchAction,
) {
  val context = LocalContext.current

  val startDestination =
    remember {
      val book = playbackPreferences.getLastPlayingItem()

      when {
        sessionPreferences.hasCredentials().not() -> {
          when (isOnboardingRequired(context, onboardingPreferences)) {
            true -> ROUTE_ONBOARDING
            false -> ROUTE_LOGIN
          }
        }

        appLaunchAction == AppLaunchAction.MANAGE_DOWNLOADS -> {
          ROUTE_SETTINGS_CACHED_ITEMS
        }

        appLaunchAction == AppLaunchAction.CONTINUE_PLAYBACK && book != null -> {
          playerRoute(book.id, book.title, book.subtitle, startInstantly = true)
        }

        else -> {
          ROUTE_LIBRARY
        }
      }
    }

  Scaffold(modifier = Modifier.fillMaxSize()) { _ ->
    NavHost(
      navController = navController,
      startDestination = startDestination,
      modifier = Modifier.fillMaxSize(),
      enterTransition = { enterTransition },
      exitTransition = { exitTransition },
      popEnterTransition = { popEnterTransition },
      popExitTransition = { popExitTransition },
      predictivePopEnterTransition = { _ -> popEnterTransition },
      predictivePopExitTransition = { _ -> popExitTransition },
    ) {
      composable(route = ROUTE_SETTINGS_CACHED_ITEMS) {
        CachedItemsSettingsScreen(
          onBack = navigationService::goBack,
          imageLoader = imageLoader,
        )
      }

      composable(route = ROUTE_SETTINGS_AUTO_CACHE) {
        AutoCacheScreen(onBack = navigationService::goBack)
      }

      composable(route = ROUTE_SETTINGS_CACHE) {
        CacheSettingsScreen(
          navController = navigationService,
          onBack = navigationService::goBack,
        )
      }

      composable(
        route = ROUTE_LIBRARY_PATTERN,
        arguments =
          listOf(
            navArgument(ARG_LINKED_SEARCH_TOKEN) {
              type = NavType.StringType
              nullable = true
            },
          ),
      ) { backStackEntry ->

        val linkedSearchToken = backStackEntry.arguments?.getString(ARG_LINKED_SEARCH_TOKEN)

        HomeScreen(
          navController = navigationService,
          imageLoader = imageLoader,
          networkService = networkService,
          linkedSearchToken = linkedSearchToken,
        )
      }

      composable(
        route = ROUTE_PLAYER_PATTERN,
        arguments =
          listOf(
            navArgument(ARG_BOOK_ID) { type = NavType.StringType },
            navArgument(ARG_BOOK_TITLE) {
              type = NavType.StringType
              nullable = true
            },
            navArgument(ARG_BOOK_SUBTITLE) {
              type = NavType.StringType
              nullable = true
            },
            navArgument(ARG_START_INSTANTLY) {
              type = NavType.BoolType
              nullable = false
            },
            navArgument(ARG_CHAPTER_ID) {
              type = NavType.StringType
              nullable = true
            },
          ),
      ) { navigationStack ->
        val bookId = navigationStack.arguments?.getString(ARG_BOOK_ID) ?: return@composable
        val bookTitle = navigationStack.arguments?.getString(ARG_BOOK_TITLE) ?: ""
        val bookSubtitle = navigationStack.arguments?.getString(ARG_BOOK_SUBTITLE)
        val startInstantly = navigationStack.arguments?.getBoolean(ARG_START_INSTANTLY) ?: false
        val chapterId = navigationStack.arguments?.getString(ARG_CHAPTER_ID)

        PlayerScreen(
          navController = navigationService,
          imageLoader = imageLoader,
          bookId = bookId,
          bookTitle = bookTitle,
          bookSubtitle = bookSubtitle,
          playInstantly = startInstantly,
          chapterId = chapterId,
        )
      }

      composable(
        route = ROUTE_SERIES_PATTERN,
        arguments =
          listOf(
            navArgument(ARG_LIBRARY_ID) { type = NavType.StringType },
            navArgument(ARG_SERIES_ID) { type = NavType.StringType },
            navArgument(ARG_ENTITY_NAME) {
              type = NavType.StringType
              nullable = true
            },
          ),
      ) { navigationStack ->
        val libraryId = navigationStack.arguments?.getString(ARG_LIBRARY_ID) ?: return@composable
        val seriesId = navigationStack.arguments?.getString(ARG_SERIES_ID) ?: return@composable

        SeriesScreen(
          navController = navigationService,
          imageLoader = imageLoader,
          libraryId = libraryId,
          seriesId = seriesId,
          seriesName = navigationStack.arguments?.getString(ARG_ENTITY_NAME).orEmpty(),
        )
      }

      composable(
        route = ROUTE_AUTHOR_PATTERN,
        arguments =
          listOf(
            navArgument(ARG_LIBRARY_ID) { type = NavType.StringType },
            navArgument(ARG_AUTHOR_ID) { type = NavType.StringType },
            navArgument(ARG_ENTITY_NAME) {
              type = NavType.StringType
              nullable = true
            },
          ),
      ) { navigationStack ->
        val libraryId = navigationStack.arguments?.getString(ARG_LIBRARY_ID) ?: return@composable
        val authorId = navigationStack.arguments?.getString(ARG_AUTHOR_ID) ?: return@composable

        AuthorScreen(
          navController = navigationService,
          imageLoader = imageLoader,
          libraryId = libraryId,
          authorId = authorId,
          authorName = navigationStack.arguments?.getString(ARG_ENTITY_NAME).orEmpty(),
        )
      }

      composable(route = ROUTE_ONBOARDING) {
        OnboardingScreen(onFinished = navigationService::showLogin)
      }

      composable(route = ROUTE_LOGIN) {
        LoginScreen(navigationService)
      }

      composable(route = ROUTE_SETTINGS) {
        SettingsScreen(
          onBack = navigationService::goBack,
          navController = navigationService,
        )
      }

      composable(route = ROUTE_SETTINGS_LOCAL_URL) {
        LocalUrlSettingsScreen(onBack = navigationService::goBack)
      }

      composable(route = ROUTE_SETTINGS_CUSTOM_HEADERS) {
        CustomHeadersSettingsScreen(onBack = navigationService::goBack)
      }

      composable(route = ROUTE_SETTINGS_CLIENT_CERTIFICATE) {
        ClientCertificateSettingsScreen(onBack = navigationService::goBack)
      }

      composable(route = ROUTE_SETTINGS_CONNECTION) {
        ConnectionSettingsScreen(
          navController = navigationService,
          onBack = navigationService::goBack,
        )
      }

      composable(route = ROUTE_SETTINGS_ADVANCED) {
        AdvancedSettingsComposable(
          onBack = navigationService::goBack,
          navController = navigationService,
        )
      }

      composable(route = ROUTE_SETTINGS_CONFIG_BACKUP) {
        ConfigBackupSettingsScreen(onBack = navigationService::goBack)
      }

      composable(route = ROUTE_SETTINGS_SEEK) {
        SeekSettingsScreen(onBack = navigationService::goBack)
      }

      composable(route = ROUTE_SETTINGS_SLEEP_TIMER) {
        SleepTimerSettingsScreen(onBack = navigationService::goBack)
      }

      composable(route = ROUTE_SETTINGS_PLAYBACK) {
        PlaybackPreferencesScreen(
          navController = navigationService,
          onBack = navigationService::goBack,
        )
      }

      composable(route = ROUTE_SETTINGS_APPEARANCE) {
        AppearancePreferencesScreen(onBack = navigationService::goBack)
      }
    }
  }
}
