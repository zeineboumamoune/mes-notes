async function afficherNotes() {
    if (!jeton()) {
        location.href = "index.html";
        return;
    }

    try {
        const matieres = await appeler("/api/matieres");
        const notes = await appeler("/api/notes");

        const cartes = document.querySelector("#cartes");
        cartes.textContent = "";

        function nomMatiere(id) {
            return matieres.find(m => m.id === id)?.intitule;
        }

        for (const n of notes) {
            const carte = document.createElement("article");
            carte.className = "carte";

            const titre = document.createElement("h2");
            titre.textContent = nomMatiere(n.matiereId);

            const valeur = document.createElement("p");
            valeur.textContent = `${n.valeur}/20`;

            const commentaire = document.createElement("p");
            commentaire.textContent = n.commentaire ?? "";

            carte.append(titre, valeur, commentaire);

            if (n.valeur < 10) {
                carte.classList.add("insuffisant");
                carte.querySelector("p").textContent += " (insuffisant)";
            }

            cartes.append(carte);
        }

    } catch (err) {
        document.querySelector("#message").textContent = err.message;
    }
}

afficherNotes();

