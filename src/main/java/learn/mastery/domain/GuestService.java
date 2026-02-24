package learn.mastery.domain;

import learn.mastery.data.GuestRepository;
import learn.mastery.models.Guest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GuestService {

    GuestRepository repository;

    public GuestService(GuestRepository guestRepository) {
        this.repository = guestRepository;
    }

    public List<Guest> getAll() {
        return this.repository.getAll();
    }

    public Guest getByEmail(String guestEmail) {
        return repository.getByEmail(guestEmail);
    }

    public Guest getById(int id) {
        return repository.getById(id);
    }
}
