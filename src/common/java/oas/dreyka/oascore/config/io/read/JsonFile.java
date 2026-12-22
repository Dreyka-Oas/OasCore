package oas.dreyka.oascore.config.io.read;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSyntaxException;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import oas.dreyka.oascore.config.io.LoadReport;

/** Turns the bytes of a file into JSON, with a size limit and errors in plain words. */
final class JsonFile {
    private static final int MAX_BYTES = 1 << 20;
    private static final Charset WINDOWS_1252 = Charset.forName("windows-1252");
    private static final byte MARK_HIGH = (byte) 0xFF;
    private static final byte MARK_LOW = (byte) 0xFE;
    private static final Pattern PLACE = Pattern.compile("line (\\d+) column (\\d+)");

    private JsonFile() {
    }

    static JsonElement parse(Path file, List<LoadReport.Problem> problems) throws Unreadable {
        byte[] bytes;
        try (InputStream in = Files.newInputStream(file)) {
            bytes = in.readNBytes(MAX_BYTES + 1);
        } catch (IOException e) {
            throw new Unreadable("it could not be read from the disk");
        }
        if (bytes.length > MAX_BYTES) {
            throw new Unreadable("it is larger than 1 MiB");
        }
        String text = decode(bytes, problems);
        try {
            JsonElement root = FirstKeyTree.read(text, problems);
            problems.addAll(LooseEntries.find(text));
            return root;
        } catch (JsonParseException e) {
            throw new Unreadable(explain(e));
        } catch (IOException | NumberFormatException e) {
            throw new Unreadable(explain(new JsonSyntaxException(e)));
        }
    }

    private static String decode(byte[] bytes, List<LoadReport.Problem> decoding) {
        if (hasUtf16Mark(bytes)) {
            decoding.add(new LoadReport.Problem(LoadReport.Kind.READ_AS_UTF_16, "", ""));
            return new String(bytes, StandardCharsets.UTF_16);
        }
        try {
            return StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
        } catch (CharacterCodingException e) {
            decoding.add(new LoadReport.Problem(LoadReport.Kind.READ_AS_WINDOWS_1252, "", ""));
            return new String(bytes, WINDOWS_1252);
        }
    }

    private static boolean hasUtf16Mark(byte[] bytes) {
        if (bytes.length < 2) {
            return false;
        }
        return bytes[0] == MARK_HIGH && bytes[1] == MARK_LOW || bytes[0] == MARK_LOW && bytes[1] == MARK_HIGH;
    }

    private static String explain(JsonParseException failure) {
        Matcher place = PLACE.matcher(String.valueOf(failure.getMessage()));
        String where = place.find() ? " near line " + place.group(1) + ", column " + place.group(2) : "";
        if (failure.getCause() instanceof EOFException) {
            return "it ends before every bracket is closed" + where;
        }
        return "it is not valid JSON" + where + ", often a comma, a quote or a bracket missing just before";
    }

    static final class Unreadable extends Exception {
        Unreadable(String reason) {
            super(reason, null, false, false);
        }
    }
}
