/*
 * Copyright (c) 2026 by Naohide Sano, All rights reserved.
 *
 * Programmed by Naohide Sano
 */

package vavi.nio.file.http;

import java.io.IOException;
import java.net.URI;
import java.nio.ByteBuffer;
import java.nio.channels.SeekableByteChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.FileStore;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledIfEnvironmentVariable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;


/**
 * Does what fuse (JavaNioFileFS) does against a real https server (http-nio).
 * needs network.
 */
@DisabledIfEnvironmentVariable(named = "GITHUB_WORKFLOW", matches = ".*")
class TestHttpNio {

    static FileSystem fs() throws IOException {
        URI uri = URI.create("https://repo.maven.apache.org/maven2/");
        try {
            return FileSystems.newFileSystem(uri, Collections.emptyMap());
        } catch (java.nio.file.FileSystemAlreadyExistsException e) {
            return FileSystems.getFileSystem(uri);
        }
    }

    @Test
    void test1() throws Exception {
        FileSystem fs = fs();

        // statfs
        FileStore store = fs.getFileStores().iterator().next();
        assertEquals(0, store.getTotalSpace());

        // getattr (directory, redirected "/maven2/junit/junit" -> ".../junit/junit/")
        BasicFileAttributes attrs = fs.provider().readAttributes(fs.getPath("/maven2/junit/junit"), BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
        assertTrue(attrs.isDirectory());
        assertNotNull(attrs.lastModifiedTime());

        // readdir
        List<String> names = new ArrayList<>();
        try (DirectoryStream<Path> ds = fs.provider().newDirectoryStream(fs.getPath("/maven2/junit/junit"), p -> true)) {
            for (Path p : ds) {
                names.add(p.toRealPath().getFileName().toString());
            }
        }
        assertTrue(names.contains("4.13.2"), names.toString());
        assertTrue(fs.provider().readAttributes(fs.getPath("/maven2/junit/junit/4.13.2"), BasicFileAttributes.class).isDirectory());

        // getattr (file)
        Path pom = fs.getPath("/maven2/junit/junit/4.13.2/junit-4.13.2.pom");
        attrs = fs.provider().readAttributes(pom, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
        assertTrue(attrs.isRegularFile());
        assertEquals(27018, attrs.size());

        // access
        fs.provider().checkAccess(pom);
        assertThrows(NoSuchFileException.class, () -> fs.provider().checkAccess(fs.getPath("/maven2/junit/junit/4.13.2/._junit-4.13.2.pom")));

        // open, read with offset
        try (SeekableByteChannel ch = fs.provider().newByteChannel(pom, Set.of(StandardOpenOption.READ))) {
            ch.position(0);
            ByteBuffer buf = ByteBuffer.allocate(5);
            ch.read(buf);
            assertEquals("<?xml", new String(buf.array(), StandardCharsets.UTF_8));
            ch.position(100);
            buf.clear();
            assertTrue(ch.read(buf) > 0);
        }

        assertFalse(fs.provider().isHidden(pom));
    }
}
