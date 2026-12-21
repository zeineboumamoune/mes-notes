
"use strict";

const ControleurDecisions = {
    reclamations: [],

    async initialiser() {
        VueDecisions.filtre.addEventListener("change", () => {
            this.filtrerReclamations();
        });

        VueDecisions.liste.addEventListener("submit", async (event) => {
            if (event.target.matches(".form-decision")) {
                event.preventDefault();
                await this.traiterDecision(event.target);
            }
        });

        await this.charger();
    },

    async charger() {
        VueDecisions.afficherChargement();
        VueDecisions.effacerMessage();

        try {
            this.reclamations = await ModeleDecisions.chargerReclamations();
            VueDecisions.remplirFiltre(this.reclamations);
            this.filtrerReclamations();
        } catch (erreur) {
            VueDecisions.afficherErreur(
                "Erreur lors du chargement des réclamations."
            );
            VueDecisions.afficherMessage(erreur.message, "error");
        }
    },

    filtrerReclamations() {
        const matiereChoisie = VueDecisions.filtre.value;

        const resultat = matiereChoisie
            ? this.reclamations.filter(
                r => r.matiere === matiereChoisie
            )
            : this.reclamations;

        VueDecisions.afficherReclamations(resultat);
    },

    async traiterDecision(formulaire) {
        VueDecisions.viderErreurFormulaire(formulaire);

        const id = formulaire.dataset.id;
        const statut = formulaire.elements.statut.value;
        const reponse = formulaire.elements.reponse.value.trim();
        const valeurSaisie = formulaire.elements.nouvelleValeur.value;

        if (reponse.length === 0) {
            VueDecisions.afficherErreurFormulaire(
                formulaire,
                "La réponse est obligatoire."
            );
            return;
        }

        if (reponse.length > 500) {
            VueDecisions.afficherErreurFormulaire(
                formulaire,
                "La réponse ne doit pas dépasser 500 caractères."
            );
            return;
        }

        if (valeurSaisie !== "" && statut !== "acceptee") {
            VueDecisions.afficherErreurFormulaire(
                formulaire,
                "Une nouvelle note est autorisée uniquement si la réclamation est acceptée."
            );
            return;
        }

        const decision = {
            statut: statut,
            reponse: reponse
        };

        if (valeurSaisie !== "") {
            const valeur = Number(valeurSaisie);

            if (
                !Number.isFinite(valeur) ||
                valeur < 0 ||
                valeur > 20 ||
                !/^\d+(\.\d{1,2})?$/.test(valeurSaisie)
            ) {
                VueDecisions.afficherErreurFormulaire(
                    formulaire,
                    "La nouvelle note doit être comprise entre 0 et 20 avec deux décimales maximum."
                );
                return;
            }

            decision.nouvelleValeur = valeur;
        }

        const bouton = formulaire.querySelector("button[type='submit']");
        bouton.disabled = true;
        bouton.textContent = "Envoi en cours...";

        try {
            const resultat = await ModeleDecisions.envoyerDecision(
                id,
                decision
            );

            VueDecisions.afficherConfirmation(resultat);
            await this.charger();

        } catch (erreur) {
            if (erreur.status === 400) {
                VueDecisions.afficherErreurFormulaire(formulaire, erreur.message);
            } else if (erreur.status === 404) {
                VueDecisions.afficherErreurFormulaire(
                    formulaire,
                    "Cette réclamation n'existe pas."
                );
            } else if (erreur.status === 409) {
                VueDecisions.afficherErreurFormulaire(
                    formulaire,
                    "Cette réclamation a déjà été traitée."
                );
            } else {
                VueDecisions.afficherErreurFormulaire(
                    formulaire,
                    "Erreur serveur. Veuillez réessayer."
                );
            }
        } finally {
            bouton.disabled = false;
            bouton.textContent = "Envoyer la décision";
        }
    }
};

document.addEventListener("DOMContentLoaded", () => {
    ControleurDecisions.initialiser();
});

