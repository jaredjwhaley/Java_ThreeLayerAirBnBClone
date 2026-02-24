package learn.mastery.data;

import learn.mastery.models.Reservation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Repository
public class ReservationFileRepository implements ReservationRepository {

    private static final String HEADER = "id,start_date,end_date,guest_id,total";
    private final String directoryFilePath;

    public ReservationFileRepository(@Value("${reservationRepositoryDirectoryFilePath:./data/reservations}")String directoryFilePath) {
        this.directoryFilePath = directoryFilePath;
    }

    @Override
    public Reservation add(Reservation reservation) throws DataException {
        List<Reservation> reservations = this.getByHostId(reservation.getHostId());
        reservation.setId(reservations.stream()
                .mapToInt(Reservation::getId)
                .max()
                .orElse(0) + 1);
        reservations.add(reservation);
        writeAll(reservations);

        return reservation;
    }

    @Override
    public List<Reservation> getAll() {
        List<Reservation> result = new ArrayList<>();
        for (String filePath : this.getFilePaths()) {
            List<Reservation> internalResult = new ArrayList<>();
            String hostId = getHostIdFromCsv(filePath);

            try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {

                reader.readLine(); // read header

                for (String line = reader.readLine(); line != null; line = reader.readLine()) {

                    String[] fields = line.split(",", -1);
                    if (fields.length == 5) {
                        internalResult.add(deserialize(hostId, fields));
                    }
                }

            } catch (IOException ex) {
                // don't throw on read
            }
            if (internalResult.isEmpty()) {
                try {
                    deleteFile(hostId);
                } catch (DataException e) {
                    // Do Nothing
                }
            } else {
                result.addAll(internalResult);
            }
        }
        return result;
    }

    @Override
    public List<Reservation> getByHostId(String hostId) {
        List<Reservation> result = new ArrayList<>();
        for (String filePath : this.getFilePaths()) {

            if (hostId.equals(getHostIdFromCsv(filePath))) {
                try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {

                    reader.readLine(); // read header

                    for (String line = reader.readLine(); line != null; line = reader.readLine()) {

                        String[] fields = line.split(",", -1);
                        if (fields.length == 5) {
                            result.add(deserialize(hostId, fields));
                        }
                    }
                } catch (IOException ex) {
                    // don't throw on read
                }
                if (result.isEmpty()) {
                    try {
                        deleteFile(hostId);
                    } catch (DataException e) {
                        // Do Nothing
                    }
                }
                return result;
            }
        }
        return result;
    }

    @Override
    public boolean update(Reservation reservation) throws DataException {
        List<Reservation> reservations = this.getByHostId(reservation.getHostId());
        boolean updated = false;
        for(int i = 0 ; i < reservations.size(); i++) {
            if (reservations.get(i).getId() == reservation.getId()) {
                reservations.set(i, reservation);
                writeByHostId(reservation.getHostId(),reservations);
                updated = true;
                break;
            }
        }
        return updated;
    }

    @Override
    public boolean delete(String hostId, int reservationId) throws DataException {
        List<Reservation> reservations = this.getByHostId(hostId);
        boolean deleted = false;
        for(int i = 0 ; i < reservations.size(); i++) {
            if (reservations.get(i).getId() == reservationId) {
                reservations.remove(i);
                if (reservations.isEmpty()) {
                    deleteFile(hostId);
                } else {
                    writeByHostId(hostId,reservations);
                }
                deleted = true;
                break;
            }
        }
        return deleted;
    }

    private List<String> getFilePaths() {
        ArrayList<String> filePaths = new ArrayList<>();
        File root = new File(directoryFilePath);
        for (File file : Objects.requireNonNull(root.listFiles())) {
            filePaths.add(file.getPath());
        }
        return filePaths;
    }

    private String getHostIdFromCsv(String filePath) {
        return filePath.substring(filePath.lastIndexOf('\\') + 1,
                filePath.lastIndexOf('.'));
    }

//    private List<String> getHostIds() {
//        List<String> hostIds = new ArrayList<>();
//        for (String filePath : this.getFilePaths()) {
//            hostIds.add(getHostIdFromCsv(filePath));
//        }
//        return hostIds;
//    }

    private String getFilePath(String hostId) {
        return Paths.get(directoryFilePath, hostId + ".csv").toString();
    }

    private String serialize(Reservation reservation) {
        return String.format("%s,%s,%s,%s,%.2f",
                reservation.getId(),
                reservation.getStartDate(),
                reservation.getEndDate(),
                reservation.getGuestId(),
                reservation.getTotal());
    }

    private Reservation deserialize(String hostId, String[] fields) {
        Reservation result = new Reservation();
        result.setHostId(hostId);
        result.setId(Integer.parseInt(fields[0]));
        result.setStartDate(LocalDate.parse(fields[1]));
        result.setEndDate(LocalDate.parse(fields[2]));
        result.setGuestId(Integer.parseInt(fields[3]));
        result.setTotal(new BigDecimal(fields[4]));
        return result;
    }

    private void writeByHostId(String hostId, List<Reservation> reservations) throws DataException {
        try (PrintWriter writer = new PrintWriter(getFilePath(hostId))) {

            writer.println(HEADER);

            for (Reservation reservation : reservations) {
                writer.println(serialize(reservation));
            }
        } catch (FileNotFoundException ex) {
            throw new DataException(ex);
        }
    }

    private void writeAll(List<Reservation> reservations) throws DataException {
        Map<String, List<Reservation>> reservationsByHostID = reservations.stream()
                .collect(Collectors.groupingBy(Reservation::getHostId));
        for (String hostId : reservationsByHostID.keySet()) {
            writeByHostId(hostId, reservationsByHostID.get(hostId));
        }
    }

    private void deleteFile(String hostId) throws DataException {
        File deadFile = new File(directoryFilePath.replace('/','\\')
                + "\\" + hostId + ".csv");
        if (!deadFile.delete()) {
            throw new DataException(String.format("Failed to delete %s.csv", hostId));
        }
    }
}
