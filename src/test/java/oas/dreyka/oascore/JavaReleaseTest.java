package oas.dreyka.oascore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Checks that the mod is compiled for the Java release it declares. */
class JavaReleaseTest {
    private static final String JAVA_RELEASE_PROPERTY = "oascore.javaRelease";
    private static final String OWN_CLASS_FILE = "OasCoreMod.class";
    private static final int CLASS_FILE_MAJOR_OFFSET = 44;

    @Test
    void modClassesAreCompiledForTheRelease() throws IOException {
        assertEquals(buildRelease(), classFileRelease(OWN_CLASS_FILE));
    }

    @Test
    void testsRunOnTheRelease() {
        assertEquals(buildRelease(), Runtime.version().feature());
    }

    @Test
    void modDeclaresTheReleaseItIsCompiledFor() throws IOException {
        assertEquals(">=" + classFileRelease(OWN_CLASS_FILE), ownMetadata().getAsJsonObject("depends").get("java").getAsString());
    }

    @Test
    void metadataWithoutAnIdIsSkipped() throws IOException {
        JsonObject standIn = JsonParser.parseString("{\"schemaVersion\": 1}").getAsJsonObject();
        JsonObject own = JsonParser.parseString("{\"schemaVersion\": 1, \"id\": \"oascore\"}").getAsJsonObject();

        assertSame(own, metadataWithId(List.of(standIn, own), "oascore"));
    }

    @Test
    void missingClassFileIsNamed() {
        IOException missing = assertThrows(IOException.class, () -> classFileRelease("Missing.class"));

        assertEquals("Missing.class is not next to OasCoreMod on the test classpath", missing.getMessage());
    }

    private static int buildRelease() {
        String release = System.getProperty(JAVA_RELEASE_PROPERTY);
        assertNotNull(release, "the test task sets no " + JAVA_RELEASE_PROPERTY);
        return Integer.parseInt(release);
    }

    private static JsonObject ownMetadata() throws IOException {
        List<JsonObject> candidates = new ArrayList<>();
        for (URL url : Collections.list(OasCoreMod.class.getClassLoader().getResources("fabric.mod.json"))) {
            try (Reader reader = new InputStreamReader(url.openStream(), StandardCharsets.UTF_8)) {
                candidates.add(JsonParser.parseReader(reader).getAsJsonObject());
            }
        }
        return metadataWithId(candidates, "oascore");
    }

    private static JsonObject metadataWithId(List<JsonObject> candidates, String id) throws IOException {
        for (JsonObject metadata : candidates) {
            JsonElement modId = metadata.get("id");
            if (modId != null && id.equals(modId.getAsString())) {
                return metadata;
            }
        }
        throw new IOException("no fabric.mod.json with id " + id + " on the test classpath");
    }

    private static int classFileRelease(String classFile) throws IOException {
        try (InputStream stream = OasCoreMod.class.getResourceAsStream(classFile)) {
            if (stream == null) {
                throw new IOException(classFile + " is not next to OasCoreMod on the test classpath");
            }
            DataInputStream data = new DataInputStream(stream);
            data.readInt();
            data.readUnsignedShort();
            return data.readUnsignedShort() - CLASS_FILE_MAJOR_OFFSET;
        }
    }
}
