package org.grakovne.lissen.channel.audiobookshelf.common.converter

import org.grakovne.lissen.channel.audiobookshelf.common.model.user.PersonalizedFeedItemResponse
import org.grakovne.lissen.channel.audiobookshelf.common.model.user.PersonalizedFeedResponse
import org.grakovne.lissen.domain.RecentBook
import org.grakovne.lissen.domain.Shelf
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

    /** Every shelf of library items the server returned, in its order; series and author shelves are not handled yet. */
    fun shelves(
      response: List<PersonalizedFeedResponse>,
      progress: Map<String, Pair<Long, Double>>,
    ): List<Shelf> =
      response
        .filter { it.type in ITEM_SHELF_TYPES }
        .map { Shelf(id = it.id, label = it.label, books = toBooks(it.entities, progress)) }
        .filter { it.books.isNotEmpty() }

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
    }
  }
