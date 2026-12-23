package com.github.cardforge.maven.plugins.android.phase08preparepackage;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.jar.JarFile;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;

final class DesugarSupport {
    static final String CONFIGURATION_ENTRY = "META-INF/desugar/d8/desugar.json";
    private static final Pattern DEX_NAME = Pattern.compile("classes([2-9]|[1-9][0-9]+)?\\.dex");

    private DesugarSupport() {
    }

    // D8 and L8 take the json file, which ships inside the configuration jar
    static File extractConfiguration(File configurationJar, File outputDirectory) throws IOException {
        try (JarFile jar = new JarFile(configurationJar)) {
            final ZipEntry entry = jar.getEntry(CONFIGURATION_ENTRY);
            if (entry == null) {
                throw new IOException(CONFIGURATION_ENTRY + " not found in " + configurationJar);
            }
            Files.createDirectories(outputDirectory.toPath());
            final File json = new File(outputDirectory, "desugar.json");
            try (InputStream in = jar.getInputStream(entry)) {
                Files.copy(in, json.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            return json;
        }
    }

    static List<String> l8Arguments(File configuration, File androidJar, File libraryJar, int minApi,
                                    String keepRules, File outputDirectory) {
        final List<String> arguments = new ArrayList<>();
        arguments.add("--release");
        arguments.add("--min-api");
        arguments.add(String.valueOf(minApi));
        arguments.add("--desugared-lib");
        arguments.add(configuration.getAbsolutePath());
        arguments.add("--lib");
        arguments.add(androidJar.getAbsolutePath());
        // without keep rules L8 keeps the whole library
        if (keepRules != null) {
            arguments.add("--pg-conf");
            arguments.add(keepRules);
        }
        arguments.add("--output");
        arguments.add(outputDirectory.getAbsolutePath());
        arguments.add(libraryJar.getAbsolutePath());
        return arguments;
    }

    static String dexName(int number) {
        return number == 1 ? "classes.dex" : "classes" + number + ".dex";
    }

    static void deleteDexFiles(File directory) throws IOException {
        final File[] files = directory.listFiles();
        if (files == null) {
            return;
        }
        for (File file : files) {
            if (file.isFile() && DEX_NAME.matcher(file.getName()).matches()) {
                Files.delete(file.toPath());
            }
        }
    }

    // ApkMojo stops at the first gap, so the new dex files must continue the numbering
    static int appendDexFiles(File sourceDirectory, File targetDirectory) throws IOException {
        int target = 1;
        while (new File(targetDirectory, dexName(target)).exists()) {
            target++;
        }
        int source = 1;
        File dex = new File(sourceDirectory, dexName(source));
        while (dex.exists()) {
            Files.move(dex.toPath(), new File(targetDirectory, dexName(target++)).toPath());
            dex = new File(sourceDirectory, dexName(++source));
        }
        return source - 1;
    }
}
