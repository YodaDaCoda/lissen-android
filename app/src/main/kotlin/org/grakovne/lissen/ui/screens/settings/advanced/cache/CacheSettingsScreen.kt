package org.grakovne.lissen.ui.screens.settings.advanced.cache

import android.text.format.Formatter
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import org.grakovne.lissen.R
import org.grakovne.lissen.ui.navigation.AppNavigationService
import org.grakovne.lissen.ui.screens.settings.advanced.AdvancedSettingsNavigationItemComposable
import org.grakovne.lissen.ui.screens.settings.composable.SettingsToggleItem
import org.grakovne.lissen.ui.screens.settings.composable.SettingsTopAppBar
import org.grakovne.lissen.viewmodel.AutoCacheViewModel
import org.grakovne.lissen.viewmodel.DownloadSettingsViewModel
import org.grakovne.lissen.viewmodel.LibrarySettingsViewModel

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun CacheSettingsScreen(
  onBack: () -> Unit,
  navController: AppNavigationService,
  viewModel: DownloadSettingsViewModel = hiltViewModel(),
  autoCacheViewModel: AutoCacheViewModel = hiltViewModel(),
  librarySettingsViewModel: LibrarySettingsViewModel = hiltViewModel(),
) {
  val context = LocalContext.current
  val preferredDownloadOption by viewModel.preferredAutoDownloadOption.collectAsState()
  val libraryType by librarySettingsViewModel.preferredLibraryType.collectAsState()
  val autoDownloadDelayed by viewModel.autoDownloadDelayed.collectAsState()
  val totalCacheSizeBytes by viewModel.totalCacheSizeBytes.collectAsState()
  val storageCeilingBytes by viewModel.autoDownloadStorageCeilingBytes.collectAsState()
  val autoCacheUsedBytes by autoCacheViewModel.usedBytes.collectAsState()

  LaunchedEffect(Unit) {
    viewModel.refreshTotalCacheSize()
    autoCacheViewModel.refresh()
  }

  Scaffold(
    topBar = {
      SettingsTopAppBar(
        title = stringResource(R.string.download_settings_title),
        onBack = onBack,
      )
    },
    modifier =
      Modifier
        .systemBarsPadding()
        .fillMaxHeight(),
    content = { innerPadding ->
      Column(
        modifier =
          Modifier
            .fillMaxSize()
            .padding(innerPadding),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .weight(1f)
              .verticalScroll(rememberScrollState()),
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          AutoCacheSettingsComposable(viewModel, libraryType = libraryType)

          NetworkTypeAutoCacheSettingsComposable(viewModel, preferredDownloadOption != null)

          LibraryTypeAutoCacheSettingsComposable(viewModel, preferredDownloadOption != null)

          StorageCeilingSettingsComposable(viewModel, preferredDownloadOption != null)

          RetentionWindowSettingsComposable(viewModel, preferredDownloadOption != null)

          SettingsToggleItem(
            enabled = preferredDownloadOption != null,
            title = stringResource(R.string.settings_screen_delay_autodownload_title),
            description = stringResource(R.string.settings_screen_delay_autodownload_description),
            initialState = autoDownloadDelayed,
          ) { viewModel.preferAutoDownloadDelayed(it) }

          AdvancedSettingsNavigationItemComposable(
            title = stringResource(R.string.auto_cache_storage_title),
            description =
              stringResource(
                R.string.download_settings_storage_used_of_ceiling,
                Formatter.formatShortFileSize(context, autoCacheUsedBytes),
                Formatter.formatShortFileSize(context, storageCeilingBytes),
              ),
            onclick = { navController.showAutoCacheSettings() },
          )

          AdvancedSettingsNavigationItemComposable(
            title = stringResource(R.string.settings_screen_cached_items_title),
            description =
              stringResource(
                R.string.download_settings_storage_used,
                Formatter.formatShortFileSize(context, totalCacheSizeBytes),
              ),
            onclick = { navController.showCachedItemsSettings() },
          )

          DownloadStorageSettingsComposable(viewModel)
        }
      }
    },
  )
}
