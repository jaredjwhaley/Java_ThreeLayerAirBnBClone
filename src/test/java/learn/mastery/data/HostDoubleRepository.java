package learn.mastery.data;

import learn.mastery.models.Host;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

public class HostDoubleRepository implements HostRepository {

    List<Host> hosts;
    public HostDoubleRepository() {
        this.hosts = new ArrayList<>();
        hosts.add(new Host("3edda6bc-ab95-49a8-8962-d50b53f84b15",
                "Whaley", "jaredjwhaley@gmail.com", "(205) 3171368",
                "123 Justa Street", "Sometown", "AL", 12345,
                new BigDecimal("100.00"), new BigDecimal("250.00")));
        hosts.add(new Host("3edda6bc-ab95-49a8-8962-d50b53f84b27",
                "Whaley", "joriwhaley@gmail.com", "(205) 3171368",
                "435 Some Circle", "Anyville", "GA", 12345,
                new BigDecimal("227.00"), new BigDecimal("249.99")));
    }

    @Override
    public Host add(Host host) throws DataException {
        List<Host> hosts = this.hosts;
        host.setId(getNextId(hosts));
        hosts.add(host);
        return host;
    }

    @Override
    public List<Host> getAll() {
        return this.hosts;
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
        List<Host> hosts = this.hosts;
        boolean updated = false;
        for (int i = 0; i < hosts.size(); i++) {
            if (hosts.get(i).getId().equals(host.getId())) {
                hosts.set(i, host);
                updated = true;
                break;
            }
        }
        return updated;
    }

    @Override
    public boolean delete(String hostId) throws DataException {
        List<Host> hosts = this.hosts;
        boolean deleted = false;
        for (int i = 0; i < hosts.size(); i++) {
            if (hosts.get(i).getId().equals(hostId)) {
                hosts.remove(i);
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
}
