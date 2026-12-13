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
import javax.inject.Inject

@HiltViewModel
class AuthorViewModel
  @Inject
  constructor(
    private val mediaProvider: LissenMediaProvider,
  ) : ViewModel() {
    private val _state = MutableStateFlow(EntityBooksState())
    val state: StateFlow<EntityBooksState> = _state.asStateFlow()

    fun load(
      libraryId: String,
      authorId: String,
    ) {
      viewModelScope.launch {
        val books = async { mediaProvider.fetchAuthorBooks(libraryId = libraryId, authorId = authorId) }
        val details = async { mediaProvider.fetchAuthorDetails(authorId) }

        _state.value =
          EntityBooksState(
            loading = false,
            details = details.await(),
            books = (books.await() as? OperationResult.Success)?.data.orEmpty(),
          )
      }
    }
  }
