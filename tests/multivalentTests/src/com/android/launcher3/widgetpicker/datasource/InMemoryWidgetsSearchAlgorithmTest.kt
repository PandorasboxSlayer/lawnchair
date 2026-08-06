package com.android.launcher3.widgetpicker.datasource

import com.android.launcher3.widgetpicker.shared.model.WidgetApp
import com.android.launcher3.widgetpicker.shared.model.WidgetAppId
import com.android.launcher3.widgetpicker.shared.model.PickableWidget
import com.android.launcher3.widgetpicker.shared.model.WidgetId
import com.android.launcher3.widgetpicker.shared.model.WidgetInfo
import com.android.launcher3.widgetpicker.shared.model.WidgetSizeInfo
import android.content.ComponentName
import android.os.UserHandle
import android.appwidget.AppWidgetProviderInfo
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.coroutines.CoroutineContext

@RunWith(RobolectricTestRunner::class)
class InMemoryWidgetsSearchAlgorithmTest {

    private lateinit var searchAlgorithm: InMemoryWidgetSearchAlgorithm
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        searchAlgorithm = InMemoryWidgetSearchAlgorithm(testDispatcher)
    }

    private fun createWidgetApp(
        appName: String,
        widgets: List<Pair<String, String?>> // Pair of label and description
    ): WidgetApp {
        val constr = UserHandle::class.java.getDeclaredConstructor(Int::class.java)
        constr.isAccessible = true
        val userHandle = constr.newInstance(0)

        val appId = WidgetAppId(packageName = "com.test.$appName", category = null, userHandle = userHandle)
        return WidgetApp(
            id = appId,
            title = appName,
            widgets = widgets.mapIndexed { index, (label, desc) ->
                PickableWidget(
                    id = WidgetId(ComponentName("com.test.$appName", "Widget$index"), userHandle),
                    appId = appId,
                    label = label,
                    description = desc,
                    widgetInfo = WidgetInfo.AppWidgetInfo(AppWidgetProviderInfo()),
                    sizeInfo = WidgetSizeInfo(1, 1, 100, 100, 1, 1, 100, 100)
                )
            }
        )
    }

    @Test
    fun searchWidgets_exactMatchRanksHigherThanPrefixMatch() = runTest(testDispatcher) {
        val corpus = listOf(
            createWidgetApp("App1", listOf(Pair("Weather", null))),
            createWidgetApp("App2", listOf(Pair("Wea", null)))
        )

        val results = searchAlgorithm.searchWidgets("Wea", corpus)

        assertThat(results.size).isEqualTo(2)
        assertThat(results[0].title.toString()).isEqualTo("App2")
        assertThat(results[1].title.toString()).isEqualTo("App1")
    }

    @Test
    fun searchWidgets_prefixMatchRanksHigherThanNoMatch() = runTest(testDispatcher) {
        val corpus = listOf(
            createWidgetApp("App1", listOf(Pair("Weather", null))),
            createWidgetApp("App2", listOf(Pair("Calendar", null)))
        )

        val results = searchAlgorithm.searchWidgets("Wea", corpus)

        assertThat(results.size).isEqualTo(1)
        assertThat(results[0].title.toString()).isEqualTo("App1")
    }

    @Test
    fun searchWidgets_calculatesScoreCorrectlyForTitleLabelAndDescription() = runTest(testDispatcher) {
        val corpus = listOf(
            createWidgetApp("TargetApp", listOf(Pair("OtherLabel", "OtherDesc"))), // App title exact: 2 * 12 = 24
            createWidgetApp("OtherApp", listOf(Pair("TargetApp", "OtherDesc"))),   // Label exact: 2 * 3 = 6
            createWidgetApp("AnotherApp", listOf(Pair("OtherLabel", "TargetApp"))) // Desc exact: 2 * 1 = 2
        )

        val results = searchAlgorithm.searchWidgets("targetapp", corpus)

        assertThat(results.size).isEqualTo(3)
        assertThat(results[0].title.toString()).isEqualTo("TargetApp")
        assertThat(results[1].title.toString()).isEqualTo("OtherApp")
        assertThat(results[2].title.toString()).isEqualTo("AnotherApp")
    }
}
