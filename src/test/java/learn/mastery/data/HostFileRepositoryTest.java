package learn.mastery.data;

import learn.mastery.models.Host;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import static org.junit.jupiter.api.Assertions.*;

class HostFileRepositoryTest {

    HostRepository hostRepository;

    static final String SEED_FILE_PATH = "./data/hosts-seed.csv";
    static final String TEST_FILE_PATH = "./data/hosts-test.csv";

    @BeforeEach
    void setUp() throws IOException {
        Path seedPath = Paths.get(SEED_FILE_PATH);
        Path testPath = Paths.get(TEST_FILE_PATH);

        Files.copy(seedPath, testPath, StandardCopyOption.REPLACE_EXISTING);
        hostRepository = new HostFileRepository(testPath.toString());
    }

    @Test
    void shouldAdd() throws DataException {
        assertNotNull(hostRepository.add(new Host("3edda6bc-ab95-49a8-8962-d50b45f84b15",
                "Whaley", "thegreatredwhale@gmail.com", "(205) 8101368",
                "124 Justa Street", "Sometown", "AL", 12345,
                new BigDecimal("260.00"), new BigDecimal("284.99"))));
    }

    @Test
    void shouldGetAll() {
        assertEquals(1000, hostRepository.getAll().size());
    }

    @Test
    void shouldGetByEmail() {
        assertEquals("Garland", hostRepository.getByEmail("rspellesy3@google.co.jp").getCity());
    }

    @Test
    void shouldNotGetByEmail() {
        assertNull(hostRepository.getByEmail("jaredjwhaleyisnothere@gmail.com"));
    }

    @Test
    void shouldGetById() {
        assertTrue("Washington".equals(hostRepository.getById("16140030-c48e-4b95-91b7-2ce3b49c4163").getCity()));
    }

    @Test
    void shouldNotGetById() {
        assertNull(hostRepository.getById("3edda6bc-ab95-nope-8962-d50b53f84b15"));
    }

    @Test
    void shouldUpdate() throws DataException {
        Host host = new Host("9f2578e7-6723-482b-97c1-f9be0b7c96dd",
                "Whaley", "joriwhaley@gmail.com", "(205) 3171368",
                "435 Some Circle", "Anywhereville", "GA", 12345,
                new BigDecimal("227.00"), new BigDecimal("249.99"));
        hostRepository.update(host);
        assertTrue("Anywhereville".equals(hostRepository.getById("9f2578e7-6723-482b-97c1-f9be0b7c96dd").getCity()));
    }

    @Test
    void shouldNotUpdate() throws DataException {
        assertFalse(hostRepository.update(new Host("3edda6bc-ab95-49a8-8962-d50b53f84b67",
                "Whaley", "joriwhaley@gmail.com", "(205) 3171368",
                "435 Some Circle", "Anywhereville", "GA", 12345,
                new BigDecimal("227.00"), new BigDecimal("249.99"))));
    }

    @Test
    void shouldDelete() throws DataException {
        assertTrue(hostRepository.delete("3edda6bc-ab95-49a8-8962-d50b53f84b15"));
    }

    @Test
    void shouldNotDelete() throws DataException {
        assertFalse(hostRepository.delete("3edda6bc-ab95-8962-d50b53f84b15"));
    }

    @Test
    void shouldGetNextId() {
        String nextID = hostRepository.getNextId(hostRepository.getAll());
        assertFalse(hostRepository.getAll().stream().map(Host::getId).anyMatch(s -> s.equals(nextID)));
    }
}