package org.grakovne.lissen.ui.screens.home

import android.view.View
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import coil3.ImageLoader
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import org.grakovne.lissen.R
import org.grakovne.lissen.common.LibraryGrouping
import org.grakovne.lissen.common.LibraryOrderingConfiguration
import org.grakovne.lissen.common.NetworkService
import org.grakovne.lissen.common.withHaptic
import org.grakovne.lissen.domain.LibraryEntry
import org.grakovne.lissen.domain.LibraryType
import org.grakovne.lissen.domain.Shelf
import org.grakovne.lissen.ui.components.withScrollbar
import org.grakovne.lissen.ui.extensions.withMinimumTime
import org.grakovne.lissen.ui.navigation.AppNavigationService
import org.grakovne.lissen.ui.screens.common.RequestLocalNetworkPermission
import org.grakovne.lissen.ui.screens.common.RequestNotificationPermissions
import org.grakovne.lissen.ui.screens.library.composables.AuthorComposable
import org.grakovne.lissen.ui.screens.library.composables.AuthorShelfComposable
import org.grakovne.lissen.ui.screens.library.composables.BookComposable
import org.grakovne.lissen.ui.screens.library.composables.DefaultActionComposable
import org.grakovne.lissen.ui.screens.library.composables.GenreComposable
import org.grakovne.lissen.ui.screens.library.composables.LibrarySearchActionComposable
import org.grakovne.lissen.ui.screens.library.composables.MiniPlayerComposable
import org.grakovne.lissen.ui.screens.library.composables.NarratorComposable
import org.grakovne.lissen.ui.screens.library.composables.PlaylistComposable
import org.grakovne.lissen.ui.screens.library.composables.RecentBooksComposable
import org.grakovne.lissen.ui.screens.library.composables.SeriesComposable
import org.grakovne.lissen.ui.screens.library.composables.SeriesShelfComposable
import org.grakovne.lissen.ui.screens.library.composables.fallback.LibraryFallbackComposable
import org.grakovne.lissen.ui.screens.library.composables.placeholder.LibraryPlaceholderComposable
import org.grakovne.lissen.ui.screens.library.composables.placeholder.RecentBooksPlaceholderComposable
import org.grakovne.lissen.viewmodel.CachingModelView
import org.grakovne.lissen.viewmodel.LibrarySettingsViewModel
import org.grakovne.lissen.viewmodel.LibraryViewModel
import org.grakovne.lissen.viewmodel.OnboardingViewModel
import org.grakovne.lissen.viewmodel.PlayerViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun HomeScreen(
  navController: AppNavigationService,
  libraryViewModel: LibraryViewModel = hiltViewModel(),
  playerViewModel: PlayerViewModel = hiltViewModel(),
  settingsViewModel: LibrarySettingsViewModel = hiltViewModel(),
  cachingModelView: CachingModelView = hiltViewModel(),
  onboardingViewModel: OnboardingViewModel = hiltViewModel(),
  imageLoader: ImageLoader,
  networkService: NetworkService,
  linkedSearchToken: String? = null,
) {
  val view: View = LocalView.current
  val coroutineScope = rememberCoroutineScope()

  val activity = LocalActivity.current
  val shelves: List<Shelf> by libraryViewModel.shelves.collectAsState()

  var currentLibraryId by rememberSaveable { mutableStateOf("") }
  var localCacheUpdatedAt by rememberSaveable { mutableStateOf(0L) }
  var currentOrdering by rememberSaveable(stateSaver = LibraryOrderingConfiguration.saver) {
    mutableStateOf(LibraryOrderingConfiguration.default)
  }
  var pullRefreshing by remember { mutableStateOf(false) }
  val recentBookRefreshing by libraryViewModel.recentBookUpdating.collectAsState()
  val searchRequested by libraryViewModel.searchRequested.collectAsState()
  val searchToken by libraryViewModel.searchToken.collectAsState()
  val preparingError by playerViewModel.preparingError.collectAsState()
  val playbackFailure by playerViewModel.playbackFailure.collectAsState()

  val preferredLibrary by settingsViewModel.preferredLibrary.collectAsState()
  val libraries by settingsViewModel.libraries.collectAsState()

  val drawerState = rememberDrawerState(DrawerValue.Closed)
  var viewSettingsVisible by rememberSaveable { mutableStateOf(false) }

  val library = libraryViewModel.getPager(searchRequested).collectAsLazyPagingItems()
  val libraryCount by libraryViewModel.totalCount.collectAsState()
  val groups by libraryViewModel.groups.collectAsState()
  val libraryGrouping by settingsViewModel.libraryGrouping.collectAsState(LibraryGrouping.NONE)

  val libraryListState = rememberLazyGridState()
  val dashboardListState = rememberLazyListState()

  var selectedTab by rememberSaveable {
    mutableStateOf(if (linkedSearchToken != null) HomeTab.LIBRARY else HomeTab.DASHBOARD)
  }

  BackHandler {
    when {
      searchRequested && linkedSearchToken != null -> navController.goBack()
      searchRequested -> libraryViewModel.dismissSearch()
      selectedTab == HomeTab.LIBRARY -> selectedTab = HomeTab.DASHBOARD
      else -> activity?.moveTaskToBack(true)
    }
  }

  fun refreshContent(showPullRefreshing: Boolean) {
    coroutineScope.launch {
      if (libraryViewModel.hasCredentials().not()) {
        navController.showLogin()
        return@launch
      }

      if (showPullRefreshing) {
        pullRefreshing = true
      }

      val minimumTime =
        when (showPullRefreshing) {
          true -> 500L
          false -> 0L
        }

      withMinimumTime(minimumTime) {
        refreshLibraryContent(
          refreshPaging = library::refresh,
          fetchLibraries = settingsViewModel::fetchLibraries,
          fetchRecentListening = libraryViewModel::fetchRecentListening,
        )
      }

      pullRefreshing = false
    }
  }

  // the wizard asks for these on the first launch; this is the fallback for an install that predates it
  if (onboardingViewModel.completed.not()) {
    RequestNotificationPermissions()

    RequestLocalNetworkPermission(
      onGranted = { refreshContent(showPullRefreshing = false) },
    )
  }

  val isLibraryPlaceholderRequired by remember(library) {
    derivedStateOf {
      if (searchRequested) {
        return@derivedStateOf false
      }

      pullRefreshing || recentBookRefreshing || library.loadState.refresh is LoadState.Loading
    }
  }

  val recentLoaded by libraryViewModel.recentLoaded.collectAsState()
  val isDashboardPlaceholderRequired = pullRefreshing || recentBookRefreshing || recentLoaded.not()

  LaunchedEffect(preparingError, playbackFailure) {
    // in force-cache mode a failed preparation only means the book is not downloaded;
    // it stays selected so playback recovers when the mode changes back. A network failure keeps
    // it too, so the player can still be opened to show the error and retry once back online
    if (preparingError && cachingModelView.localCacheUsing().not() && playbackFailure?.network != true) {
      playerViewModel.clearPlayingBook()
    }
  }

  LaunchedEffect(Unit) {
    if (linkedSearchToken != null) {
      libraryViewModel.applyLinkedSearch(linkedSearchToken)
    }
  }

  val pullRefreshState =
    rememberPullRefreshState(
      refreshing = pullRefreshing,
      onRefresh = {
        withHaptic(view) { refreshContent(showPullRefreshing = true) }
      },
    )

  val titleTextStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold)

  val playingBook by playerViewModel.book.collectAsState()
  val context = LocalContext.current

  fun isRecentVisible(): Boolean {
    val fetchAvailable = networkService.isNetworkAvailable() || cachingModelView.localCacheUsing()
    val hasContent = shelves.isEmpty().not()

    return searchRequested.not() && hasContent && fetchAvailable
  }

  LaunchedEffect(Unit) {
    playerViewModel.updatePlayingItem()

    val emptyContent = library.itemCount == 0
    val libraryChanged = currentLibraryId != settingsViewModel.fetchPreferredLibraryId()
    val orderingChanged = currentOrdering != settingsViewModel.fetchLibraryOrdering()

    val localCacheUsing = cachingModelView.localCacheUsing()
    val localCacheUpdated = cachingModelView.fetchLatestUpdate(currentLibraryId)?.let { it > localCacheUpdatedAt } ?: true

    if (libraryChanged) {
      libraryViewModel.resetGroupExpansion()
    }

    if (emptyContent || libraryChanged || orderingChanged || (localCacheUsing && localCacheUpdated)) {
      currentLibraryId = settingsViewModel.fetchPreferredLibraryId()
      currentOrdering = settingsViewModel.fetchLibraryOrdering()
      localCacheUpdatedAt = cachingModelView.fetchLatestUpdate(currentLibraryId) ?: 0L

      refreshLibraryContent(
        refreshPaging = library::refresh,
        fetchLibraries = settingsViewModel::fetchLibraries,
        fetchRecentListening = libraryViewModel::fetchRecentListening,
      )
    } else {
      settingsViewModel.fetchLibraries()
    }

    if (libraryViewModel.hasCredentials().not()) {
      navController.showLogin()
    }
  }

  fun provideLibraryTitle(): String {
    val type = libraryViewModel.fetchPreferredLibraryType()

    return when (type) {
      LibraryType.LIBRARY -> {
        libraryViewModel
          .fetchPreferredLibraryTitle()
          ?: context.getString(R.string.library_screen_library_title)
      }

      LibraryType.PODCAST -> {
        libraryViewModel
          .fetchPreferredLibraryTitle()
          ?: context.getString(R.string.library_screen_podcast_title)
      }
    }
  }

  val libraryTitle = remember(preferredLibrary) { provideLibraryTitle() }
  val recentVisible by remember { derivedStateOf { isRecentVisible() } }

  if (viewSettingsVisible) {
    LibraryViewSettingsSheet(
      onDismissRequest = { viewSettingsVisible = false },
      onHideCompletedToggled = {
        settingsViewModel.toggleHideCompleted()
        libraryViewModel.resetGroupExpansion()
        refreshContent(showPullRefreshing = false)
        coroutineScope.launch { libraryListState.scrollToItem(0) }
      },
      onGroupingSelected = { grouping ->
        settingsViewModel.preferLibraryGrouping(grouping)
        libraryViewModel.resetGroupExpansion()
        refreshContent(showPullRefreshing = false)
        coroutineScope.launch { libraryListState.scrollToItem(0) }
      },
      onSortingChanged = {
        refreshContent(showPullRefreshing = false)
        coroutineScope.launch { libraryListState.scrollToItem(0) }
      },
    )
  }

  ModalNavigationDrawer(
    drawerState = drawerState,
    drawerContent = {
      ModalDrawerSheet {
        HomeDrawerContent(
          navController = navController,
          libraries = libraries,
          preferredLibrary = preferredLibrary,
          onLibrarySelected = {
            settingsViewModel.preferLibrary(it)
            currentLibraryId = settingsViewModel.fetchPreferredLibraryId()
            libraryViewModel.resetGroupExpansion()
            refreshContent(false)

            playerViewModel.updatePlayingItem()
            coroutineScope.launch { drawerState.close() }
          },
          onDismissRequest = { coroutineScope.launch { drawerState.close() } },
          onForceLocalToggled = {
            cachingModelView.toggleCacheForce()
            playerViewModel.book.value?.let { book ->
              val representationMismatch = cachingModelView.localCacheUsing() != book.localProvided
              if (representationMismatch || playerViewModel.isPlaybackReady.value.not()) {
                playerViewModel.preparePlayback(book.id, book.libraryType)
              }
            }
            libraryViewModel.resetGroupExpansion()
            refreshContent(showPullRefreshing = false)
            coroutineScope.launch { libraryListState.scrollToItem(0) }
          },
        )
      }
    },
  ) {
    Scaffold(
      topBar = {
        TopAppBar(
          navigationIcon = {
            if (!searchRequested) {
              IconButton(onClick = { coroutineScope.launch { drawerState.open() } }) {
                Icon(
                  imageVector = Icons.Filled.Menu,
                  contentDescription = stringResource(R.string.a11y_menu),
                )
              }
            }
          },
          actions = {
            AnimatedContent(
              targetState = searchRequested && selectedTab == HomeTab.LIBRARY,
              label = "library_action_animation",
              transitionSpec = {
                fadeIn(animationSpec = keyframes { durationMillis = 150 }) togetherWith
                  fadeOut(animationSpec = keyframes { durationMillis = 150 })
              },
            ) { isSearchRequested ->
              when (isSearchRequested) {
                true -> {
                  LibrarySearchActionComposable(
                    currentSearchToken = searchToken,
                    autoFocus = linkedSearchToken == null,
                    onSearchDismissed = {
                      when (linkedSearchToken) {
                        null -> libraryViewModel.dismissSearch()
                        else -> navController.goBack()
                      }
                    },
                    onSearchRequested = { libraryViewModel.updateSearch(it) },
                  )
                }

                false -> {
                  DefaultActionComposable(
                    searchAvailable = selectedTab == HomeTab.LIBRARY,
                    onSearchRequested = { libraryViewModel.requestSearch() },
                    onViewSettingsRequested = { viewSettingsVisible = true }.takeIf { selectedTab == HomeTab.LIBRARY },
                  )
                }
              }
            }
          },
          title = {
            if (!searchRequested) {
              Text(
                text = libraryTitle,
                style = titleTextStyle,
                maxLines = 1,
                modifier =
                  Modifier
                    .testTag("libraryNavBarTitle")
                    .semantics { heading() },
              )
            }
          },
          modifier = Modifier.systemBarsPadding(),
        )
      },
      bottomBar = {
        Column {
          playingBook?.let {
            Surface(shadowElevation = 4.dp) {
              MiniPlayerComposable(
                navController = navController,
                book = it,
                imageLoader = imageLoader,
                playerViewModel = playerViewModel,
                libraryType = it.libraryType ?: preferredLibrary?.type,
              )
            }
          }

          NavigationBar {
            HomeTab.entries.forEach { tab ->
              NavigationBarItem(
                selected = selectedTab == tab,
                onClick = {
                  if (tab != HomeTab.LIBRARY) libraryViewModel.dismissSearch()
                  selectedTab = tab
                },
                icon = {
                  Icon(
                    imageVector = if (selectedTab == tab) tab.selectedIcon else tab.icon,
                    contentDescription = null,
                  )
                },
                label = { Text(stringResource(tab.label)) },
                modifier = Modifier.testTag(tab.testTag),
              )
            }
          }
        }
      },
      modifier =
        Modifier
          .testTag("libraryScreen")
          .systemBarsPadding()
          .fillMaxSize(),
      content = { innerPadding ->
        Box(
          modifier =
            Modifier
              .padding(innerPadding)
              .consumeWindowInsets(innerPadding)
              .pullRefresh(pullRefreshState)
              .fillMaxSize(),
        ) {
          val showScrollbar by remember {
            derivedStateOf {
              val scrolledDown = libraryListState.firstVisibleItemIndex > 0 || libraryListState.firstVisibleItemScrollOffset > 0
              libraryListState.isScrollInProgress && scrolledDown
            }
          }

          val scrollbarAlpha by animateFloatAsState(
            targetValue = if (showScrollbar) 1f else 0f,
            animationSpec = tween(durationMillis = 300),
          )

          when (selectedTab) {
            HomeTab.DASHBOARD -> {
              LazyColumn(
                state = dashboardListState,
                modifier = Modifier.testTag("dashboardList").fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp),
              ) {
                when {
                  isDashboardPlaceholderRequired -> {
                    item(key = "shelves_placeholder") {
                      RecentBooksPlaceholderComposable(libraryViewModel = libraryViewModel)
                    }
                  }

                  recentVisible -> {
                    items(items = shelves, key = { "shelf_${it.id}" }) { shelf ->
                      Column(modifier = Modifier.padding(bottom = RECENT_SECTION_SPACING)) {
                        Text(
                          text = shelf.label ?: stringResource(R.string.library_screen_continue_listening_title),
                          style = titleTextStyle,
                          modifier = Modifier.padding(bottom = 8.dp).semantics { heading() },
                        )

                        if (shelf.series.isNotEmpty()) {
                          SeriesShelfComposable(
                            series = shelf.series,
                            imageLoader = imageLoader,
                            navController = navController,
                          )
                        } else if (shelf.authors.isNotEmpty()) {
                          AuthorShelfComposable(
                            authors = shelf.authors,
                            imageLoader = imageLoader,
                            navController = navController,
                          )
                        } else {
                          RecentBooksComposable(
                            navController = navController,
                            recentBooks = shelf.books,
                            imageLoader = imageLoader,
                            libraryViewModel = libraryViewModel,
                          )
                        }
                      }
                    }
                  }

                  else -> {
                    item(key = "shelves_empty") {
                      Text(
                        text = stringResource(R.string.dashboard_empty_message),
                        style = MaterialTheme.typography.bodyLarge,
                        color = colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                      )
                    }
                  }
                }
              }
            }

            HomeTab.LIBRARY -> {
              LazyVerticalGrid(
                columns = GridCells.Fixed(1),
                state = libraryListState,
                modifier =
                  Modifier
                    .testTag("libraryGrid")
                    .fillMaxSize()
                    .imePadding()
                    .withScrollbar(
                      state = libraryListState,
                      color = colorScheme.onBackground.copy(alpha = scrollbarAlpha),
                      totalItems = libraryCount,
                    ),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
              ) {
                when {
                  isLibraryPlaceholderRequired -> {
                    item(span = { GridItemSpan(maxLineSpan) }) { LibraryPlaceholderComposable() }
                  }

                  library.itemCount == 0 -> {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                      LibraryFallbackComposable(
                        searchRequested = searchRequested,
                        grouping = libraryGrouping,
                        contentCachingModelView = cachingModelView,
                        networkService = networkService,
                        libraryViewModel = libraryViewModel,
                      )
                    }
                  }

                  else -> {
                    items(count = library.itemCount, key = { "library_item_$it" }) {
                      when (val entry = library[it] ?: return@items) {
                        is LibraryEntry.BookEntry -> {
                          BookComposable(
                            book = entry.book,
                            imageLoader = imageLoader,
                            navController = navController,
                            grouping = libraryGrouping,
                          )
                        }

                        is LibraryEntry.SeriesEntry -> {
                          SeriesComposable(
                            series = entry,
                            expanded = entry.id in groups.expanded,
                            loading = entry.id in groups.loading,
                            books = groups.books[entry.id].orEmpty(),
                            imageLoader = imageLoader,
                            navController = navController,
                            onToggle = { libraryViewModel.toggleGroup(entry) },
                            onPrefetch = { libraryViewModel.prefetchGroup(entry) },
                          )
                        }

                        is LibraryEntry.AuthorEntry -> {
                          AuthorComposable(
                            author = entry,
                            expanded = entry.id in groups.expanded,
                            loading = entry.id in groups.loading,
                            books = groups.books[entry.id].orEmpty(),
                            imageLoader = imageLoader,
                            navController = navController,
                            onToggle = { libraryViewModel.toggleGroup(entry) },
                            onPrefetch = { libraryViewModel.prefetchGroup(entry) },
                          )
                        }

                        is LibraryEntry.GenreEntry -> {
                          GenreComposable(
                            genre = entry,
                            expanded = entry.id in groups.expanded,
                            loading = entry.id in groups.loading,
                            books = groups.books[entry.id].orEmpty(),
                            imageLoader = imageLoader,
                            navController = navController,
                            onToggle = { libraryViewModel.toggleGroup(entry) },
                          )
                        }

                        is LibraryEntry.NarratorEntry -> {
                          NarratorComposable(
                            narrator = entry,
                            expanded = entry.id in groups.expanded,
                            loading = entry.id in groups.loading,
                            books = groups.books[entry.id].orEmpty(),
                            imageLoader = imageLoader,
                            navController = navController,
                            onToggle = { libraryViewModel.toggleGroup(entry) },
                          )
                        }

                        is LibraryEntry.PlaylistEntry -> {
                          PlaylistComposable(
                            playlist = entry,
                            expanded = entry.id in groups.expanded,
                            imageLoader = imageLoader,
                            navController = navController,
                            onToggle = { libraryViewModel.toggleGroup(entry) },
                          )
                        }
                      }
                    }
                  }
                }
              }
            }
          }

          if (!searchRequested) {
            PullRefreshIndicator(
              refreshing = pullRefreshing,
              state = pullRefreshState,
              contentColor = colorScheme.primary,
              backgroundColor = colorScheme.surfaceContainer,
              modifier = Modifier.align(Alignment.TopCenter),
            )
          }
        }
      },
    )
  }
}

internal suspend fun refreshLibraryContent(
  refreshPaging: () -> Unit,
  fetchLibraries: suspend () -> Unit,
  fetchRecentListening: suspend () -> Unit,
) = coroutineScope {
  refreshPaging()
  launch { fetchLibraries() }
  launch { fetchRecentListening() }
}

private val RECENT_SECTION_SPACING = 14.dp

private enum class HomeTab(
  val icon: ImageVector,
  val selectedIcon: ImageVector,
  @StringRes val label: Int,
  val testTag: String,
) {
  DASHBOARD(Icons.Outlined.Dashboard, Icons.Filled.Dashboard, R.string.home_tab_dashboard, "dashboardTab"),
  LIBRARY(
    Icons.AutoMirrored.Outlined.LibraryBooks,
    Icons.AutoMirrored.Filled.LibraryBooks,
    R.string.home_tab_library,
    "libraryTab",
  ),
}
