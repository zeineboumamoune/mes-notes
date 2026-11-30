const form = document.querySelector("#saisie");
const message = document.querySelector("#message");

async function chargerEtudiants() {
    if (!jeton()) {
        location.href = "index.html";
        return;
    }

    try {
        const etudiants = await appeler("/api/etudiants");
        const select = document.querySelector("#etudiantId");

        select.textContent = "";

        for (const e of etudiants) {
            const option = document.createElement("option");
            option.value = e.id;
            option.textContent = e.nom;
            select.append(option);
        }

    } catch (err) {
        message.textContent = err.message;
    }
}

form.addEventListener("submit", async (e) => {
    e.preventDefault();

    try {
        const note = await appeler("/api/notes", {
            methode: "POST",
            corps: {
                etudiantId: Number(form.elements.etudiantId.value),
                matiereId: Number(form.elements.matiereId.value),
                valeur: Number(form.elements.valeur.value),
                commentaire: form.elements.commentaire.value
            }
        });

        message.textContent = `Note publiée (n° ${note.id})`;
        form.reset();

    } catch (err) {
        if (err.statut === 400 && err.champs) {
            message.textContent = Object.entries(err.champs)
                .map(([champ, erreur]) => `${champ} : ${erreur}`)
                .join(" ; ");
        } else {
            message.textContent = err.message;
        }
    }
});

chargerEtudiants();
