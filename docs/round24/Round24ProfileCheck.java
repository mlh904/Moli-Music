import com.android.tools.profgen.HumanReadableProfileKt;
import java.io.File;
public class Round24ProfileCheck {
 public static void main(String[] args) {
  for (String file : args) {
   var result = HumanReadableProfileKt.HumanReadableProfile(new File(file), message -> { throw new IllegalArgumentException(message); });
   if (result == null) throw new IllegalArgumentException("Profile parse failed");
   System.out.println(file + ": AGP profgen parse OK");
  }
 }
}
