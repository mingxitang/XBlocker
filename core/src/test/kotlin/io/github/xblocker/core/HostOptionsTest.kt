package io.github.xblocker.core

import org.json.JSONObject
import kotlin.test.*

class HostOptionsTest {
    @Test fun optionsSurviveIndependently() {
        val old = ConfigCodec.decode(JSONObject())
        assertTrue(old.autoExpandSpam)
        assertTrue(old.takeOverMediaDownloads)
        for (expand in listOf(false, true)) for (download in listOf(false, true)) {
            val settings = old.copy(autoExpandSpam = expand, takeOverMediaDownloads = download)
            assertEquals(settings, ConfigCodec.decode(ConfigCodec.encode(settings)))
        }
    }
}
