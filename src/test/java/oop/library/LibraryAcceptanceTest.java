package oop.library;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public final class LibraryAcceptanceTest {
    private static int assertions;

    public static void main(String[] args) throws Exception {
        testLoanLifecycleUsesDocumentTypeDefaults();
        testConsoleInputAddsAndListsLibraryData();
        testFileStoreRestoresDocumentTypesAndActiveLoans();
        testMalformedFilesProduceReadableIoErrors();
        testConcurrentRequestsNeverExceedStock();
        System.out.println("Passed " + assertions + " assertions.");
    }

    private static void testLoanLifecycleUsesDocumentTypeDefaults() {
        Sach book = new Sach("B-1", "Clean Code", 2008, "Robert C. Martin");
        TapChi magazine = new TapChi("M-1", "Java Monthly", 2025, 12);

        book.muon(LocalDate.of(2026, 12, 1));
        magazine.muon(LocalDate.of(2026, 12, 1));
        check(LocalDate.of(2026, 12, 15).equals(book.getHanTra()),
                "books should be due after 14 days");
        check(LocalDate.of(2026, 12, 8).equals(magazine.getHanTra()),
                "magazines should be due after 7 days");
        expectIllegalState(() -> book.muon(LocalDate.of(2026, 12, 2)));

        book.giaHan(3);
        check(LocalDate.of(2026, 12, 18).equals(book.getHanTra()),
                "renewal should extend the current due date");
        book.tra();
        check(!book.isDangMuon() && book.getHanTra() == null,
                "return should make the document available and clear its due date");
    }

    private static void testConsoleInputAddsAndListsLibraryData() throws Exception {
        ThuVien library = new ThuVien();
        String input = String.join("\n",
                "1", "1", "B-3", "Java căn bản", "2024", "Nguyen Van A",
                "2", "R-3", "Tran Thi B", "3", "0", "");
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (Scanner scanner = new Scanner(input);
             PrintStream printStream = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            new ConsoleLibraryApp().run(scanner, printStream, library);
        }

        check(library.timTaiLieu("B-3") instanceof Sach,
                "console input should create a book in the shared library model");
        check(library.timDocGia("R-3") != null,
                "console input should create a reader in the shared library model");
        check(output.toString(StandardCharsets.UTF_8).contains("Java căn bản"),
                "the console list command should display the added title");
    }

    private static void testFileStoreRestoresDocumentTypesAndActiveLoans() throws Exception {
        Path directory = Files.createTempDirectory("library-store-test");
        try {
            ThuVien library = new ThuVien();
            Sach book = new Sach("B-2", "Effective Java", 2018, "Joshua Bloch");
            library.themTaiLieu(book);
            library.themTaiLieu(new TapChi("M-2", "Science", 2024, 8));
            library.themDocGia(new DocGia("R-1", "Nguyen An"));
            library.muonTaiLieu("B-2", "R-1", LocalDate.of(2026, 12, 1));

            FileLibraryStore store = new FileLibraryStore(directory);
            store.save(library);
            ThuVien restored = store.load();
            TaiLieu restoredBook = restored.timTaiLieu("B-2");

            check(restoredBook instanceof Sach, "stored books should retain their concrete type");
            check(restoredBook.isDangMuon(), "active borrowing status should survive restart");
            check(LocalDate.of(2026, 12, 15).equals(restoredBook.getHanTra()),
                    "the due date should survive restart");
            check(restored.getDocGias().size() == 1, "readers should survive restart");
            check(restored.getDocGias().get(0).getThuVien() == restored,
                    "each registered reader should be associated with its library");
            check(restored.getPhieuMuonsDangHoatDong().size() == 1,
                    "active loan records should survive restart");
            check(restored.timTaiLieu("M-2") instanceof TapChi,
                    "stored magazines should retain their concrete type");
        } finally {
            deleteTree(directory);
        }
    }

    private static void testConcurrentRequestsNeverExceedStock() throws Exception {
        Path history = Files.createTempFile("library-history-test", ".txt");
        try {
            ConcurrentBorrowSimulator simulator = new ConcurrentBorrowSimulator();
            ConcurrentBorrowSimulator.Result result = simulator.simulate(7, 10, history);

            check(result.getSuccessCount() == 7, "only the seven available copies can be borrowed");
            check(result.getFailureCount() == 3, "the remaining requests should fail");
            check(result.getRemainingBooks() == 0, "inventory must never become negative");
            check(Files.readAllLines(history).size() == 10,
                    "every concurrent request should be recorded in the history file");
        } finally {
            Files.deleteIfExists(history);
        }
    }

    private static void testMalformedFilesProduceReadableIoErrors() throws Exception {
        Path directory = Files.createTempDirectory("library-invalid-store-test");
        try {
            Files.writeString(directory.resolve("documents.txt"), "UNKNOWN|broken\n");
            try {
                new FileLibraryStore(directory).load();
                throw new AssertionError("Expected IOException for malformed persisted data");
            } catch (java.io.IOException expected) {
                check(expected.getMessage().contains("documents.txt"),
                        "file read errors should identify the invalid file");
            }
        } finally {
            deleteTree(directory);
        }
    }

    private static void expectIllegalState(Runnable action) {
        try {
            action.run();
            throw new AssertionError("Expected IllegalStateException");
        } catch (IllegalStateException expected) {
            assertions++;
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
        assertions++;
    }

    private static void deleteTree(Path directory) throws Exception {
        try (java.util.stream.Stream<Path> paths = Files.walk(directory)) {
            for (Path path : paths.sorted(java.util.Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(path);
            }
        }
    }
}
