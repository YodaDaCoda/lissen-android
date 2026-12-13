package org.grakovne.lissen.ui.screens.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Podcasts
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import org.grakovne.lissen.BuildConfig
import org.grakovne.lissen.R
import org.grakovne.lissen.domain.Library
import org.grakovne.lissen.domain.LibraryType
import org.grakovne.lissen.ui.components.ApplicationSettingsItemComposable
import org.grakovne.lissen.ui.components.SettingsToggleRow
import org.grakovne.lissen.ui.icons.BookHeadphones
import org.grakovne.lissen.ui.navigation.AppNavigationService
import org.grakovne.lissen.viewmodel.CachingModelView
import org.grakovne.lissen.viewmodel.ConnectionSettingsViewModel

/** App-wide items only, so the drawer is the same on every tab: library picker, offline mode, versions, settings. */
@Composable
fun HomeDrawerContent(
  libraries: List<Library>,
  preferredLibrary: Library?,
  onLibrarySelected: (Library) -> Unit,
  onDismissRequest: () -> Unit,
  onForceLocalToggled: () -> Unit,
  navController: AppNavigationService,
  cachingModelView: CachingModelView = hiltViewModel(),
  connectionSettingsViewModel: ConnectionSettingsViewModel = hiltViewModel(),
) {
  val forceCache by cachingModelView.forceCache.collectAsState(false)
  val serverVersion by connectionSettingsViewModel.serverVersion.collectAsState()

  Column(
    modifier =
      Modifier
        .testTag("librarySettingsSheet")
        .fillMaxWidth()
        .fillMaxHeight(),
  ) {
    if (libraries.size > 1) {
      LibraryPicker(libraries = libraries, preferredLibrary = preferredLibrary, onLibrarySelected = onLibrarySelected)
    }

    SettingsToggleRow(
      title = stringResource(R.string.show_downloaded_content_only),
      icon = Icons.Outlined.CloudOff,
      checked = forceCache,
      onClick = onForceLocalToggled,
    )

    Spacer(modifier = Modifier.weight(1f))

    Text(
      text =
        listOfNotNull(
          stringResource(R.string.drawer_app_version, BuildConfig.VERSION_NAME),
          serverVersion?.let { stringResource(R.string.drawer_server_version, it) },
        ).joinToString("\n"),
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
    )

    HorizontalDivider(
      thickness = 1.dp,
      modifier = Modifier.padding(horizontal = 8.dp),
    )

    ApplicationSettingsItemComposable(
      onClicked = {
        onDismissRequest()
        navController.showSettings()
      },
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LibraryPicker(
  libraries: List<Library>,
  preferredLibrary: Library?,
  onLibrarySelected: (Library) -> Unit,
) {
  var expanded by remember { mutableStateOf(false) }

  ExposedDropdownMenuBox(
    expanded = expanded,
    onExpandedChange = { expanded = it },
    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
  ) {
    OutlinedTextField(
      value = preferredLibrary?.title.orEmpty(),
      onValueChange = {},
      readOnly = true,
      singleLine = true,
      label = { Text(stringResource(R.string.library_picker_label)) },
      leadingIcon = preferredLibrary?.let { { Icon(imageVector = it.type.provideIcon(), contentDescription = null) } },
      trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
      modifier =
        Modifier
          .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
          .fillMaxWidth()
          .testTag("libraryPicker"),
    )

    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.exposedDropdownSize()) {
      libraries.forEach { library ->
        DropdownMenuItem(
          text = { Text(library.title) },
          leadingIcon = { Icon(imageVector = library.type.provideIcon(), contentDescription = null) },
          onClick = {
            expanded = false
            if (library.id != preferredLibrary?.id) onLibrarySelected(library)
          },
        )
      }
    }
  }
}

private fun LibraryType.provideIcon() =
  when (this) {
    LibraryType.LIBRARY -> BookHeadphones
    LibraryType.PODCAST -> Icons.Outlined.Podcasts
  }
