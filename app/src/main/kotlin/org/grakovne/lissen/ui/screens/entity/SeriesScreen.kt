package org.grakovne.lissen.ui.screens.entity

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil3.ImageLoader
import org.grakovne.lissen.ui.components.BookCoverKey
import org.grakovne.lissen.ui.navigation.AppNavigationService
import org.grakovne.lissen.viewmodel.SeriesViewModel

@Composable
fun SeriesScreen(
  navController: AppNavigationService,
  imageLoader: ImageLoader,
  libraryId: String,
  seriesId: String,
  seriesName: String,
  viewModel: SeriesViewModel = hiltViewModel(),
) {
  val state by viewModel.state.collectAsState()

  LaunchedEffect(libraryId, seriesId) { viewModel.load(libraryId, seriesId) }

  EntityBooksScreen(
    title = seriesName,
    state = state,
    coverModel = state.books.firstOrNull()?.let { BookCoverKey(it.id) },
    imageLoader = imageLoader,
    navController = navController,
    testTag = "seriesScreen",
  )
}
