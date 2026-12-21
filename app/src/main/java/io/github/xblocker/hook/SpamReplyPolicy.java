package io.github.xblocker.hook;
import java.util.LinkedHashMap;
import java.util.Locale;

final class SpamReplyPolicy {
    private final LinkedHashMap<String,Long> seen = new LinkedHashMap<>();
    static boolean matches(String type, String action, String label) {
        switch (type) {
            case "SecondRepliesSection": case "ThirdRepliesSection": case "ShowMoreThreadsPrompt":
            case "ShowMoreThreads": case "ShowMore": case "Subbranch": break;
            default: return false;
        }
        String s=(action+" "+label).toLowerCase(Locale.ROOT);
        return s.contains("垃圾信息") || s.contains("垃圾訊息") || s.contains("垃圾消息") || s.contains("垃圾回覆")
            || s.contains("垃圾回复") || s.contains("垃圾內容") || s.contains("垃圾内容") || s.contains("垃圾推文")
            || s.contains("probable spam") || s.contains("possible spam") || s.contains("potential spam")
            || s.contains("likely spam") || s.contains("スパム");
    }
    boolean reserve(String token, long now) {
        if (token==null || token.isEmpty()) return false;
        Long last=seen.get(token);
        if (last!=null && now-last<60000) return false;
        seen.remove(token); seen.put(token,now);
        if (seen.size()>64) seen.remove(seen.keySet().iterator().next());
        return true;
    }
}
