package learn.mastery.data;

import learn.mastery.models.Guest;

import java.util.List;

public interface GuestRepository {
    Guest add(Guest guest) throws DataException;
    List<Guest> getAll();
    Guest getById(int id);
    Guest getByEmail(String email);
    boolean update(Guest guest) throws DataException;
    boolean delete(int guestId) throws DataException;
}
