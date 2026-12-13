package org.grakovne.lissen.ui.screens.library.composables

import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import org.grakovne.lissen.R
import org.grakovne.lissen.ui.icons.Search

@Composable
fun DefaultActionComposable(
  searchAvailable: Boolean,
  onSearchRequested: () -> Unit,
  onViewSettingsRequested: (() -> Unit)? = null,
) {
  Row {
    if (searchAvailable) {
      IconButton(
        onClick = { onSearchRequested() },
      ) {
        Icon(
          imageVector = Search,
          contentDescription = stringResource(R.string.a11y_search),
        )
      }
    }

    onViewSettingsRequested?.let {
      IconButton(onClick = it, modifier = Modifier.testTag("libraryViewSettingsButton")) {
        Icon(
          imageVector = Icons.Outlined.Tune,
          contentDescription = stringResource(R.string.a11y_library_view_settings),
        )
      }
    }
  }
}
