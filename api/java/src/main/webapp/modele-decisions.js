
"use strict";

const ModeleDecisions = {
    async chargerReclamations() {
        const response = await fetch("/api/decisions");

        if (!response.ok) {
            throw new Error("Impossible de charger les réclamations.");
        }

        return await response.json();
    },

    async envoyerDecision(id, decision) {
        const response = await fetch(`/api/decisions/${encodeURIComponent(id)}`, {
            method: "PUT",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(decision)
        });

        let resultat;

        try {
            resultat = await response.json();
        } catch {
            resultat = {};
        }

        if (!response.ok) {
            const erreur = new Error(
                resultat.message || "Une erreur est survenue."
            );

            erreur.status = response.status;
            throw erreur;
        }

        return resultat;
    }
};
