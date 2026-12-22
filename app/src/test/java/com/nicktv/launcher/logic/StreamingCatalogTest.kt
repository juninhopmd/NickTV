package com.nicktv.launcher.logic

import org.junit.Assert.*
import org.junit.Test

class StreamingCatalogTest {
    @Test fun sixDistinctTvServices() {
        assertEquals(listOf("Netflix", "Prime Video", "Disney+", "Globoplay", "Apple TV", "YouTube"),
            StreamingCatalog.services.map { it.label })
        assertEquals(6, StreamingCatalog.services.map { it.tvPackage }.toSet().size)
    }

    @Test fun installedTvAppWinsAndMissingAppsStayMissing() {
        val netflix = StreamingCatalog.services.first()
        assertEquals("com.netflix.ninja", netflix.installedPackage(setOf("com.netflix.mediaclient", "com.netflix.ninja")))
        assertEquals("com.netflix.mediaclient", netflix.installedPackage(setOf("com.netflix.mediaclient")))
        assertNull(netflix.installedPackage(setOf("com.google.play")))
    }

    @Test fun onlyYouTubeCanUseOfficialWebRoute() {
        val web = StreamingCatalog.services.filter { StreamingCatalog.usesWeb(it, true) }
        assertEquals(listOf("YouTube"), web.map { it.label })
        assertTrue(StreamingCatalog.services.none { StreamingCatalog.usesWeb(it, false) })
        assertEquals("https://www.youtube.com", StreamingCatalog.YOUTUBE_WEB)
        assertEquals("com.android.chrome", StreamingCatalog.CHROME)
    }

    @Test fun extrasArePlayInstalledAndNeverOtherLaunchers() {
        val store = StreamingCatalog.PLAY_STORE
        assertTrue(StreamingCatalog.showExtra("com.example.player", store, emptySet()))
        assertFalse(StreamingCatalog.showExtra("com.example.player", null, emptySet()))
        assertFalse(StreamingCatalog.showExtra("com.example.player", "com.google.play", emptySet()))
        assertFalse(StreamingCatalog.showExtra("com.example.home", store, setOf("com.example.home")))
        assertFalse(StreamingCatalog.showExtra("com.tvlauncher", store, emptySet()))
        assertFalse(StreamingCatalog.showExtra("com.nicktv.launcher.preview", store, emptySet()))
        assertFalse(StreamingCatalog.showExtra("com.netflix.ninja", store, emptySet()))
        assertFalse(StreamingCatalog.showExtra(store, store, emptySet()))
    }
}
