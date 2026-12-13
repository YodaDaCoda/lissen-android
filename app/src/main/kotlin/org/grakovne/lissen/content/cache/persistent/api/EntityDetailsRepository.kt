package org.grakovne.lissen.content.cache.persistent.api

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.grakovne.lissen.content.cache.persistent.ForkSchema
import org.grakovne.lissen.content.cache.persistent.LocalCacheStorage
import org.grakovne.lissen.domain.EntityDetails
import javax.inject.Inject
import javax.inject.Singleton

enum class EntityKind { SERIES, AUTHOR }

/**
 * What the server last said about a series or an author (name and description), so their screens can
 * show it without a connection. The table is fork-owned ([ForkSchema]), so it is reached with plain SQL.
 */
@Singleton
class EntityDetailsRepository
  @Inject
  constructor(
    private val storage: LocalCacheStorage,
  ) {
    private val db get() = storage.openHelper.writableDatabase

    suspend fun put(
      kind: EntityKind,
      entityId: String,
      details: EntityDetails,
    ) = withContext(Dispatchers.IO) {
      db.execSQL(
        "INSERT OR REPLACE INTO entity_details (kind, entityId, name, description) VALUES (?, ?, ?, ?)",
        arrayOf<Any?>(kind.name, entityId, details.name, details.description),
      )
    }

    suspend fun get(
      kind: EntityKind,
      entityId: String,
    ): EntityDetails? =
      withContext(Dispatchers.IO) {
        db
          .query(
            "SELECT name, description FROM entity_details WHERE kind = ? AND entityId = ?",
            arrayOf(kind.name, entityId),
          ).use { if (it.moveToFirst()) EntityDetails(it.getString(0), it.getString(1)) else null }
      }
  }
