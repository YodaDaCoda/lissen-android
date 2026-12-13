package org.grakovne.lissen.ui.navigation

import org.grakovne.lissen.domain.BookAuthor
import org.grakovne.lissen.domain.BookSeries
import org.grakovne.lissen.domain.DetailedItem

/** Opens the series' screen, or searches the library for its name when the book carries no ids to open it by. */
fun AppNavigationService.showSeriesOrSearch(
  book: DetailedItem,
  series: BookSeries,
) {
  val libraryId = book.libraryId
  val seriesId = series.id

  when {
    libraryId != null && seriesId != null -> showSeries(libraryId, seriesId, series.name)
    else -> showLinkedSearch(series.name)
  }
}

/**
 * Opens [author]'s screen, which defaults to the book's author when it has exactly one; with several, or no id
 * to open one by, it searches the library for [searchName] instead, as there is no single screen to go to.
 */
fun AppNavigationService.showAuthorOrSearch(
  book: DetailedItem,
  searchName: String,
  author: BookAuthor? = book.authors.singleOrNull(),
) {
  val libraryId = book.libraryId

  when {
    libraryId != null && author != null -> showAuthor(libraryId, author.id, author.name)
    else -> showLinkedSearch(searchName)
  }
}
