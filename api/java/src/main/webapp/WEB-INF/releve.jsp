<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Relevé de l'étudiant ${etudiant}</title>
</head>
<body>

    <h1>Relevé de l'étudiant ${etudiant}</h1>

    <c:if test="${not empty erreur}">
        <p style="color:red;">${erreur}</p>
    </c:if>

    <table border="1">
        <thead>
            <tr>
                <th>Matière</th>
                <th>Note</th>
                <th>Commentaire</th>
            </tr>
        </thead>

        <tbody>
            <c:forEach var="n" items="${notes}">
                <tr>
                    <td>${n.matiereId}</td>
                    <td>${n.valeur}</td>
                    <td><c:out value="${n.commentaire}"/></td>
                </tr>
            </c:forEach>
        </tbody>
    </table>

    <h2>Ajouter une note</h2>

    <form method="post" action="releve">
        <input type="hidden" name="etudiant" value="${etudiant}">

        <label for="matiereId">Matière :</label>
        <input type="number" id="matiereId" name="matiereId"
               min="1" max="5" required>
        <br><br>

        <label for="valeur">Note :</label>
        <input type="number" id="valeur" name="valeur"
               min="0" max="20" step="0.01" required>
        <br><br>

        <label for="commentaire">Commentaire :</label>
        <input type="text" id="commentaire" name="commentaire"
               maxlength="500">
        <br><br>

        <button type="submit">Ajouter</button>
    </form>

</body>
</html>
