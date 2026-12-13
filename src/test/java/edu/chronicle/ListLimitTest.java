package edu.chronicle;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ListLimitTest {
    @TempDir Path directory;

    private Journal journal() {
        return new Journal(directory.resolve("journal.txt"), Clock.systemUTC());
    }

    @Test void returnsLastEntriesInOrderWithoutChangingFile() throws Exception {
        Path file = directory.resolve("journal.txt");
        Files.write(file, List.of("first", "second", "third"));
        byte[] before = Files.readAllBytes(file);
        assertEquals(List.of("second", "third"), ChronicleCli.listEntries(journal(), "list", "--limit", "2"));
        assertArrayEquals(before, Files.readAllBytes(file));
    }

    @Test void returnsAllEntriesWhenLimitIsLarger() throws Exception {
        List<String> entries = List.of("first", "second");
        Files.write(directory.resolve("journal.txt"), entries);
        assertEquals(entries, ChronicleCli.listEntries(journal(), "list", "--limit", "5"));
        assertEquals(entries, ChronicleCli.listEntries(journal(), "list"));
    }

    @Test void returnsEmptyForEmptyFileAndIgnoresArchive() throws Exception {
        Files.createFile(directory.resolve("journal.txt"));
        Files.writeString(directory.resolve("journal.txt.1"), "archived");
        assertTrue(ChronicleCli.listEntries(journal(), "list", "--limit", "2").isEmpty());
    }

    @Test void leavesMissingJournalAbsent() throws Exception {
        assertTrue(ChronicleCli.listEntries(journal(), "list", "--limit", "2").isEmpty());
        assertFalse(Files.exists(directory.resolve("journal.txt")));
    }

    @Test void rejectsMissingOrInvalidLimit() {
        assertThrows(IllegalArgumentException.class, () -> ChronicleCli.listEntries(journal(), "list", "--limit"));
        for (String invalid : List.of("0", "-2", "abc")) {
            assertThrows(IllegalArgumentException.class,
                    () -> ChronicleCli.listEntries(journal(), "list", "--limit", invalid));
        }
    }
}
