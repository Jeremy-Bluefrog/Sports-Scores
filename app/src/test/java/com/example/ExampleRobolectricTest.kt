package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.SportLeague
import com.example.data.remote.EspnExtrasParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertTrue("Expected non-blank app_name", appName.isNotBlank())
  }

  @Test
  fun `parseTeamSearchResults parses and normalizes teams`() {
    val sampleJson = """
      {
        "items": [
          {
            "id": "13",
            "uid": "s:40~l:46~t:13",
            "displayName": "Los Angeles Lakers",
            "shortDisplayName": "Lakers",
            "abbreviation": "LAL",
            "sport": "basketball",
            "league": "nba",
            "links": [{"href": "http://www.espn.com/nba/team/_/name/lal"}],
            "logos": [{"href": "http://a.espncdn.com/i/teamlogos/nba/500/lal.png"}]
          },
          {
            "id": "13",
            "displayName": "Los Angeles Lakers Duplicate",
            "abbreviation": "LAL",
            "sport": "basketball",
            "league": "nba"
          }
        ]
      }
    """.trimIndent()

    val parsed = EspnExtrasParser.parseTeamSearchResults(sampleJson)
    assertEquals(1, parsed.size)
    val lakers = parsed.first()
    assertEquals("nba_13", lakers.teamKey)
    assertEquals(SportLeague.NBA, lakers.league)
    assertEquals("Los Angeles Lakers", lakers.name)
    assertEquals("LAL", lakers.abbreviation)
    assertEquals("https://a.espncdn.com/i/teamlogos/nba/500/lal.png", lakers.logoUrl)
  }
}
