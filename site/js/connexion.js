const form = document.querySelector("#connexion");
const message = document.querySelector("#message");

form.addEventListener("submit", async (e) => {
    e.preventDefault();

    const email = form.elements.email.value;
    const motDePasse = form.elements.motDePasse.value;

    try {
        const donnees = await appeler("/api/auth/connexion", {
            methode: "POST",
            corps: { email, motDePasse }
        });

        sessionStorage.setItem("jeton", donnees.jeton);
        sessionStorage.setItem(
            "utilisateur",
            JSON.stringify(donnees.utilisateur)
        );

        if (donnees.utilisateur.role === "enseignant") {
            location.href = "saisie.html";
        } else {
            location.href = "mes-notes.html";
        }

    } catch (err) {
        message.textContent = err.message;
    }
});
