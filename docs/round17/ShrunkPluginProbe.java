import com.songguomusic.app.data.plugins.*;
import kotlinx.serialization.json.Json;

/** 独立 R8 后的真实序列化器运行探针，不启动 Android/WebView。 */
public final class ShrunkPluginProbe {
    public static void main(String[] args) {
        String source = "{\"manifest\":{\"id\":\"probe.qishui\",\"name\":\"汽水探针\",\"version\":\"1\",\"main\":\"assets/nested/index.js\",\"permissions\":{\"network\":[\"https://example.invalid\"],\"process\":[]},\"settings\":[{\"key\":\"quality\",\"default\":\"lossless\"}],\"navigation\":[{\"page\":\"login\",\"title\":\"登录\"}],\"requestHeaders\":{\"Cookie\":\"x\"}},\"enabled\":true,\"capabilities\":[\"search\",\"playback\"],\"contentHash\":\"abc\"}";
        var serializer = InstalledMusicPlugin.Companion.serializer();
        var decoded = Json.Default.decodeFromString(serializer, source);
        if (!decoded.getManifest().getId().equals("probe.qishui")
                || !decoded.getManifest().getMain().equals("assets/nested/index.js")
                || !decoded.getEnabled() || !decoded.getCapabilities().contains("playback")
                || !decoded.getManifest().getSettings().get(0).getKey().equals("quality")
                || !decoded.getManifest().getNavigation().get(0).getPage().equals("login")) {
            throw new AssertionError("插件清单字段缺失");
        }
        var encoded = Json.Default.encodeToString(serializer, decoded);
        if (!decoded.equals(Json.Default.decodeFromString(serializer, encoded))) {
            throw new AssertionError("插件缓存往返失败");
        }
        System.out.println("R8 后插件清单/设置/导航/权限/动态 main/缓存 round trip：通过");
    }
}
