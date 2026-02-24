package learn.mastery.domain;

import learn.mastery.data.GuestDoubleRepository;
import learn.mastery.data.GuestRepository;
import learn.mastery.data.HostDoubleRepository;
import learn.mastery.data.HostRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HostServiceTest {

    HostRepository repository;
    HostService service;

    @BeforeEach
    void setUp() {
        repository = new HostDoubleRepository();
        service = new HostService(repository);
    }

    @Test
    void shouldGetAll() {
        assertEquals(2, service.getAll().size());
    }

    @Test
    void shouldGetByEmail() {
        assertEquals("3edda6bc-ab95-49a8-8962-d50b53f84b15", service.getByEmail("jaredjwhaley@gmail.com").getId());
    }

    @Test
    void shouldGetById() {
        assertEquals("jaredjwhaley@gmail.com", service.getById("3edda6bc-ab95-49a8-8962-d50b53f84b15").getEmail());
    }
}