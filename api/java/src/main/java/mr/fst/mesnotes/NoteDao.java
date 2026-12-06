package mr.fst.mesnotes;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class NoteDao {

    public List<Map<String, Object>> parEtudiant(int etudiantId)
            throws SQLException {

        List<Map<String, Object>> notes = new ArrayList<>();

        String sql = "SELECT id, etudiant_id, matiere_id, valeur, commentaire "
                   + "FROM note WHERE etudiant_id = ?";

        try (Connection c = Base.connexion();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, etudiantId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    notes.add(Map.of(
                        "id", rs.getInt("id"),
                        "etudiantId", rs.getInt("etudiant_id"),
                        "matiereId", rs.getInt("matiere_id"),
                        "valeur", rs.getBigDecimal("valeur"),
                        "commentaire", rs.getString("commentaire")
                    ));
                }
            }
        }

        return notes;
    }

    public void ajouter(int etudiantId, int matiereId,
                        double valeur, String commentaire)
            throws SQLException {

        String sql = "INSERT INTO note "
                   + "(etudiant_id, matiere_id, valeur, commentaire) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection c = Base.connexion();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, etudiantId);
            ps.setInt(2, matiereId);
            ps.setDouble(3, valeur);
            ps.setString(4, commentaire);

            ps.executeUpdate();
        }
    }
}
