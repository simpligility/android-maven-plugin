package com.github.cardforge.maven.plugins.android.phase08preparepackage;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.jar.JarOutputStream;
import java.util.zip.ZipEntry;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class CoreLibraryDesugaringTest {
    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    private File jarWith(String entry, String content) throws IOException {
        final File jar = folder.newFile();
        try (JarOutputStream out = new JarOutputStream(new FileOutputStream(jar))) {
            out.putNextEntry(new ZipEntry(entry));
            out.write(content.getBytes(StandardCharsets.UTF_8));
        }
        return jar;
    }

    @Test
    public void extractsConfiguration() throws IOException {
        final File json = DesugarSupport.extractConfiguration(
                jarWith(DesugarSupport.CONFIGURATION_ENTRY, "{}"), folder.newFolder());
        assertEquals("{}", new String(Files.readAllBytes(json.toPath()), StandardCharsets.UTF_8));
    }

    @Test(expected = IOException.class)
    public void rejectsJarWithoutConfiguration() throws IOException {
        DesugarSupport.extractConfiguration(jarWith("other.txt", ""), folder.newFolder());
    }

    @Test
    public void keepRulesAreOptional() {
        final File file = new File("x");
        final List<String> without = DesugarSupport.l8Arguments(file, file, file, 26, null, file);
        final List<String> with = DesugarSupport.l8Arguments(file, file, file, 26, "rules.pro", file);
        assertFalse(without.contains("--pg-conf"));
        assertEquals("rules.pro", with.get(with.indexOf("--pg-conf") + 1));
        assertEquals("26", with.get(with.indexOf("--min-api") + 1));
    }

    @Test
    public void appendsDexFilesAfterExistingOnes() throws IOException {
        final File source = folder.newFolder();
        final File target = folder.newFolder();
        assertTrue(new File(target, "classes.dex").createNewFile());
        assertTrue(new File(target, "classes2.dex").createNewFile());
        assertTrue(new File(source, "classes.dex").createNewFile());
        assertTrue(new File(source, "classes2.dex").createNewFile());

        assertEquals(2, DesugarSupport.appendDexFiles(source, target));
        assertTrue(new File(target, "classes3.dex").exists());
        assertTrue(new File(target, "classes4.dex").exists());
    }

    @Test
    public void deletesOnlyDexFiles() throws IOException {
        final File directory = folder.newFolder();
        final File dex = new File(directory, "classes10.dex");
        final File other = new File(directory, "classes.jar");
        assertTrue(dex.createNewFile());
        assertTrue(other.createNewFile());

        DesugarSupport.deleteDexFiles(directory);
        assertFalse(dex.exists());
        assertTrue(other.exists());
    }
}
