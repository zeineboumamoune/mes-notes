package mr.fst.mesnotes;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/matieres")
public class MatiereController {

    private final MatiereRepository repository;

    public MatiereController(MatiereRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Matiere> lister() {
        return repository.findAll(Sort.by("id"));
    }
}

