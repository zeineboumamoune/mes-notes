package mr.fst.mesnotes;

import java.sql.*;
import java.util.*;

public class DepotDao {

    public static class ErreurDepot extends Exception {
        public final int code;

        public ErreurDepot(int code, String message) {
            super(message);
            this.code = code;
        }
    }

    private Map<String, Object> lire(ResultSet rs)
            throws SQLException {

        Map<String, Object> r = new LinkedHashMap<>();

        r.put("id", rs.getInt("id"));
        r.put("noteId", rs.getInt("note_id"));
        r.put("etudiantId", rs.getInt("etudiant_id"));
        r.put("motif", rs.getString("motif"));
        r.put("statut", rs.getString("statut"));
        r.put("reponse", rs.getString("reponse"));
        r.put("deposeeLe", rs.getString("deposee_le"));

        return r;
    }

    public List<Map<String, Object>> parEtudiant(int etudiantId)
            throws SQLException {

        List<Map<String, Object>> liste = new ArrayList<>();

        String sql = "SELECT * FROM reclamation "
                   + "WHERE etudiant_id = ? ORDER BY id";

        try (Connection c = Base.connexion();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, etudiantId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(lire(rs));
                }
            }
        }

        return liste;
    }

    public Map<String, Object> trouver(int id)
            throws SQLException, ErreurDepot {

        String sql = "SELECT * FROM reclamation WHERE id = ?";

        try (Connection c = Base.connexion();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return lire(rs);
                }
            }
        }

        throw new ErreurDepot(404, "Reclamation introuvable");
    }

    public int deposer(int etudiantId, int noteId, String motif)
            throws SQLException, ErreurDepot {

        if (motif == null || motif.length() < 10
                || motif.length() > 500) {
            throw new ErreurDepot(400, "Motif invalide");
        }

        try (Connection c = Base.connexion()) {

            String verification =
                "SELECT id FROM note WHERE id = ? AND etudiant_id = ?";

            try (PreparedStatement ps = c.prepareStatement(verification)) {

                ps.setInt(1, noteId);
                ps.setInt(2, etudiantId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new ErreurDepot(404, "Note introuvable");
                    }
                }
            }

            String insertion =
                "INSERT INTO reclamation (note_id, etudiant_id, motif) "
                + "VALUES (?, ?, ?)";

            try (PreparedStatement ps = c.prepareStatement(
                    insertion, Statement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, noteId);
                ps.setInt(2, etudiantId);
                ps.setString(3, motif);

                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }

                throw new SQLException("Identifiant non genere");

            } catch (SQLException e) {
                if ("23505".equals(e.getSQLState())) {
                    throw new ErreurDepot(409,
                        "Cette note a deja une reclamation");
                }
                throw e;
            }
        }
    }
}
