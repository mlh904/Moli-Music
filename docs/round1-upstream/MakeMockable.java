import com.android.builder.testing.MockableJarGenerator;
import java.io.File;
public class MakeMockable {
    public static void main(String[] args) throws Exception {
        new MockableJarGenerator(Boolean.parseBoolean(args[2]))
            .createMockableJar(new File(args[0]), new File(args[1]));
    }
}
