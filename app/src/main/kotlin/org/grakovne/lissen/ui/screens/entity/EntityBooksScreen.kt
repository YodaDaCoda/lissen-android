package org.grakovne.lissen.ui.screens.entity

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil3.ImageLoader
import coil3.request.ImageRequest
import org.grakovne.lissen.R
import org.grakovne.lissen.ui.components.AsyncShimmeringImage
import org.grakovne.lissen.ui.navigation.AppNavigationService
import org.grakovne.lissen.ui.screens.library.composables.BookComposable
import org.grakovne.lissen.ui.screens.settings.composable.SettingsTopAppBar
import org.grakovne.lissen.viewmodel.EntityBooksState

/**
 * The screen of one series or author: what the server provides about it (an image and a description
 * or bio, each only when there is one), then its books. Shared by the series and author screens.
 */
@Composable
fun EntityBooksScreen(
  title: String,
  state: EntityBooksState,
  coverModel: Any?,
  imageLoader: ImageLoader,
  navController: AppNavigationService,
  testTag: String,
) {
  val context = LocalContext.current

  Scaffold(
    topBar = {
      SettingsTopAppBar(title = state.details?.name ?: title, onBack = navController::goBack)
    },
    modifier = Modifier.testTag(testTag).systemBarsPadding().fillMaxSize(),
  ) { innerPadding ->
    when {
      state.loading -> {
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize(), contentAlignment = Alignment.Center) {
          CircularProgressIndicator()
        }
      }

      else -> {
        LazyColumn(
          modifier = Modifier.padding(innerPadding).fillMaxSize(),
          contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          if (coverModel != null || state.details?.description != null) {
            item(key = "header") {
              Column(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                if (coverModel != null) {
                  AsyncShimmeringImage(
                    imageRequest = ImageRequest.Builder(context).data(coverModel).build(),
                    imageLoader = imageLoader,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier =
                      Modifier
                        .size(160.dp)
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(8.dp)),
                    error = painterResource(R.drawable.cover_fallback),
                  )
                }

                state.details?.description?.let {
                  Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 12.dp),
                  )
                }
              }
            }
          }

          items(items = state.books, key = { "book_${it.id}" }) { book ->
            BookComposable(book = book, imageLoader = imageLoader, navController = navController)
          }
        }
      }
    }
  }
}
