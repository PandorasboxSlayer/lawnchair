package com.android.launcher3.deviceprofile

import android.graphics.Point
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.android.launcher3.Utilities
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AllAppsProfileTest {

    @Test
    fun autoResizeAllAppsCells_calculatesCorrectCellHeight() {
        // Setup initial AllAppsProfile with arbitrary values
        val iconSizePx = 60
        val iconDrawablePaddingPx = 10
        val iconTextSizePx = 14f
        val maxAllAppsTextLineCount = 2

        val initialProfile = AllAppsProfile(
            borderSpacePx = Point(0, 0),
            cellHeightPx = 0, // This will be recalculated
            iconSizePx = iconSizePx,
            iconTextSizePx = iconTextSizePx,
            iconDrawablePaddingPx = iconDrawablePaddingPx,
            maxAllAppsTextLineCount = maxAllAppsTextLineCount,
            cellWidthPx = 100
        )

        // Calculate expected cell height based on the logic in autoResizeAllAppsCells
        val expectedTextHeight = Utilities.calculateTextHeight(iconTextSizePx) * maxAllAppsTextLineCount
        val expectedCellHeight = iconSizePx + iconDrawablePaddingPx + expectedTextHeight + (expectedTextHeight * 2)

        // Perform the resizing
        val resizedProfile = AllAppsProfile.autoResizeAllAppsCells(initialProfile)

        // Assert that the new cell height matches the expected calculation
        assertThat(resizedProfile.cellHeightPx).isEqualTo(expectedCellHeight)

        // Assert that other properties remain unchanged
        assertThat(resizedProfile.iconSizePx).isEqualTo(initialProfile.iconSizePx)
        assertThat(resizedProfile.iconDrawablePaddingPx).isEqualTo(initialProfile.iconDrawablePaddingPx)
        assertThat(resizedProfile.iconTextSizePx).isEqualTo(initialProfile.iconTextSizePx)
        assertThat(resizedProfile.maxAllAppsTextLineCount).isEqualTo(initialProfile.maxAllAppsTextLineCount)
        assertThat(resizedProfile.borderSpacePx).isEqualTo(initialProfile.borderSpacePx)
        assertThat(resizedProfile.cellWidthPx).isEqualTo(initialProfile.cellWidthPx)
    }
}
