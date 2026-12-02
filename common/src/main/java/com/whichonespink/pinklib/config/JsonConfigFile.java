package com.whichonespink.pinklib.config;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import com.whichonespink.pinklib.io.AtomicFileWriter;
import com.whichonespink.pinklib.platform.PinkPlatform;

/**
 * Loads and validates JSON configuration with backup recovery and validated defaults.
 * Invalid files remain untouched during recovery; explicit saves preserve the previous file as a backup.
 */
public final class JsonConfigFile<T> {

    private static final Gson DEFAULT_GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private final Path file;
    private final Path backupFile;
    private final Type type;
    private final Supplier<T> defaults;
    private final UnaryOperator<T> validator;
    private final Gson gson;

    public JsonConfigFile(Path file, Type type, Supplier<T> defaults, UnaryOperator<T> validator) {

        this(file, type, defaults, validator, DEFAULT_GSON);
    }

    public JsonConfigFile(Path file, Type type, Supplier<T> defaults, UnaryOperator<T> validator, Gson gson) {

        this.file = Objects.requireNonNull(file, "file").toAbsolutePath().normalize();
        this.backupFile = this.file.resolveSibling(this.file.getFileName() + ".bak");
        this.type = Objects.requireNonNull(type, "type");
        this.defaults = Objects.requireNonNull(defaults, "defaults");
        this.validator = Objects.requireNonNull(validator, "validator");
        this.gson = Objects.requireNonNull(gson, "gson");
    }

    public static <T> JsonConfigFile<T> forMod(String modId, String filename, Class<T> type,
                                               Supplier<T> defaults, UnaryOperator<T> validator) {

        if (modId == null || modId.isBlank() || filename == null || filename.isBlank()) {
            throw new IllegalArgumentException("Mod ID and config filename cannot be blank");
        }

        Path file = PinkPlatform.configDirectory().resolve(modId).resolve(filename);
        return new JsonConfigFile<>(file, type, defaults, validator);
    }

    public synchronized ConfigLoadResult<T> load() {

        if (!Files.exists(file)) {
            T value = validatedDefault();
            try {
                save(value);
                return new ConfigLoadResult<>(value, true, null);
            }
            catch (IOException exception) {
                return new ConfigLoadResult<>(value, true,
                    "Could not create config file " + file + ": " + exception.getMessage());
            }
        }

        try {
            return new ConfigLoadResult<>(read(file), false, null);
        }
        catch (IOException | JsonParseException | IllegalArgumentException primaryFailure) {
            if (Files.exists(backupFile)) {
                try {
                    T recovered = read(backupFile);
                    return new ConfigLoadResult<>(recovered, false,
                        "Recovered " + file.getFileName() + " from its backup; the primary file was left untouched.");
                }
                catch (IOException | JsonParseException | IllegalArgumentException ignored) {
                    // Report the primary problem and use validated defaults below.
                }
            }

            return new ConfigLoadResult<>(validatedDefault(), true,
                "Could not load " + file.getFileName() + "; using defaults without overwriting the invalid file: "
                    + primaryFailure.getMessage());
        }
    }

    public synchronized void save(T value) throws IOException {

        T validated = validate(value);
        Files.createDirectories(file.getParent());
        String serialized = gson.toJson(validated, type);
        if (Files.exists(file)) {
            Files.copy(file, backupFile, StandardCopyOption.REPLACE_EXISTING);
        }

        AtomicFileWriter.writeUtf8(file, serialized);
    }

    public Path file() {

        return file;
    }

    public Path backupFile() {

        return backupFile;
    }

    private T read(Path source) throws IOException {

        T decoded = gson.fromJson(Files.readString(source, StandardCharsets.UTF_8), type);
        if (decoded == null) {
            throw new JsonParseException("Config document was null");
        }

        return validate(decoded);
    }

    private T validatedDefault() {

        return validate(Objects.requireNonNull(defaults.get(), "defaults returned null"));
    }

    private T validate(T value) {

        return Objects.requireNonNull(validator.apply(Objects.requireNonNull(value, "value")), "validator returned null");
    }
}
