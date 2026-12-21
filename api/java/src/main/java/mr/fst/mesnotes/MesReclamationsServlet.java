package mr.fst.mesnotes;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/mes-reclamations")
public class MesReclamationsServlet extends HttpServlet {

    private final NoteDao noteDao = new NoteDao();
    private final DepotDao depotDao = new DepotDao();

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws ServletException, IOException {

        try {
            int etudiantId =
                Integer.parseInt(req.getParameter("etudiant"));

            req.setAttribute("etudiant", etudiantId);

            req.setAttribute("notes",
                noteDao.parEtudiant(etudiantId));

            req.setAttribute("reclamations",
                depotDao.parEtudiant(etudiantId));

        } catch (NumberFormatException e) {
            resp.setStatus(400);
            req.setAttribute("erreur", "Etudiant invalide");

        } catch (SQLException e) {
            resp.sendError(500);
            return;
        }

        req.getRequestDispatcher("/WEB-INF/mes-reclamations.jsp")
            .forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String motif = req.getParameter("motif");

        try {
            int etudiantId =
                Integer.parseInt(req.getParameter("etudiant"));

            int noteId =
                Integer.parseInt(req.getParameter("noteId"));

            req.setAttribute("noteId", noteId);

            depotDao.deposer(etudiantId, noteId, motif);

            resp.sendRedirect(
                "mes-reclamations?etudiant=" + etudiantId
            );
            return;

        } catch (NumberFormatException e) {
            resp.setStatus(400);
            req.setAttribute("erreur", "Identifiant invalide");

        } catch (DepotDao.ErreurDepot e) {
            resp.setStatus(e.code);
            req.setAttribute("erreur", e.getMessage());

        } catch (SQLException e) {
            resp.sendError(500);
            return;
        }

        req.setAttribute("motif", motif);
        doGet(req, resp);
    }
}
