package learn.mastery.data;

import learn.mastery.models.Guest;

import java.util.ArrayList;
import java.util.List;

public class GuestDoubleRepository implements GuestRepository {
    List<Guest> guests;

    public GuestDoubleRepository() {
        this.guests = new ArrayList<>();
        guests.add(new Guest(1, "Jared", "Whaley",
                "jaredjwhaley@gmail.com", "(205) 3171368", "AL"));
        guests.add(new Guest(2, "Jori", "Whaley",
                "joriwhaley@gmail.com", "(706) 4422830", "AL"));
    }

    @Override
    public Guest add(Guest guest) throws DataException {
        List<Guest> guests = this.getAll();

        int nextId = guests.stream()
                .mapToInt(Guest::getId)
                .max()
                .orElse(0) + 1;

        guest.setId(nextId);
        guests.add(guest);
        return guest;
    }

    @Override
    public List<Guest> getAll() {
        return this.guests;
    }

    @Override
    public Guest getById(int id) {
        List<Guest> guests = this.getAll();
        for (Guest guest : guests) {
            if (id == guest.getId()) {
                return guest;
            }
        }
        return null;
    }

    @Override
    public Guest getByEmail(String email) {
        return this.getAll().stream()
                .filter(guest -> guest.getEmail().equals(email))
                .findFirst()
                .orElse(null);
    }

    @Override
    public boolean update(Guest guest) throws DataException {
        boolean updated = false;
        List<Guest> guests = this.guests;
        for (int i = 0; i < guests.size(); i++) {
            if (guest.getId() == guests.get(i).getId()) {
                guests.remove(i);
                guests.add(guest);
                updated = true;
                break;
            }
        }
        return updated;
    }

    @Override
    public boolean delete(int guestId) throws DataException {
        boolean deleted = false;
        List<Guest> guests = this.guests;
        for (int i = 0; i < guests.size(); i++) {
            if (guestId == guests.get(i).getId()) {
                guests.remove(i);
                deleted = true;
                break;
            }
        }
        return deleted;
    }
}
