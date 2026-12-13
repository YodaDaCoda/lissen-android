package org.grakovne.lissen.ui.screens.library.composables

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.ImageLoader
import org.grakovne.lissen.R
import org.grakovne.lissen.domain.ShelfAuthor
import org.grakovne.lissen.ui.components.AuthorCoverKey
import org.grakovne.lissen.ui.components.BookCoverCarousel
import org.grakovne.lissen.ui.components.CarouselBook
import org.grakovne.lissen.ui.navigation.AppNavigationService

/** A shelf of authors: their image (a placeholder when they have none), name and how many books they have. */
@Composable
fun AuthorShelfComposable(
  authors: List<ShelfAuthor>,
  imageLoader: ImageLoader,
  navController: AppNavigationService,
  modifier: Modifier = Modifier,
) {
  val openLabel = stringResource(R.string.a11y_open)
  val byId = authors.associateBy { it.id }

  BookCoverCarousel(
    books =
      authors.map {
        CarouselBook(
          id = it.id,
          coverModel = AuthorCoverKey(it.id),
          title = it.name,
          subtitle = pluralStringResource(R.plurals.series_books_count, it.bookCount, it.bookCount),
        )
      },
    imageLoader = imageLoader,
    onClick = { card -> byId[card.id]?.let { navController.showAuthor(it.libraryId, it.id, it.name) } },
    openLabel = openLabel,
    modifier = modifier.padding(horizontal = 4.dp),
  )
}
