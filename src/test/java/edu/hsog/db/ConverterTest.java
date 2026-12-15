package edu.hsog.db;

import org.junit.Test;

import javax.sql.rowset.serial.SerialBlob;
import javax.swing.Icon;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Blob;
import java.sql.Connection;

import static org.junit.Assert.*;

public class ConverterTest {
    @Test
    public void webpKeepsOriginalBytesAfterReloadAndSave() throws Exception {
        Path file = Path.of(getClass().getResource("/test0.webp").toURI());
        byte[] original = Files.readAllBytes(file);
        Icon icon = Converter.loadIconFromFile(file.toString());
        for (int save = 0; save < 2; save++) {
            assertNotNull(icon);
            assertEquals(250, icon.getIconWidth());
            Blob blob = Converter.icon2Blob(icon, inMemoryConnection(original.length));
            assertArrayEquals(original, blob.getBytes(1, original.length));
            icon = Converter.blob2Icon(blob);
        }
    }

    @Test
    public void pngPreviewStillRoundTrips() throws Exception {
        Path file = Path.of(getClass().getResource("/test0.png").toURI());
        Icon icon = Converter.loadIconFromFile(file.toString());
        Blob blob = Converter.icon2Blob(icon, inMemoryConnection(1024 * 1024));
        Icon restored = Converter.blob2Icon(blob);
        assertEquals(250, restored.getIconWidth());
        assertEquals(icon.getIconHeight(), restored.getIconHeight());
    }

    private static Connection inMemoryConnection(int capacity) {
        return (Connection) Proxy.newProxyInstance(ConverterTest.class.getClassLoader(),
                new Class<?>[]{Connection.class}, (proxy, method, args) -> {
                    if (method.getName().equals("createBlob")) return new SerialBlob(new byte[capacity]);
                    throw new AssertionError(method);
                });
    }
}
