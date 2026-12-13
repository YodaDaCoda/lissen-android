package org.grakovne.lissen.domain

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class EntityLinksTest {
  private val series = listOf(NamedId("1", "Discworld"), NamedId("2", "Discworld Companions"), NamedId("3", "Dune"))

  @Test
  fun `a series label with a sequence number matches its series`() {
    assertEquals("1", series.matchSeries("Discworld #4")?.id)
  }

  @Test
  fun `the longest series name wins when one is a prefix of another`() {
    assertEquals("2", series.matchSeries("Discworld Companions #1")?.id)
  }

  @Test
  fun `a label of several series matches the first`() {
    assertEquals("3", series.matchSeries("Dune #1, Other #2")?.id)
  }

  @Test
  fun `an unknown series matches nothing`() {
    assertNull(series.matchSeries("Elsewhere #1"))
  }

  @Test
  fun `an author matches only by exact unambiguous name`() {
    val authors = listOf(NamedId("1", "Terry Pratchett"), NamedId("2", "Neil Gaiman"))

    assertEquals("2", authors.matchAuthor("Neil Gaiman")?.id)
    assertNull(authors.matchAuthor("Terry Pratchett, Neil Gaiman"))
    assertNull((authors + NamedId("3", "Neil Gaiman")).matchAuthor("Neil Gaiman"))
  }
}
