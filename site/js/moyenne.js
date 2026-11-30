async function afficherMoyenne() {
    if (!jeton()) {
        location.href = "index.html";
        return;
    }

    try {
        const utilisateur = JSON.parse(
            sessionStorage.getItem("utilisateur")
        );

        const donnees = await appeler(
            `/api/etudiants/${utilisateur.id}/moyenne`
        );

        document.querySelector("#moyenne").textContent=
            `Moyenne : ${donnees.moyenne}/20`;

        document.querySelector("#resultat").textContent =
            `Résultat : ${donnees.admis ? "Admis" : "Non admis"}`;

    } catch (err) {
        document.querySelector("#message").textContent = err.message;
    }
}

afficherMoyenne();

