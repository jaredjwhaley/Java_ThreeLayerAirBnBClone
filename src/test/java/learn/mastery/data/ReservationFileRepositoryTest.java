package learn.mastery.data;

import learn.mastery.models.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.*;

class ReservationFileRepositoryTest {

    ReservationRepository reservationRepository;

    static final String SEED_FILE_PATH = "./data/reservations_seed";
    static final String TEST_FILE_PATH = "./data/reservations_test";

    @BeforeEach
    void setUp() throws IOException, DataException {
        File root = new File(TEST_FILE_PATH);
        for (File file : Objects.requireNonNull(root.listFiles())) {
            String filePath = file.getPath();
            if (!file.delete()) {
                throw new DataException(String.format("Failed to delete file at: %s", filePath));
            }
        }

        ArrayList<String> seedFilePaths = new ArrayList<>();
        ArrayList<String> testFilePaths = new ArrayList<>();
        File seedRoot = new File(SEED_FILE_PATH);
        for (File file : Objects.requireNonNull(seedRoot.listFiles())) {
            String filePath = file.getPath();
            seedFilePaths.add(filePath);
            testFilePaths.add(TEST_FILE_PATH.replace('/','\\') + filePath.substring(filePath.lastIndexOf("\\")));
        }

        for (int i = 0; i < seedFilePaths.size(); i++) {
            Files.copy(Paths.get(seedFilePaths.get(i)), Paths.get(testFilePaths.get(i)),
                    StandardCopyOption.REPLACE_EXISTING);
        }
        reservationRepository = new ReservationFileRepository(TEST_FILE_PATH);
    }

    @Test
    void shouldGetAll() {
        assertEquals(12, reservationRepository.getAll().size());
    }

    @Test
    void shouldGetByHostId() {
        assertEquals(12, reservationRepository
                .getByHostId("2e72f86c-b8fe-4265-b4f1-304dea8762db").size());
    }

    @Test
    void shouldNotGetByHostId() {
        assertTrue(reservationRepository.getByHostId("nothinghere").isEmpty());
    }

    @Test
    void shouldAdd() throws DataException {
        Reservation reservation = new Reservation("3edda6bc-ab95-49a8-8962-d50b53f84b15",
                0, LocalDate.of(2999,2, 1),
                LocalDate.of(2999,2, 3), 1,
                new BigDecimal("567.00"));
        assertNotEquals(0, reservationRepository.add(reservation).getId());
    }

    @Test
    void shouldUpdate() throws DataException {
        Reservation reservation = new Reservation("2e72f86c-b8fe-4265-b4f1-304dea8762db",
                1, LocalDate.of(2999,1, 1),
                LocalDate.of(2999,1, 3), 1,
                new BigDecimal("600.00"));
        reservationRepository.update(reservation);
        assertEquals(new BigDecimal("600.00"), reservationRepository
                .getByHostId("2e72f86c-b8fe-4265-b4f1-304dea8762db")
                .stream().filter(r -> r.getId() == reservation.getId())
                .findFirst().orElse(new Reservation()).getTotal());
    }

    @Test
    void shouldNotUpdate() throws DataException {
        Reservation reservation = new Reservation("3edda6bc-noth-ing0-8962-d50b53f84b15",
                1, LocalDate.of(2999,1, 1),
                LocalDate.of(2999,1, 3), 1,
                new BigDecimal("600.00"));
        assertFalse(reservationRepository.update(reservation));
    }

    @Test
    void shouldDelete() throws DataException {
        assertTrue(reservationRepository.delete("2e72f86c-b8fe-4265-b4f1-304dea8762db",10));
    }

    @Test
    void shouldNotDelete() throws DataException {
        assertFalse(reservationRepository.delete("2e72f86c-b8fe-4265-b4f1-304dea8762db",20));
    }
}