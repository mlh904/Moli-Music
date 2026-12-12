import com.android.tools.profgen.*;
import com.android.tools.r8.DiagnosticsHandler;
import com.android.tools.r8.retrace.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/** Test-only mutation of copied Profile entries; never writes the input APK. */
public class ProfileMutations {
    public static void main(String[] args) throws Exception {
        if (args[0].equals("guards")) {
            var hrf = HumanReadableProfileKt.HumanReadableProfile(new File(args[1]),
                message -> { throw new IllegalArgumentException(message); });
            String owner = "Lcom/songguomusic/app/SongguoMusicApp;";
            var method = new DexMethod(owner, "a", new DexPrototype("V", List.of()));
            var valid = Retracer.createDefault(ProguardMapProducer.fromString(
                "# {\"id\":\"com.android.tools.r8.mapping\",\"version\":\"2.2\"}\n"
                + "com.songguomusic.app.SongguoMusicApp -> com.songguomusic.app.SongguoMusicApp:\n"
                + "    void onCreate() -> a\n"
                + "      # {\"id\":\"com.android.tools.r8.synthesized\"}\n"), new DiagnosticsHandler() {});
            if (CheckOptimizedProfiles.outsideSourceRule(hrf, Set.of(), method.toString(),
                    List.of(method), valid) != null)
                throw new AssertionError("Synthetic metadata bypassed a valid source rule");
            var unknown = Retracer.createDefault(ProguardMapProducer.fromString(""), new DiagnosticsHandler() {});
            if (CheckOptimizedProfiles.outsideSourceRule(hrf, Set.of(), method.toString(),
                    List.of(method), unknown) != null)
                throw new AssertionError("Unknown mapping bypassed source rule");
            System.out.println("PASS: valid synthetic methods and unknown mappings cannot be exempted.");
            return;
        }
        try (var zip = new ZipFile(args[0]); var output = new ZipOutputStream(new FileOutputStream(args[1]))) {
            var profile = ArtProfileKt.ArtProfile(zip.getInputStream(zip.getEntry("assets/dexopt/baseline.prof")))
                .addMetadata(ArtProfileKt.ArtProfile(zip.getInputStream(zip.getEntry("assets/dexopt/baseline.profm"))),
                    MetadataVersion.V_002);
            var apk = DexDataKt.Apk(new File(args[0]), "");
            int changed = 0;
            for (var entry : profile.getProfileData().entrySet()) {
                String name = entry.getKey().getName().replace('!', ':');
                name = name.substring(name.lastIndexOf(':') + 1);
                if (name.endsWith(".apk")) name = "classes.dex";
                final String dexName = name;
                var dex = apk.getDexes().stream().filter(d -> d.getName().equals(dexName)).findFirst().orElseThrow();
                for (var method : new ArrayList<>(entry.getValue().getMethods().keySet())) {
                    if (dex.getMethodPool$profgen().get(method).toString().equals(args[3])) {
                        if (args[2].equals("remove")) entry.getValue().getMethods().remove(method);
                        else entry.getValue().getMethods().get(method).setFlags(1); // H only: remove S/P.
                        changed++;
                    }
                }
            }
            if (changed != 1) throw new AssertionError("Mutation must target exactly one packaged method: " + changed);
            for (var entry : Collections.list(zip.entries())) {
                output.putNextEntry(new ZipEntry(entry.getName()));
                if (entry.getName().startsWith("assets/dexopt/baseline.prof")) {
                    var bytes = new ByteArrayOutputStream();
                    profile.save(bytes, entry.getName().endsWith(".prof")
                        ? ArtProfileSerializer.V0_1_0_P : ArtProfileSerializer.METADATA_0_0_2);
                    output.write(bytes.toByteArray());
                } else zip.getInputStream(entry).transferTo(output);
                output.closeEntry();
            }
        }
    }
}
