package learn.mastery.domain;

import learn.mastery.data.GuestDoubleRepository;
import learn.mastery.data.GuestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GuestServiceTest {

    GuestRepository repository;
    GuestService service;

    @BeforeEach
    void setUp() {
        repository = new GuestDoubleRepository();
        service = new GuestService(repository);
    }

    @Test
    void shouldGetAll() {
        assertEquals(2, service.getAll().size());
    }

    @Test
    void shouldGetByEmail() {
        assertNotNull(service.getByEmail("jaredjwhaley@gmail.com"));
    }

    @Test
    void shouldNotGetByEmail() {
        assertNull(service.getByEmail("jumpingaround_throwaway@gmail.com"));
    }

    @Test
    void shouldGetById() {
        assertNotNull(service.getById(1));
    }

    @Test
    void shouldNotGetById() {
        assertNull(service.getById(9999));
    }
}