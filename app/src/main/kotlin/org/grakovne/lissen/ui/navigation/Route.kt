package org.grakovne.lissen.ui.navigation

import android.net.Uri

const val ROUTE_LIBRARY = "library_screen"
const val ROUTE_PLAYER = "player_screen"
const val ROUTE_SETTINGS = "settings_screen"
const val ROUTE_LOGIN = "login_screen"
const val ROUTE_ONBOARDING = "onboarding_screen"
const val ROUTE_SERIES = "series_screen"
const val ROUTE_AUTHOR = "author_screen"

const val ROUTE_SETTINGS_CACHED_ITEMS = "$ROUTE_SETTINGS/cached_items"
const val ROUTE_SETTINGS_AUTO_CACHE = "$ROUTE_SETTINGS/auto_cache"
const val ROUTE_SETTINGS_CACHE = "$ROUTE_SETTINGS/cache_settings"
const val ROUTE_SETTINGS_LOCAL_URL = "$ROUTE_SETTINGS/local_url"
const val ROUTE_SETTINGS_CUSTOM_HEADERS = "$ROUTE_SETTINGS/custom_headers"
const val ROUTE_SETTINGS_CLIENT_CERTIFICATE = "$ROUTE_SETTINGS/client_certificate"
const val ROUTE_SETTINGS_CONNECTION = "$ROUTE_SETTINGS/connection_settings"
const val ROUTE_SETTINGS_ADVANCED = "$ROUTE_SETTINGS/advanced_settings"
const val ROUTE_SETTINGS_CONFIG_BACKUP = "$ROUTE_SETTINGS/config_backup"
const val ROUTE_SETTINGS_SEEK = "$ROUTE_SETTINGS/seek_settings"
const val ROUTE_SETTINGS_SLEEP_TIMER = "$ROUTE_SETTINGS/sleep_timer_settings"
const val ROUTE_SETTINGS_PLAYBACK = "$ROUTE_SETTINGS/playback_preferences"
const val ROUTE_SETTINGS_APPEARANCE = "$ROUTE_SETTINGS/appearance_preferences"

const val ARG_LINKED_SEARCH_TOKEN = "linkedSearchToken"
const val ARG_BOOK_ID = "bookId"
const val ARG_BOOK_TITLE = "bookTitle"
const val ARG_BOOK_SUBTITLE = "bookSubtitle"
const val ARG_START_INSTANTLY = "startInstantly"
const val ARG_CHAPTER_ID = "chapterId"
const val ARG_LIBRARY_ID = "libraryId"
const val ARG_SERIES_ID = "seriesId"
const val ARG_AUTHOR_ID = "authorId"
const val ARG_ENTITY_NAME = "name"

const val ROUTE_LIBRARY_PATTERN =
  "$ROUTE_LIBRARY?$ARG_LINKED_SEARCH_TOKEN={$ARG_LINKED_SEARCH_TOKEN}"

const val ROUTE_PLAYER_PATTERN =
  "$ROUTE_PLAYER/{$ARG_BOOK_ID}" +
    "?$ARG_BOOK_TITLE={$ARG_BOOK_TITLE}" +
    "&$ARG_BOOK_SUBTITLE={$ARG_BOOK_SUBTITLE}" +
    "&$ARG_START_INSTANTLY={$ARG_START_INSTANTLY}" +
    "&$ARG_CHAPTER_ID={$ARG_CHAPTER_ID}"

const val ROUTE_SERIES_PATTERN =
  "$ROUTE_SERIES/{$ARG_LIBRARY_ID}/{$ARG_SERIES_ID}?$ARG_ENTITY_NAME={$ARG_ENTITY_NAME}"

const val ROUTE_AUTHOR_PATTERN =
  "$ROUTE_AUTHOR/{$ARG_LIBRARY_ID}/{$ARG_AUTHOR_ID}?$ARG_ENTITY_NAME={$ARG_ENTITY_NAME}"

fun authorRoute(
  libraryId: String,
  authorId: String,
  name: String,
): String = "$ROUTE_AUTHOR/${Uri.encode(libraryId)}/${Uri.encode(authorId)}?$ARG_ENTITY_NAME=${Uri.encode(name)}"

fun seriesRoute(
  libraryId: String,
  seriesId: String,
  name: String,
): String = "$ROUTE_SERIES/${Uri.encode(libraryId)}/${Uri.encode(seriesId)}?$ARG_ENTITY_NAME=${Uri.encode(name)}"

fun libraryRoute(linkedSearchToken: String? = null): String =
  when (linkedSearchToken) {
    null -> ROUTE_LIBRARY
    else -> "$ROUTE_LIBRARY?$ARG_LINKED_SEARCH_TOKEN=${Uri.encode(linkedSearchToken)}"
  }

fun playerRoute(
  bookId: String,
  bookTitle: String,
  bookSubtitle: String?,
  startInstantly: Boolean = false,
  chapterId: String? = null,
): String =
  buildString {
    append("$ROUTE_PLAYER/${Uri.encode(bookId)}")
    append("?$ARG_BOOK_TITLE=${Uri.encode(bookTitle)}")
    append("&$ARG_BOOK_SUBTITLE=${Uri.encode(bookSubtitle ?: "")}")
    append("&$ARG_START_INSTANTLY=$startInstantly")
    chapterId?.let { append("&$ARG_CHAPTER_ID=${Uri.encode(it)}") }
  }
