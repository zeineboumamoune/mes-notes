package mr.fst.mesnotes;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NoteRepository
        extends JpaRepository<Note, Long> {

    List<Note> findByEtudiantIdd(Long etudiantId);

    @Query("SELECT SUM(n.valeur * n.matiere.coefficient) / SUM(n.matiere.coefficient) FROM Note n WHERE n.etudiantId = :id")
    Double moyenne(@Param("id") Long etudiantId);
}
