<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Mes reclamations</title>
</head>

<body>

<h1>Mes réclamations</h1>

<c:if test="${not empty erreur}">
    <p role="alert">
        <c:out value="${erreur}"/>
    </p>
</c:if>

<form method="post">

    <label for="noteId">Note</label>

    <select name="noteId" id="noteId" required>
        <c:forEach var="n" items="${notes}">
            <option value="<c:out value='${n.id}'/>"
                <c:if test="${n.id == noteId}">selected</c:if>>
                Note <c:out value="${n.id}"/> :
                <c:out value="${n.valeur}"/>/20
            </option>
        </c:forEach>
    </select>

    <br><br>

    <label for="motif">Motif</label>

    <textarea id="motif" name="motif"
        required minlength="10"
        maxlength="500"><c:out value="${motif}"/></textarea>

    <br><br>

    <button type="submit">Déposer</button>

</form>

<h2>Liste des réclamations</h2>

<table border="1">
    <tr>
        <th>Note</th>
        <th>Motif</th>
        <th>Statut</th>
        <th>Réponse</th>
        <th>Date</th>
    </tr>

    <c:forEach var="r" items="${reclamations}">
        <tr>
            <td>
                <c:forEach var="n" items="${notes}">
                    <c:if test="${n.id == r.noteId}">
                        <c:out value="${n.valeur}"/>/20
                    </c:if>
                </c:forEach>
            </td>
            <td><c:out value="${r.motif}"/></td>
            <td><c:out value="${r.statut}"/></td>
            <td><c:out value="${r.reponse}"/></td>
            <td><c:out value="${r.deposeeLe}"/></td>
        </tr>
    </c:forEach>

</table>

</body>
</html>
