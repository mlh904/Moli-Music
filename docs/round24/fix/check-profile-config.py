#!/usr/bin/env python3
"""Compile/execute the profile DSL fragment with cached AGP APIs; no Gradle build."""
from pathlib import Path
import os
import subprocess
root = Path(__file__).resolve().parents[3]
os.chdir(root)
out=Path('.codex-work/round24-fix-validation')
out.mkdir(parents=True, exist_ok=True)
cache=Path('.codex-work/cache/gradle-user')
gradle=next((cache/'wrapper/dists').glob('gradle-9.7.1-bin/*/gradle-9.7.1'))
cp=':'.join(str(p.resolve()) for p in [*gradle.rglob('*.jar'), *(cache/'caches/modules-2/files-2.1').rglob('*.jar')])
line=next(x.strip() for x in Path('app/build.gradle.kts').read_text().splitlines() if 'sourceSets.getByName("main").baselineProfiles.' in x)
(out/'ProfileConfig.kt').write_text('import org.gradle.api.NamedDomainObjectContainer\nimport com.android.build.api.dsl.AndroidSourceSet\nfun configure(sourceSets: NamedDomainObjectContainer<AndroidSourceSet>) {\n'+line+'\n}\n')
r=subprocess.run(['java','-cp',cp,'org.jetbrains.kotlin.cli.jvm.K2JVMCompiler','-no-stdlib','-no-reflect','-jvm-target','17','-classpath',cp,'-d',str(out),str(out/'ProfileConfig.kt')],stdout=subprocess.PIPE,stderr=subprocess.STDOUT,text=True)
print('Configuration Kotlin compile exit:',r.returncode);print(r.stdout[-2000:])
if r.returncode:raise SystemExit(r.returncode)
source='''import java.io.File;
import java.lang.reflect.Proxy;
import java.nio.file.*;
import java.util.*;
import org.gradle.api.NamedDomainObjectContainer;
import com.android.build.api.dsl.AndroidSourceSet;
import com.android.build.api.dsl.AndroidSourceDirectorySet;
import com.android.tools.profgen.HumanReadableProfileKt;
public class ProfileConfigCheck {
 static List<String> dirs = new ArrayList<>();
 @SuppressWarnings("unchecked")
 static <T> T proxy(Class<T> cls, java.lang.reflect.InvocationHandler handler) {
  return (T) Proxy.newProxyInstance(cls.getClassLoader(), new Class[]{cls}, handler);
 }
 @SuppressWarnings("unchecked")
 public static void main(String[] args) throws Exception {
  var profiles = proxy(AndroidSourceDirectorySet.class, (p,m,a) -> {
   if (!m.getName().equals("setSrcDirs")) throw new AssertionError(m);
   for (Object dir : (Iterable<?>) a[0]) dirs.add(dir.toString());
   return p;
  });
  var main = proxy(AndroidSourceSet.class, (p,m,a) -> {
   if (!m.getName().equals("getBaselineProfiles")) throw new AssertionError(m);
   return profiles;
  });
  var sets = proxy(NamedDomainObjectContainer.class, (p,m,a) -> {
   if (!m.getName().equals("getByName") || !a[0].equals("main")) throw new AssertionError(m);
   return main;
  });
  ProfileConfigKt.configure(sets);
  var files = new TreeSet<Path>();
  for (String dir : dirs) {
   try (var walk = Files.walk(Path.of("app",dir))) {
    walk.filter(Files::isRegularFile).forEach(files::add);
   }
  }
  var expected = new TreeSet<>(List.of(Path.of("app/src/main/profiles/baseline-prof.txt"),Path.of("app/src/main/profiles/startup-prof.txt")));
  if (!files.equals(expected)) throw new AssertionError("Unexpected profile inputs: " + files);
  for (Path path : files) {
   if (HumanReadableProfileKt.HumanReadableProfile(path.toFile(), message -> { throw new IllegalArgumentException(message); }) == null) throw new AssertionError(path);
   System.out.println(path + ": AGP profgen parse OK");
  }
  System.out.println("AGP 9.3.2 DSL configuration compiled and executed; exactly two HRF files selected.");
 }
}
'''
(out/'ProfileConfigCheck.java').write_text(source)
r=subprocess.run(['javac','-proc:none','-cp',str(out)+':'+cp,'-d',str(out),str(out/'ProfileConfigCheck.java')],stdout=subprocess.PIPE,stderr=subprocess.STDOUT,text=True)
print('Harness compile exit:',r.returncode);print(r.stdout[-1500:])
if r.returncode:raise SystemExit(r.returncode)
r=subprocess.run(['java','-cp',str(out)+':'+cp,'ProfileConfigCheck'],stdout=subprocess.PIPE,stderr=subprocess.STDOUT,text=True)
print(r.stdout);raise SystemExit(r.returncode)
