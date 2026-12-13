package org.grakovne.lissen.domain

import androidx.annotation.Keep

/** A horizontal row of books on the dashboard; [label] is the server's own heading, null when none is known. */
@Keep
data class Shelf(
  val id: String,
  val label: String?,
  val books: List<RecentBook>,
)
