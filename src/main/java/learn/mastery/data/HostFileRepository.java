package learn.mastery.data;

import learn.mastery.models.Host;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class HostFileRepository implements HostRepository {

    private static final String HEADER = "id,last_name,email,phone,address,city,state,postal_code,standard_rate,weekend_rate";
    private final String filePath;

    public HostFileRepository(@Value("${hostRepositoryFilePath:./data/hosts.csv}")String filePath) {
        this.filePath = filePath;
    }

    @Override
    public Host add(Host host) throws DataException {
        List<Host> hosts = this.getAll();
        host.setId(getNextId(hosts));
        hosts.add(host);
        this.writeAll(hosts);
        return host;
    }

    @Override
    public List<Host> getAll() {
        List<Host> result = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {

            reader.readLine(); // read header

            for (String line = reader.readLine(); line != null; line = reader.readLine()) {

                String[] fields = line.split(",", -1);
                if (fields.length == 10) {
                    result.add(deserialize(fields));
                }
            }
        } catch (IOException ex) {
            // don't throw on read
        }
        return result;
    }

    @Override
    public Host getByEmail(String email) {
        return this.getAll().stream()
                .filter(host -> host.getEmail().equals(email))
                .findFirst()
                .orElse(null);
    }

    @Override
    public Host getById(String id) {
        return this.getAll().stream()
                .filter(host -> host.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    @Override
    public boolean update(Host host) throws DataException {
        List<Host> hosts = this.getAll();
        boolean updated = false;
        for (int i = 0; i < hosts.size(); i++) {
            if (hosts.get(i).getId().equals(host.getId())) {
                hosts.set(i, host);
                writeAll(hosts);
                updated = true;
                break;
            }
        }
        return updated;
    }

    @Override
    public boolean delete(String hostId) throws DataException {
        List<Host> hosts = this.getAll();
        boolean deleted = false;
        for (int i = 0; i < hosts.size(); i++) {
            if (hosts.get(i).getId().equals(hostId)) {
                hosts.remove(i);
                writeAll(hosts);
                deleted = true;
                break;
            }
        }
        return deleted;
    }

    @Override
    public String getNextId(List<Host> hosts) {
        List<String> ids = hosts.stream()
                .filter(Objects::nonNull)
                .map(Host::getId)
                .collect(Collectors.toList());
        String nextId;
        boolean isUniqueId;
        do {
            isUniqueId = true;
            nextId = UUID.randomUUID().toString();
            for (String id : ids) {
                if (id.equals(nextId)) {
                    isUniqueId = false;
                    break;
                }
            }
        } while (!isUniqueId);
        return nextId;
    }

    private void writeAll(List<Host> hosts) throws DataException {
        try (PrintWriter writer = new PrintWriter(filePath)) {

            writer.println(HEADER);

            for (Host host : hosts) {
                writer.println(serialize(host));
            }
        } catch (FileNotFoundException ex) {
            throw new DataException(ex);
        }
    }

    private Host deserialize(String[] fields) {
        Host result = new Host();
        result.setId(fields[0]);
        result.setLastName(fields[1]);
        result.setEmail(fields[2]);
        result.setPhone(fields[3]);
        result.setAddress(fields[4]);
        result.setCity(fields[5]);
        result.setState(fields[6]);
        result.setPostalCode(Integer.parseInt(fields[7]));
        result.setStandardRate(new BigDecimal(fields[8]));
        result.setWeekendRate(new BigDecimal(fields[9]));
        return result;
    }

    private String serialize(Host host) {
        return String.format("%s,%s,%s,%s,%s,%s,%s,%05d,%.2f,%.2f",
                host.getId(),
                host.getLastName(),
                host.getEmail(),
                host.getPhone(),
                host.getAddress(),
                host.getCity(),
                host.getState(),
                host.getPostalCode(),
                host.getStandardRate(),
                host.getWeekendRate());
    }
}
