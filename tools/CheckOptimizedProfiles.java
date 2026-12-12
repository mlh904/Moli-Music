import com.android.tools.profgen.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipFile;

/** Uses the build's cached AGP profgen, with the matching R8 map for minified DEX. */
public class CheckOptimizedProfiles {
    static Map<String, Set<Character>> rules(String dump) {
        var result = new HashMap<String, Set<Character>>();
        for (String line : dump.split("\\R")) {
            if (line.isBlank() || line.startsWith("#")) continue;
            int start = line.indexOf('L');
            if (start < 0) throw new IllegalArgumentException("Invalid profile dump");
            var flags = result.computeIfAbsent(line.substring(start), k -> new HashSet<>());
            for (char flag : line.substring(0, start).toCharArray()) flags.add(flag);
        }
        return result;
    }

    public static void main(String[] args) throws Exception {
        var apkFile = new File(args[0]);
        var apk = DexDataKt.Apk(apkFile, "");
        var mapping = args.length > 3 ? ObfuscationMapKt.ObfuscationMap(new File(args[3]))
            : ObfuscationMap.Companion.getEmpty();
        ArtProfile packaged;
        try (var zip = new ZipFile(apkFile);
             var baseline = zip.getInputStream(zip.getEntry("assets/dexopt/baseline.prof"));
             var metadata = zip.getInputStream(zip.getEntry("assets/dexopt/baseline.profm"))) {
            packaged = ArtProfileKt.ArtProfile(baseline).addMetadata(
                ArtProfileKt.ArtProfile(metadata), MetadataVersion.V_002);
        }
        if (packaged.getProfileData().isEmpty()) throw new IllegalStateException("Empty compiled profile");
        for (var dex : packaged.getProfileData().keySet()) {
            String name = dex.getName().replace('!', ':');
            name = name.substring(name.lastIndexOf(':') + 1);
            if (name.endsWith(".apk")) name = "classes.dex";
            final String entry = name;
            var actual = apk.getDexes().stream().filter(d -> d.getName().equals(entry)).findFirst().orElseThrow();
            if (dex.getDexChecksum() != actual.getDexChecksum())
                throw new IllegalStateException("Profile/DEX checksum mismatch: " + entry);
        }
        var dump = new StringBuilder();
        ProfileDumperKt.dumpProfile(dump, packaged, apk, mapping, true);
        var actual = rules(dump.toString());
        int matched = 0;
        for (int i = 1; i < 3; i++) {
            var hrf = HumanReadableProfileKt.HumanReadableProfile(new File(args[i]),
                message -> { throw new IllegalArgumentException(message); });
            if (hrf == null) throw new IllegalStateException("Invalid HRF");
            var expected = ArtProfileKt.ArtProfile(hrf, mapping, apk);
            var expectedDump = new StringBuilder();
            ProfileDumperKt.dumpProfile(expectedDump, expected, apk, mapping, true);
            var expectedRules = rules(expectedDump.toString());
            // Every resolved source rule must survive in the packaged profile,
            // including the exact startup classes/onCreate methods and S flags.
            if (expectedRules.isEmpty()) throw new IllegalStateException("HRF matches no DEX rules");
            if (Path.of(args[i]).getFileName().toString().equals("startup-prof.txt")) {
                for (String descriptor : List.of(
                    "Lcom/songguomusic/app/SongguoMusicApp;",
                    "Lcom/songguomusic/app/MainActivity;",
                    "Lcom/songguomusic/app/SongguoMusicApp;->onCreate()V",
                    "Lcom/songguomusic/app/MainActivity;->onCreate(Landroid/os/Bundle;)V")) {
                    if (!expectedRules.containsKey(descriptor))
                        throw new IllegalStateException("Startup class/method missing from DEX: " + descriptor);
                }
            }
            for (var rule : expectedRules.entrySet()) {
                var flags = actual.get(rule.getKey());
                if (flags == null || !flags.containsAll(rule.getValue()))
                    throw new IllegalStateException("Source rule/flags missing from packaged profile: " + rule.getKey());
            }
            matched += expectedRules.size();
        }
        System.out.println("PASS: compiled baseline.prof/profm match APK DEX checksums and " + matched
            + " resolved Baseline/Startup rules with source names and flags; mapping-aware verification.");
    }
}
