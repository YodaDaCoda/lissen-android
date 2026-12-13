package org.grakovne.lissen.domain

/**
 * Matches the series text of a book row ("Discworld #4", or several joined by commas) to one of the library's
 * series: the longest name the text starts with, as a whole word, so the first series of a list wins.
 */
fun List<NamedId>.matchSeries(label: String): NamedId? =
  filter { label == it.name || label.startsWith("${it.name} #") || label.startsWith("${it.name},") }
    .maxByOrNull { it.name.length }

/** Matches the author text of a book row to a library author, only when exactly one author has that name. */
fun List<NamedId>.matchAuthor(label: String): NamedId? = singleOrNull { it.name == label }
