
const Vue = {
    afficherNotes(notes, nomMatiere, estInsuffisante) {
        const cartes = document.querySelector("#cartes");
        cartes.textContent = "";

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

            if (estInsuffisante(n)) {
                carte.classList.add("insuffisant");
                valeur.textContent += " (insuffisant)";
            }

            cartes.append(carte);
        }
    },

    annoncer(texte) {
        const banniere = document.querySelector("#banniere");
        banniere.textContent = texte;
        banniere.hidden = false;

        setTimeout(() => {
            banniere.hidden = true;
        }, 5000);
    },

    erreur(texte) {
        document.querySelector("#message").textContent = texte;
    }
};
