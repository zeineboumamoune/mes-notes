package mr.fst.mesnotes;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/api/notes")
public class NotesServlet extends HttpServlet {

    private final NoteDao dao = new NoteDao();
    private final Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        resp.setContentType("application/json;charset=UTF-8");

        try {
            int etudiantId = Integer.parseInt(req.getParameter("etudiant"));

            List<Map<String, Object>> notes =
                    dao.parEtudiant(etudiantId);

            resp.getWriter().write(gson.toJson(notes));

        } catch (NumberFormatException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);

            resp.getWriter().write(
                gson.toJson(Map.of(
                    "erreur", "validation",
                    "message", "Identifiant étudiant invalide."
                ))
            );

        } catch (SQLException e) {
            e.printStackTrace();

            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);

            resp.getWriter().write(
                gson.toJson(Map.of(
                    "erreur", "interne",
                    "message", "Erreur interne."
                ))
            );
        }
    }
}
