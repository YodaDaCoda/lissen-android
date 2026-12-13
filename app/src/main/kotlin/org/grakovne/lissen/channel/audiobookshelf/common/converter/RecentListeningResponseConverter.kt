package org.grakovne.lissen.channel.audiobookshelf.common.converter

import org.grakovne.lissen.channel.audiobookshelf.common.model.user.PersonalizedFeedItemResponse
import org.grakovne.lissen.channel.audiobookshelf.common.model.user.PersonalizedFeedResponse
import org.grakovne.lissen.domain.RecentBook
import org.grakovne.lissen.domain.Shelf
import org.grakovne.lissen.domain.ShelfAuthor
import org.grakovne.lissen.domain.ShelfSeries
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecentListeningResponseConverter
  @Inject
  constructor() {
    fun apply(
      response: List<PersonalizedFeedResponse>,
      progress: Map<String, Pair<Long, Double>>,
    ): List<RecentBook> =
      response
        .find { it.labelStringKey == LABEL_CONTINUE_LISTENING }
        ?.entities
        ?.let { toBooks(it, progress) }
        ?: emptyList()

    /** Every shelf the server returned, in its order; shelves of a kind the app does not know are skipped. */
    fun shelves(
      response: List<PersonalizedFeedResponse>,
      progress: Map<String, Pair<Long, Double>>,
    ): List<Shelf> =
      response
        .mapNotNull {
          when (it.type) {
            in ITEM_SHELF_TYPES -> Shelf(id = it.id, label = it.label, books = toBooks(it.entities, progress))
            TYPE_SERIES -> Shelf(id = it.id, label = it.label, series = toSeries(it.entities))
            TYPE_AUTHORS -> Shelf(id = it.id, label = it.label, authors = toAuthors(it.entities))
            else -> null
          }
        }.filter { it.books.isNotEmpty() || it.series.isNotEmpty() || it.authors.isNotEmpty() }

    private fun toAuthors(entities: List<PersonalizedFeedItemResponse>): List<ShelfAuthor> =
      entities
        .distinctBy { it.id }
        .mapNotNull {
          val name = it.name ?: return@mapNotNull null

          ShelfAuthor(id = it.id, libraryId = it.libraryId, name = name, bookCount = it.numBooks ?: 0)
        }

    private fun toSeries(entities: List<PersonalizedFeedItemResponse>): List<ShelfSeries> =
      entities
        .distinctBy { it.id }
        .mapNotNull {
          val name = it.name ?: return@mapNotNull null
          val books = it.books.orEmpty()

          ShelfSeries(
            id = it.id,
            libraryId = it.libraryId,
            name = name,
            coverBookId = books.firstOrNull()?.id,
            bookCount = books.size,
          )
        }

    private fun toBooks(
      entities: List<PersonalizedFeedItemResponse>,
      progress: Map<String, Pair<Long, Double>>,
    ): List<RecentBook> =
      entities
        .distinctBy { it.id }
        .mapNotNull {
          val media = it.media ?: return@mapNotNull null

          RecentBook(
            id = it.id,
            title = media.metadata.title,
            subtitle = media.metadata.subtitle,
            author = media.metadata.authorName ?: media.metadata.author,
            listenedPercentage = progress[it.id]?.second?.let { it * 100 }?.toInt(),
            listenedLastUpdate = progress[it.id]?.first,
          )
        }

    companion object {
      private const val LABEL_CONTINUE_LISTENING = "LabelContinueListening"
      private val ITEM_SHELF_TYPES = setOf("book", "episode", "podcast")
      private const val TYPE_SERIES = "series"
      private const val TYPE_AUTHORS = "authors"
    }
  }
