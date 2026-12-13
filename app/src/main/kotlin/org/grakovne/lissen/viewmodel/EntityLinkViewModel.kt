package org.grakovne.lissen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import org.grakovne.lissen.content.LissenMediaProvider
import org.grakovne.lissen.persistence.preferences.LibraryPreferences
import org.grakovne.lissen.ui.navigation.AppNavigationService
import javax.inject.Inject

/**
 * Opens the series or author screen for the name shown on a book row. List rows carry only names, so the id is
 * looked up in the library; when it cannot be, the library is searched for the name instead.
 */
@HiltViewModel
class EntityLinkViewModel
  @Inject
  constructor(
    private val mediaProvider: LissenMediaProvider,
    private val preferences: LibraryPreferences,
  ) : ViewModel() {
    fun openSeries(
      label: String,
      navController: AppNavigationService,
    ) = viewModelScope.launch {
      val libraryId = preferences.getPreferredLibrary()?.id
      val series = libraryId?.let { mediaProvider.resolveSeries(it, label) }

      when (series) {
        null -> navController.showLinkedSearch(label)
        else -> navController.showSeries(libraryId, series.id, series.name)
      }
    }

    fun openAuthor(
      name: String,
      navController: AppNavigationService,
    ) = viewModelScope.launch {
      val libraryId = preferences.getPreferredLibrary()?.id
      val author = libraryId?.let { mediaProvider.resolveAuthor(it, name) }

      when (author) {
        null -> navController.showLinkedSearch(name)
        else -> navController.showAuthor(libraryId, author.id, author.name)
      }
    }
  }
