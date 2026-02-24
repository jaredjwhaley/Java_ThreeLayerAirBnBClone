package learn.mastery.data;

import learn.mastery.models.Guest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import static org.junit.jupiter.api.Assertions.*;

class GuestFileRepositoryTest {

    static final String SEED_FILE_PATH = "./data/guests-seed.csv";
    static final String TEST_FILE_PATH = "./data/guests-test.csv";

    GuestRepository guestRepository;

    @BeforeEach
    void setUp() throws IOException {
        Path seedPath = Paths.get(SEED_FILE_PATH);
        Path testPath = Paths.get(TEST_FILE_PATH);

        Files.copy(seedPath, testPath, StandardCopyOption.REPLACE_EXISTING);
        guestRepository = new GuestFileRepository(testPath.toString());
    }

    @Test
    void shouldAdd() throws DataException {
        guestRepository.add(new Guest(0, "Jared", "Whaley",
                "thegreatredwhale@gmail.com", "(205) 8101368", "AL"));
        assertEquals(1001, guestRepository.getAll().size());
    }

    @Test
    void shouldGetAll() {
        assertEquals(1000, guestRepository.getAll().size());
    }

    @Test
    void shouldGetById() {
        assertEquals(1, guestRepository.getById(1).getId());
    }

    @Test
    void shouldNotGetById() {
        assertNull(guestRepository.getById(1999));
    }

    @Test
    void shouldGetByEmail() {
        assertEquals(18, guestRepository.getByEmail("jjudgkinsh@goo.gl").getId());
    }

    @Test
    void shouldNotGetByEmail() {
        assertNull(guestRepository.getByEmail("jaredjehosephetwhaley@gmail.com"));
    }

    @Test
    void shouldUpdate() throws DataException {
        assertTrue(guestRepository.update(new Guest(1, "Jarrod", "Whaley",
                "jaredjwhaley@gmail.com", "(205) 8101368", "AL")));
    }

    @Test
    void shouldNotUpdate() throws DataException {
        assertFalse(guestRepository.update(new Guest(0, "Jarrod", "Whaley",
                "jaredjwhaley@gmail.com", "(205) 8101368", "AL")));
    }

    @Test
    void shouldDelete() throws DataException {
        assertTrue(guestRepository.delete(1));
    }

    @Test
    void shouldNotDelete() throws DataException {
        assertFalse(guestRepository.delete(1999));
    }
}