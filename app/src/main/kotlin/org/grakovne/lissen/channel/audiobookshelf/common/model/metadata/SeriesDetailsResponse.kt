package org.grakovne.lissen.channel.audiobookshelf.common.model.metadata

import androidx.annotation.Keep
import com.squareup.moshi.JsonClass

@Keep
@JsonClass(generateAdapter = true)
data class SeriesDetailsResponse(
  val id: String,
  val name: String,
  val description: String? = null,
)
