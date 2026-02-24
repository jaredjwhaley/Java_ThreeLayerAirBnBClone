package learn.mastery.data;

import learn.mastery.models.Reservation;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ReservationDoubleRepository implements ReservationRepository {

    List<Reservation> reservations;

    public ReservationDoubleRepository() {
        this.reservations = new ArrayList<>();
        reservations.add(new Reservation("3edda6bc-ab95-49a8-8962-d50b53f84b15",
                1, LocalDate.of(2999,1, 1),
                LocalDate.of(2999,1, 7), 1,
                new BigDecimal("1500.00")));
        reservations.add(new Reservation("3edda6bc-ab95-49a8-8962-d50b53f84b15",
                2, LocalDate.of(2999,1, 8),
                LocalDate.of(2999,1, 11), 1,
                new BigDecimal("567.00")));
        reservations.add(new Reservation("3edda6bc-ab95-49a8-8962-d50b53f84b27",
                1, LocalDate.of(1999,1, 4),
                LocalDate.of(1999,1, 8), 1,
                new BigDecimal("1500.27")));
    }

    @Override
    public List<Reservation> getAll() {
        return this.reservations;
    }

    @Override
    public List<Reservation> getByHostId(String hostId) {
        return this.reservations.stream()
                .filter(reservation -> reservation.getHostId().equals(hostId))
                .collect(Collectors.toList());
    }

    @Override
    public Reservation add(Reservation reservation) throws DataException {
        List<Reservation> reservations = this.getByHostId(reservation.getHostId());
        reservation.setId(reservations.stream()
                .mapToInt(Reservation::getId)
                .max()
                .orElse(0) + 1);
        reservations.add(reservation);

        return reservation;
    }

    @Override
    public boolean update(Reservation reservation) throws DataException {
        List<Reservation> reservations = this.reservations;
        boolean updated = false;
        for(int i = 0 ; i < reservations.size(); i++) {
            if (reservations.get(i).getHostId().equals(reservation.getHostId())
                    && reservations.get(i).getId() == reservation.getId()) {
                reservations.set(i, reservation);
                updated = true;
                break;
            }
        }
        return updated;
    }

    @Override
    public boolean delete(String hostId, int reservationId) throws DataException {
        List<Reservation> reservations = this.reservations;
        boolean deleted = false;
        for (int i = 0; i < reservations.size(); i++) {
            if (reservations.get(i).getHostId().equals(hostId)
                    && reservations.get(i).getId() == reservationId) {
                reservations.remove(i);
                deleted = true;
                break;
            }
        }
        return deleted;
    }
}
