package learn.mastery.data;

import learn.mastery.models.Guest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class GuestFileRepository implements GuestRepository {

    private static final String HEADER = "guest_id,first_name,last_name,email,phone,state";
    private final String filePath;

    GuestFileRepository(@Value("${guestRepositoryFilePath:./data/guests.csv}")String filePath) {
        this.filePath = filePath;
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
        this.writeAll(guests);
        return guest;
    }

    @Override
    public List<Guest> getAll() {
        List<Guest> result = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {

            reader.readLine(); // read header

            for (String line = reader.readLine(); line != null; line = reader.readLine()) {

                String[] fields = line.split(",", -1);
                if (fields.length == 6) {
                    result.add(deserialize(fields));
                }
            }
        } catch (IOException ex) {
            // don't throw on read
        }
        return result;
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
        List<Guest> guests = this.getAll();
        for (int i = 0; i < guests.size(); i++) {
            if (guest.getId() == guests.get(i).getId()) {
                guests.remove(i);
                guests.add(guest);
                this.writeAll(guests);
                updated = true;
                break;
            }
        }
        return updated;
    }

    @Override
    public boolean delete(int guestId) throws DataException {
        boolean deleted = false;
        List<Guest> guests = this.getAll();
        for (int i = 0; i < guests.size(); i++) {
            if (guestId == guests.get(i).getId()) {
                guests.remove(i);
                this.writeAll(guests);
                deleted = true;
                break;
            }
        }
        return deleted;
    }

    private String serialize(Guest guest) {
        return String.format("%s,%s,%s,%s,%s,%s",
                guest.getId(),
                guest.getFirstName(),
                guest.getLastName(),
                guest.getEmail(),
                guest.getPhone(),
                guest.getState());
    }

    private Guest deserialize(String[] fields) {
        Guest result = new Guest();
        result.setId(Integer.parseInt(fields[0]));
        result.setFirstName(fields[1]);
        result.setLastName(fields[2]);
        result.setEmail(fields[3]);
        result.setPhone(fields[4]);
        result.setState(fields[5]);
        return result;
    }

    protected void writeAll(List<Guest> guests) throws DataException {
        try (PrintWriter writer = new PrintWriter(filePath)) {

            writer.println(HEADER);

            if (guests == null) {
                return;
            }

            for (Guest guest : guests) {
                writer.println(serialize(guest));
            }

        } catch (FileNotFoundException ex) {
            throw new DataException(ex);
        }
    }
}
