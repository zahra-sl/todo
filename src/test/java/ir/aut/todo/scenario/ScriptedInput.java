package ir.aut.todo.scenario;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.function.Supplier;

class ScriptedInput extends InputStream {

    private static final int END = -1;

    private final Supplier<Optional<String>> lines;
    private byte[] current = new byte[0];
    private int position;

    ScriptedInput(Supplier<Optional<String>> lines) {
        this.lines = lines;
    }

    @Override
    public int read() {
        return prepareLine() ? Byte.toUnsignedInt(current[position++]) : END;
    }

    @Override
    public int read(byte[] target, int offset, int length) {
        if (!prepareLine()) {
            return END;
        }
        int count = Math.min(length, current.length - position);
        System.arraycopy(current, position, target, offset, count);
        position += count;
        return count;
    }

    private boolean prepareLine() {
        if (position < current.length) {
            return true;
        }
        Optional<String> line = lines.get();
        current = line.map(text -> text + "\n").orElse("").getBytes(StandardCharsets.UTF_8);
        position = 0;
        return line.isPresent();
    }
}
