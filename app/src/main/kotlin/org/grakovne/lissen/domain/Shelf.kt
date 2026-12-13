package org.grakovne.lissen.domain

import androidx.annotation.Keep

/**
 * A horizontal row of items on the dashboard; [label] is the server's own heading, null when none is known.
 * A shelf holds [books], [series] or [authors], depending on what the server put in it.
 */
@Keep
data class Shelf(
  val id: String,
  val label: String?,
  val books: List<RecentBook> = emptyList(),
  val series: List<ShelfSeries> = emptyList(),
  val authors: List<ShelfAuthor> = emptyList(),
)

@Keep
data class ShelfAuthor(
  val id: String,
  val libraryId: String,
  val name: String,
  val bookCount: Int,
)

@Keep
data class ShelfSeries(
  val id: String,
  val libraryId: String,
  val name: String,
  val coverBookId: String?,
  val bookCount: Int,
)

/** What the server says about a series or an author beyond its books. */
@Keep
data class EntityDetails(
  val name: String,
  val description: String?,
)
