package com.example

import android.content.Context
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.core.LevelData
import com.example.core.LevelRepository
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Echo Shadow", appName)
    }

    @Test
    fun `levelData json roundTrip preserves schema`() {
        for (original in LevelRepository.defaultLevels) {
            val json = original.toJsonString()
            val parsed = LevelData.fromJsonString(json).getOrThrow()
            assertEquals(original.id, parsed.id)
            assertEquals(original.worldId, parsed.worldId)
            assertEquals(original.name, parsed.name)
            assertEquals(original.shadowMaxSteps, parsed.shadowMaxSteps)
            assertEquals(original.start, parsed.start)
            assertEquals(original.goal, parsed.goal)
            assertEquals(original.roads, parsed.roads)
            assertEquals(original.ladders, parsed.ladders)
            assertEquals(original.pressurePlates, parsed.pressurePlates)
            assertEquals(original.inactiveRoads, parsed.inactiveRoads)
            assertEquals(original.oneWayTiles, parsed.oneWayTiles)
            assertEquals(original.ladderSegments, parsed.ladderSegments)
            assertEquals(original.teleports, parsed.teleports)
        }
    }

    @Test
    fun `mainActivity launches and renders all 15 levels without crashing`() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("echo_grid_canvas").assertExists()
        composeTestRule.onNodeWithTag("dpad_right").performClick()
        composeTestRule.waitForIdle()

        // Cycle through all 15 levels via next_level_button and verify UI renders cleanly
        repeat(15) {
            composeTestRule.onNodeWithTag("next_level_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("echo_grid_canvas").assertExists()
        }
    }
}
