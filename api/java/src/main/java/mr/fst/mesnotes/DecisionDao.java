package mr.fst.mesnotes;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DecisionDao {

    public List<Map<String, Object>> aTraiter() throws SQLException {

        String sql = """
            SELECT
                r.id,
                r.note_id,
                r.etudiant_id,
                m.intitule AS matiere,
                n.valeur AS valeur_actuelle,
                r.motif,
                r.deposee_le
            FROM reclamation r
            JOIN note n ON r.note_id = n.id
            JOIN matiere m ON n.matiere_id = m.id
            WHERE r.statut = 'ouverte'
            ORDER BY r.deposee_le ASC
            """;

        List<Map<String, Object>> reclamations = new ArrayList<>();

        try (Connection conn = Base.connexion();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                Map<String, Object> reclamation = new LinkedHashMap<>();

                reclamation.put("id", rs.getInt("id"));
                reclamation.put("noteId", rs.getInt("note_id"));
                reclamation.put("etudiantId", rs.getInt("etudiant_id"));
                reclamation.put("matiere", rs.getString("matiere"));
                reclamation.put("valeurActuelle", rs.getBigDecimal("valeur_actuelle"));
                reclamation.put("motif", rs.getString("motif"));
                reclamation.put("deposeeLe", rs.getTimestamp("deposee_le").toString());

                reclamations.add(reclamation);
            }
        }

        return reclamations;
    }

    public Map<String, Object> decider(
            int id,
            String statut,
            String reponse,
            Double nouvelleValeur
    ) throws SQLException, DecisionInconnueException,
             DecisionDejaTraiteeException {

        try (Connection conn = Base.connexion()) {

            conn.setAutoCommit(false);

            try {

                int noteId;
                String statutActuel;

                String sqlVerif = """
                    SELECT note_id, statut
                    FROM reclamation
                    WHERE id = ?
                    FOR UPDATE
                    """;

                try (PreparedStatement stmt = conn.prepareStatement(sqlVerif)) {

                    stmt.setInt(1, id);

                    try (ResultSet rs = stmt.executeQuery()) {

                        if (!rs.next()) {
                            throw new DecisionInconnueException();
                        }

                        noteId = rs.getInt("note_id");
                        statutActuel = rs.getString("statut");
                    }
                }

                if (!"ouverte".equals(statutActuel)) {
                    throw new DecisionDejaTraiteeException();
                }

                if (nouvelleValeur != null) {

                    String sqlNote = """
                        UPDATE note
                        SET valeur = ?
                        WHERE id = ?
                        """;

                    try (PreparedStatement stmt = conn.prepareStatement(sqlNote)) {

                        stmt.setBigDecimal(1, BigDecimal.valueOf(nouvelleValeur));
                        stmt.setInt(2, noteId);
                        stmt.executeUpdate();
                    }
                }

                String sqlDecision = """
                    UPDATE reclamation
                    SET statut = ?, reponse = ?
                    WHERE id = ?
                    """;

                try (PreparedStatement stmt = conn.prepareStatement(sqlDecision)) {

                    stmt.setString(1, statut);
                    stmt.setString(2, reponse);
                    stmt.setInt(3, id);
                    stmt.executeUpdate();
                }

                BigDecimal valeurNote;

                String sqlValeur = """
                    SELECT valeur
                    FROM note
                    WHERE id = ?
                    """;

                try (PreparedStatement stmt = conn.prepareStatement(sqlValeur)) {

                    stmt.setInt(1, noteId);

                    try (ResultSet rs = stmt.executeQuery()) {
                        rs.next();
                        valeurNote = rs.getBigDecimal("valeur");
                    }
                }

                conn.commit();

                Map<String, Object> resultat = new LinkedHashMap<>();

                resultat.put("id", id);
                resultat.put("statut", statut);
                resultat.put("reponse", reponse);
                resultat.put("noteId", noteId);
                resultat.put("valeurNote", valeurNote);

                return resultat;

            } catch (DecisionInconnueException | DecisionDejaTraiteeException e) {

                conn.rollback();
                throw e;

            } catch (SQLException e) {

                conn.rollback();
                throw e;
            }
        }
    }

    public static class DecisionInconnueException extends Exception {
    }

    public static class DecisionDejaTraiteeException extends Exception {
    }
}