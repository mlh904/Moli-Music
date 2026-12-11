import java.io.*;
import java.lang.reflect.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import java.util.zip.*;

/** Independent oracle: fail on conversion errors; never use the app's graceful fallback. */
public final class OpenccResourceProbe {
    private static final String OMIT = "nlp/word_freq_dict.txt";

    private static final class ProbeLoader extends URLClassLoader {
        final Set<String> resources = new TreeSet<>();
        ProbeLoader(URL[] urls) { super(urls, ClassLoader.getPlatformClassLoader()); }
        @Override public URL getResource(String name) {
            if (!name.endsWith(".class")) resources.add(name);
            return super.getResource(name);
        }
        @Override public InputStream getResourceAsStream(String name) {
            if (!name.endsWith(".class")) resources.add(name);
            return super.getResourceAsStream(name);
        }
    }

    private static String digest(ProbeLoader loader, Collection<String> samples) throws Exception {
        Thread.currentThread().setContextClassLoader(loader);
        MessageDigest hash = MessageDigest.getInstance("SHA-256");
        for (String name : List.of("ZhConverterUtil", "ZhTwConverterUtil")) {
            Class<?> converter = loader.loadClass("com.github.houbb.opencc4j.util." + name);
            for (String operation : List.of("toSimple", "toTraditional")) {
                Method method = converter.getMethod(operation, String.class);
                for (String sample : samples) {
                    String converted = (String) method.invoke(null, sample);
                    hash.update(converted.getBytes(StandardCharsets.UTF_8));
                    hash.update((byte) 0);
                }
            }
        }
        return HexFormat.of().formatHex(hash.digest());
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 4) throw new IllegalArgumentException("opencc.jar heaven.jar nlp-common.jar output-dir");
        Path output = Paths.get(args[3]);
        Files.createDirectories(output);
        Path stripped = output.resolve("nlp-common-without-word-frequency.jar");
        try (ZipFile source = new ZipFile(args[2]); ZipOutputStream target = new ZipOutputStream(Files.newOutputStream(stripped))) {
            for (ZipEntry entry : Collections.list(source.entries())) {
                if (entry.getName().equals(OMIT)) continue;
                target.putNextEntry(new ZipEntry(entry.getName()));
                source.getInputStream(entry).transferTo(target);
                target.closeEntry();
            }
        }
        TreeSet<String> samples = new TreeSet<>();
        int dictionaryFiles = 0;
        try (ZipFile jar = new ZipFile(args[0])) {
            for (ZipEntry entry : Collections.list(jar.entries())) {
                if (!entry.getName().startsWith("data/dictionary/") || !entry.getName().endsWith(".txt")) continue;
                dictionaryFiles++;
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(jar.getInputStream(entry), StandardCharsets.UTF_8))) {
                    for (String line; (line = reader.readLine()) != null;) {
                        if (!line.startsWith("#")) samples.addAll(Arrays.asList(line.trim().split("\\s+")));
                    }
                }
            }
        }
        samples.addAll(List.of("", "測試", "茉莉音樂 私人雷達 每日推薦", "乾杯！乾隆與乾坤，發現頭髮、著作、音樂庫。", "滑鼠、軟體、程式、網路與著作權", "中国重庆头发 干杯音乐 后来云云", "ASCII 123 🎵 𠮷野家"));
        MessageDigest sampleHash = MessageDigest.getInstance("SHA-256");
        for (String sample : samples) { sampleHash.update(sample.getBytes(StandardCharsets.UTF_8)); sampleHash.update((byte) 0); }
        URL opencc = Paths.get(args[0]).toUri().toURL();
        URL heaven = Paths.get(args[1]).toUri().toURL();
        String before, after;
        Set<String> originalResources, strippedResources;
        try (ProbeLoader original = new ProbeLoader(new URL[]{opencc, heaven, Paths.get(args[2]).toUri().toURL()});
             ProbeLoader reduced = new ProbeLoader(new URL[]{opencc, heaven, stripped.toUri().toURL()})) {
            before = digest(original, samples); after = digest(reduced, samples);
            originalResources = original.resources; strippedResources = reduced.resources;
        }
        if (!before.equals(after)) throw new AssertionError("Conversion output changed");
        if (originalResources.contains(OMIT) || strippedResources.contains(OMIT)) throw new AssertionError("Excluded dictionary was requested");
        System.out.println("dictionary_files=" + dictionaryFiles);
        System.out.println("unique_samples=" + samples.size());
        System.out.println("conversion_calls_per_variant=" + samples.size() * 4);
        System.out.println("sample_sha256=" + HexFormat.of().formatHex(sampleHash.digest()));
        System.out.println("original_output_sha256=" + before);
        System.out.println("stripped_output_sha256=" + after);
        System.out.println("original_resource_requests=" + originalResources);
        System.out.println("stripped_resource_requests=" + strippedResources);
        System.out.println("word_frequency_requested=false");
        System.out.println("conversion_exceptions=0");
        System.out.println("PASS");
    }
}
