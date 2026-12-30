package com.example

import com.example.data.model.SportLeague
import org.junit.Assert.*
import org.junit.Test

/**
 * Local JVM unit tests for league resolution.
 */
class ExampleUnitTest {
  @Test
  fun sportLeagueFromPath_resolvesSupportedTeamLeagues() {
    assertEquals(SportLeague.NBA, SportLeague.fromPath("basketball", "nba"))
    assertEquals(SportLeague.EPL, SportLeague.fromPath("soccer", "eng.1"))
    assertEquals(SportLeague.MLB, SportLeague.fromPath("baseball", "mlb"))
    assertEquals(SportLeague.LALIGA, SportLeague.fromPath("soccer", "esp.1"))
    assertNull(SportLeague.fromPath("racing", "f1"))
    assertNull(SportLeague.fromPath("", ""))
  }
}
