package learn.mastery.data;

import learn.mastery.models.Reservation;

import java.util.List;

public interface ReservationRepository {
    List<Reservation> getAll();

    List<Reservation> getByHostId(String hostId);

    Reservation add(Reservation reservation) throws DataException;
    boolean update(Reservation reservation) throws DataException;
    boolean delete(String hostId, int reservationId) throws DataException;
}
