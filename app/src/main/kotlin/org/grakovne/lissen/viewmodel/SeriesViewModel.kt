package org.grakovne.lissen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.grakovne.lissen.channel.common.OperationResult
import org.grakovne.lissen.content.LissenMediaProvider
import org.grakovne.lissen.domain.Book
import org.grakovne.lissen.domain.EntityDetails
import javax.inject.Inject

data class EntityBooksState(
  val loading: Boolean = true,
  val details: EntityDetails? = null,
  val books: List<Book> = emptyList(),
)

@HiltViewModel
class SeriesViewModel
  @Inject
  constructor(
    private val mediaProvider: LissenMediaProvider,
  ) : ViewModel() {
    private val _state = MutableStateFlow(EntityBooksState())
    val state: StateFlow<EntityBooksState> = _state.asStateFlow()

    fun load(
      libraryId: String,
      seriesId: String,
    ) {
      viewModelScope.launch {
        val books = async { mediaProvider.fetchSeriesItems(libraryId = libraryId, seriesId = seriesId, includeFinished = true) }
        val details = async { mediaProvider.fetchSeriesDetails(libraryId = libraryId, seriesId = seriesId) }

        _state.value =
          EntityBooksState(
            loading = false,
            details = details.await(),
            books = (books.await() as? OperationResult.Success)?.data.orEmpty(),
          )
      }
    }
  }
