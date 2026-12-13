package org.grakovne.lissen.ui.screens.entity

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil3.ImageLoader
import org.grakovne.lissen.ui.components.AuthorCoverKey
import org.grakovne.lissen.ui.navigation.AppNavigationService
import org.grakovne.lissen.viewmodel.AuthorViewModel

@Composable
fun AuthorScreen(
  navController: AppNavigationService,
  imageLoader: ImageLoader,
  libraryId: String,
  authorId: String,
  authorName: String,
  viewModel: AuthorViewModel = hiltViewModel(),
) {
  val state by viewModel.state.collectAsState()

  LaunchedEffect(libraryId, authorId) { viewModel.load(libraryId, authorId) }

  EntityBooksScreen(
    title = authorName,
    state = state,
    coverModel = AuthorCoverKey(authorId),
    imageLoader = imageLoader,
    navController = navController,
    testTag = "authorScreen",
  )
}
