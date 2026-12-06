
package mr.fst.mesnotes;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/releve")
public class ReleveServlet extends HttpServlet {

    private final NoteDao dao = new NoteDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        try {
            int etudiantId = Integer.parseInt(req.getParameter("etudiant"));

            List<Map<String, Object>> notes = dao.parEtudiant(etudiantId);

            req.setAttribute("etudiant", etudiantId);
            req.setAttribute("notes", notes);

            RequestDispatcher dispatcher =
                    req.getRequestDispatcher("/WEB-INF/releve.jsp");

            dispatcher.forward(req, resp);

        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);

        } catch (SQLException e) {
            e.printStackTrace();
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        try {
            int etudiantId = Integer.parseInt(req.getParameter("etudiant"));
            int matiereId = Integer.parseInt(req.getParameter("matiereId"));
            double valeur = Double.parseDouble(req.getParameter("valeur"));
            String commentaire = req.getParameter("commentaire");

            if (matiereId < 1 || matiereId > 5
                    || valeur < 0 || valeur > 20
                    || commentaire == null || commentaire.length() > 500) {

                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                req.setAttribute("erreur", "Données invalides.");

                List<Map<String, Object>> notes = dao.parEtudiant(etudiantId);

                req.setAttribute("etudiant", etudiantId);
                req.setAttribute("notes", notes);

                req.getRequestDispatcher("/WEB-INF/releve.jsp")
                        .forward(req, resp);
                return;
            }

            dao.ajouter(etudiantId, matiereId, valeur, commentaire);

            resp.sendRedirect("releve?etudiant=" + etudiantId);

        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);

        } catch (SQLException e) {
            e.printStackTrace();
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }
}
