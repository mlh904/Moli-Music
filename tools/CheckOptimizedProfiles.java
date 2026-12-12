import com.android.tools.profgen.*;
import com.android.tools.r8.DiagnosticsHandler;
import com.android.tools.r8.references.Reference;
import com.android.tools.r8.retrace.ProguardMapProducer;
import com.android.tools.r8.retrace.PartitionMappingSupplier;
import com.android.tools.r8.retrace.Retracer;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipFile;

/** Uses the build's cached AGP profgen, with the matching R8 map for minified DEX. */
public class CheckOptimizedProfiles {
    /** Profgen does not fully retrace qualified owners/residual signatures after R8 merging.
     * Only exempt a wildcard match when R8 positively identifies ALL original methods
     * and none matches this source HRF. Unknown mappings and explicit rules fail closed.
     * A synthetic name/access flag alone is never sufficient evidence for an exemption.
     */
    static String outsideSourceRule(HumanReadableProfile hrf, Set<String> exactRules,
                                   String descriptor, List<DexMethod> methods, Retracer retracer) {
        if (retracer == null || exactRules.contains(descriptor) || methods == null || methods.isEmpty())
            return null;
        var origins = new TreeSet<String>();
        for (var method : methods) {
            var reference = Reference.methodFromDescriptor(method.getParent(), method.getName(),
                "(" + method.getParameters() + ")" + method.getReturnType());
            var elements = retracer.retraceMethod(reference).stream().toList();
            if (elements.isEmpty()) return null;
            for (var element : elements) {
                var original = element.getRetracedMethod();
                if (element.isUnknown() || !original.isKnown()) return null;
                var source = original.asKnown().getMethodReference();
                var dexMethod = new DexMethod(source.getHolderClass().getDescriptor(),
                    source.getMethodName(), new DexPrototype(
                        source.getReturnType() == null ? "V" : source.getReturnType().getDescriptor(),
                        source.getFormalTypes().stream().map(t -> t.getDescriptor()).toList()));
                if (hrf.match$profgen(dexMethod) != 0) return null;
                origins.add(dexMethod.toString());
            }
        }
        return String.join(", ", origins);
    }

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
        var methodsBySource = new HashMap<String, List<DexMethod>>();
        for (var dex : apk.getDexes()) {
            for (int index : dex.getDefinedMethods$profgen()) {
                var method = dex.getMethodPool$profgen().get(index);
                methodsBySource.computeIfAbsent(mapping.deobfuscate$profgen(method).toString(),
                    key -> new ArrayList<>()).add(method);
            }
        }
        int matched = 0, exempted = 0;
        for (int i = 1; i < 3; i++) {
            Retracer retracer = null; // Load R8 metadata only if a mismatch needs proof.
            var hrf = HumanReadableProfileKt.HumanReadableProfile(new File(args[i]),
                message -> { throw new IllegalArgumentException(message); });
            if (hrf == null) throw new IllegalStateException("Invalid HRF");
            var exactDump = new StringBuilder();
            hrf.printExact(exactDump);
            var exactRules = rules(exactDump.toString()).keySet();
            var expected = ArtProfileKt.ArtProfile(hrf, mapping, apk);
            var expectedDump = new StringBuilder();
            ProfileDumperKt.dumpProfile(expectedDump, expected, apk, mapping, true);
            var expectedRules = rules(expectedDump.toString());
            // Every valid resolved source rule must survive in the packaged profile,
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
                if (flags == null || !flags.containsAll(rule.getValue())) {
                    if (retracer == null && args.length > 3) {
                        var path = Path.of(args.length > 4 ? args[4] : args[3]);
                        var diagnostics = new DiagnosticsHandler() {};
                        if (path.getFileName().toString().endsWith(".prt")) {
                            // The partition METADATA carries the mapping version needed for
                            // residual signatures. Concatenating partitions alone loses it.
                            var supplier = PartitionMappingSupplier.fromPath(path);
                            for (var candidate : expectedRules.entrySet()) {
                                var present = actual.get(candidate.getKey());
                                if (present != null && present.containsAll(candidate.getValue())) continue;
                                for (var method : methodsBySource.getOrDefault(candidate.getKey(), List.of()))
                                    supplier.registerClassUse(diagnostics,
                                        Reference.classFromDescriptor(method.getParent()));
                            }
                            retracer = supplier.createRetracer(diagnostics);
                        } else {
                            retracer = Retracer.createDefault(ProguardMapProducer.fromPath(path), diagnostics);
                        }
                    }
                    var origins = outsideSourceRule(hrf, exactRules, rule.getKey(),
                        methodsBySource.get(rule.getKey()), retracer);
                    if (origins != null) {
                        System.out.println("EXEMPT: " + Path.of(args[i]).getFileName() + ": "
                            + rule.getKey() + "; R8 original outside source HRF: " + origins);
                        exempted++;
                        continue;
                    }
                    throw new IllegalStateException("Source rule/flags missing from packaged profile: " + rule.getKey());
                }
                matched++;
            }
        }
        System.out.println("PASS: compiled baseline.prof/profm match APK DEX checksums and " + matched
            + " valid resolved Baseline/Startup rules with source names and flags; " + exempted
            + " R8-proven wildcard overmatches exempted; mapping-aware verification.");
    }
}
