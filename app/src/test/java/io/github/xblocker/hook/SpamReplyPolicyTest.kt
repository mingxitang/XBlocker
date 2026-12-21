package io.github.xblocker.hook

import org.junit.Assert.*
import org.junit.Test

class SpamReplyPolicyTest {
    @Test fun requiresReplyCursorAndSpamText() {
        for (text in listOf("显示可能的垃圾信息", "可能的垃圾訊息", "Show probable spam", "スパム")) {
            assertTrue(SpamReplyPolicy.matches("ShowMoreThreads", text, null))
            assertTrue(SpamReplyPolicy.matches("ThirdRepliesSection", null, text))
            assertFalse(SpamReplyPolicy.matches("Bottom", text, null))
        }
        assertFalse(SpamReplyPolicy.matches("ShowMoreThreads", "显示更多回复", null))
        assertFalse(SpamReplyPolicy.matches("ShowMoreThreads", null, null))
    }

    @Test fun suppressesRecompositionForOneMinutePerCursor() {
        val policy = SpamReplyPolicy()
        assertFalse(policy.reserve(null, 0))
        assertTrue(policy.reserve("a", 0))
        assertTrue(policy.reserve("b", 10))
        assertFalse(policy.reserve("a", 59999))
        assertTrue(policy.reserve("a", 60000))
    }
}
