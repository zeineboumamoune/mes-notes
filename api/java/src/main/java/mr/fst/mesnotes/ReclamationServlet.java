package mr.fst.mesnotes;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/api/reclamations/*")
public class ReclamationServlet extends HttpServlet {

    private final DepotDao dao = new DepotDao();
    private final Gson gson = new Gson();

    private void envoyerErreur(HttpServletResponse resp, int code,
                               String message, String champ)
            throws IOException {

        resp.setStatus(code);

        if (champ == null) {
            resp.getWriter().write(gson.toJson(Map.of(
                "erreur", "erreur",
                "message", message,
                "champs", Map.of()
            )));
        } else {
            resp.getWriter().write(gson.toJson(Map.of(
                "erreur", "validation",
                "message", message,
                "champs", Map.of(champ, message)
            )));
        }
    }

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws IOException {

        resp.setContentType("application/json;charset=UTF-8");

        try {
            String chemin = req.getPathInfo();

            // Liste des réclamations d'un étudiant
            if (chemin == null || chemin.equals("/")) {

                String valeur = req.getParameter("etudiant");

                if (valeur == null) {
                    envoyerErreur(resp, 400,
                        "Le paramètre etudiant est obligatoire.",
                        "etudiant");
                    return;
                }

                int etudiantId = Integer.parseInt(valeur);

                resp.getWriter().write(
                    gson.toJson(dao.parEtudiant(etudiantId))
                );

            // Une seule réclamation
            } else {
                int id = Integer.parseInt(chemin.substring(1));

                resp.getWriter().write(
                    gson.toJson(dao.trouver(id))
                );
            }

        } catch (NumberFormatException e) {
            envoyerErreur(resp, 400,
                "Un nombre entier est attendu.", "id");

        } catch (DepotDao.ErreurDepot e) {
            envoyerErreur(resp, e.code, e.getMessage(), null);

        } catch (SQLException e) {
            envoyerErreur(resp, 500,
                "Erreur interne.", null);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
            throws IOException {

        resp.setContentType("application/json;charset=UTF-8");

        try {
            JsonElement element =
                JsonParser.parseReader(req.getReader());

            if (!element.isJsonObject()) {
                envoyerErreur(resp, 400,
                    "Un objet JSON est attendu.", "json");
                return;
            }

            JsonObject json = element.getAsJsonObject();

            // Vérification de etudiantId
            if (!json.has("etudiantId")
                    || !json.get("etudiantId").isJsonPrimitive()
                    || !json.get("etudiantId")
                            .getAsJsonPrimitive().isNumber()) {

                envoyerErreur(resp, 400,
                    "etudiantId doit être un nombre.",
                    "etudiantId");
                return;
            }

            // Vérification de noteId
            if (!json.has("noteId")
                    || !json.get("noteId").isJsonPrimitive()
                    || !json.get("noteId")
                            .getAsJsonPrimitive().isNumber()) {

                envoyerErreur(resp, 400,
                    "noteId doit être un nombre.",
                    "noteId");
                return;
            }

            // Vérification du motif
            if (!json.has("motif")
                    || !json.get("motif").isJsonPrimitive()
                    || !json.get("motif")
                            .getAsJsonPrimitive().isString()) {

                envoyerErreur(resp, 400,
                    "Le motif doit être un texte.",
                    "motif");
                return;
            }

            int etudiantId = json.get("etudiantId").getAsInt();
            int noteId = json.get("noteId").getAsInt();
            String motif = json.get("motif").getAsString();

            if (motif.length() < 10 || motif.length() > 500) {
                envoyerErreur(resp, 400,
                    "Le motif doit contenir entre 10 et 500 caractères.",
                    "motif");
                return;
            }

            int id = dao.deposer(etudiantId, noteId, motif);

            resp.setStatus(201);
            resp.setHeader(
                "Location",
                "/api/reclamations/" + id
            );

            resp.getWriter().write(
                gson.toJson(dao.trouver(id))
            );

        } catch (JsonParseException e) {
            envoyerErreur(resp, 400,
                "JSON mal formé.", "json");

        } catch (DepotDao.ErreurDepot e) {
            envoyerErreur(resp, e.code,
                e.getMessage(), null);

        } catch (SQLException e) {
            envoyerErreur(resp, 500,
                "Erreur interne.", null);
        }
    }
}
