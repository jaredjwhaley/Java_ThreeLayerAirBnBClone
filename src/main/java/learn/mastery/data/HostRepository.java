package learn.mastery.data;

import learn.mastery.models.Host;

import java.util.List;

public interface HostRepository {

    Host add(Host host) throws DataException;
    List<Host> getAll();
    Host getByEmail(String email);
    Host getById(String id);
    boolean update(Host host) throws DataException;
    boolean delete(String hostId) throws DataException;

    String getNextId(List<Host> hosts);
}