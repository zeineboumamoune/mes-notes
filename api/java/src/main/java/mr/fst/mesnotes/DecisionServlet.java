
package mr.fst.mesnotes;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@WebServlet("/api/decisions/*")
public class DecisionServlet extends HttpServlet {

    private final DecisionDao dao = new DecisionDao();
    private final Gson gson = new Gson();

    // GET : afficher les réclamations ouvertes
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        try {
            List<Map<String, Object>> reclamations = dao.aTraiter();

            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().write(gson.toJson(reclamations));

        } catch (SQLException e) {
            erreur(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Erreur interne du serveur.");
        }
    }

    // PUT : accepter ou refuser une réclamation
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");

        // Vérifier l'identifiant dans l'URL
        String chemin = req.getPathInfo();

        if (chemin == null || !chemin.matches("/\\d+")) {
            erreur(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Identifiant invalide.");
            return;
        }

        int id;

        try {
            id = Integer.parseInt(chemin.substring(1));
        } catch (NumberFormatException e) {
            erreur(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Identifiant invalide.");
            return;
        }

        // Lire le JSON
        JsonObject json;

        try {
            json = JsonParser.parseReader(req.getReader()).getAsJsonObject();
        } catch (Exception e) {
            erreur(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "JSON invalide.");
            return;
        }

        // Vérifier statut
        if (!json.has("statut")
                || !json.get("statut").isJsonPrimitive()
                || !json.get("statut").getAsJsonPrimitive().isString()) {

            erreur(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Le statut est obligatoire.");
            return;
        }

        String statut = json.get("statut").getAsString();

        if (!statut.equals("acceptee") && !statut.equals("refusee")) {
            erreur(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "Statut invalide.");
            return;
        }

        // Vérifier réponse
        if (!json.has("reponse")
                || !json.get("reponse").isJsonPrimitive()
                || !json.get("reponse").getAsJsonPrimitive().isString()) {

            erreur(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "La réponse est obligatoire.");
            return;
        }

        String reponse = json.get("reponse").getAsString().trim();

        if (reponse.isEmpty() || reponse.length() > 500) {
            erreur(resp, HttpServletResponse.SC_BAD_REQUEST,
                    "La réponse doit contenir entre 1 et 500 caractères.");
            return;
        }

        // Vérifier nouvelleValeur si elle existe
        Double nouvelleValeur = null;

        if (json.has("nouvelleValeur")
                && !json.get("nouvelleValeur").isJsonNull()) {

            if (!json.get("nouvelleValeur").isJsonPrimitive()
                    || !json.get("nouvelleValeur")
                            .getAsJsonPrimitive().isNumber()) {

                erreur(resp, HttpServletResponse.SC_BAD_REQUEST,
                        "La nouvelle valeur doit être numérique.");
                return;
            }

            try {
                BigDecimal valeur =
                        json.get("nouvelleValeur").getAsBigDecimal();

                if (valeur.compareTo(BigDecimal.ZERO) < 0
                        || valeur.compareTo(BigDecimal.valueOf(20)) > 0
                        || valeur.stripTrailingZeros().scale() > 2) {

                    erreur(resp, HttpServletResponse.SC_BAD_REQUEST,
                            "La note doit être entre 0 et 20 avec deux décimales maximum.");
                    return;
                }

                nouvelleValeur = valeur.doubleValue();

            } catch (NumberFormatException e) {
                erreur(resp, HttpServletResponse.SC_BAD_REQUEST,
                        "Nouvelle valeur invalide.");
                return;
            }

            if (!statut.equals("acceptee")) {
                erreur(resp, HttpServletResponse.SC_BAD_REQUEST,
                        "Une nouvelle note est autorisée uniquement en cas d'acceptation.");
                return;
            }
        }

        // Enregistrer la décision
        try {
            Map<String, Object> resultat =
                    dao.decider(id, statut, reponse, nouvelleValeur);

            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().write(gson.toJson(resultat));

        } catch (DecisionDao.DecisionInconnueException e) {

            erreur(resp, HttpServletResponse.SC_NOT_FOUND,
                    "Réclamation introuvable.");

        } catch (DecisionDao.DecisionDejaTraiteeException e) {

            erreur(resp, HttpServletResponse.SC_CONFLICT,
                    "Cette réclamation a déjà été traitée.");

        } catch (SQLException e) {

            erreur(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Erreur interne du serveur.");
        }
    }

    // Envoyer une réponse JSON en cas d'erreur
    private void erreur(HttpServletResponse resp, int statut, String message)
            throws IOException {

        resp.setStatus(statut);

        JsonObject json = new JsonObject();
        json.addProperty("erreur", message);

        resp.getWriter().write(gson.toJson(json));
    }
}
