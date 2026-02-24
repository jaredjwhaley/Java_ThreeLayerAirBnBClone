package learn.mastery.domain;

import learn.mastery.data.HostRepository;
import learn.mastery.models.Host;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HostService {

    HostRepository repository;

    public HostService(HostRepository repository) {
        this.repository = repository;
    }

    public List<Host> getAll(){
        return repository.getAll();
    }

    public Host getByEmail(String email){
        return repository.getByEmail(email);
    }

    public Host getById(String id){
        return repository.getById(id);
    }
}
