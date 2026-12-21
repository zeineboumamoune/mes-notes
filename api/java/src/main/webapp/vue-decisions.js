
"use strict";

const VueDecisions = {
    liste: document.getElementById("liste-reclamations"),
    filtre: document.getElementById("filtre-matiere"),
    message: document.getElementById("message-global"),

    afficherMessage(texte, type = "info") {
        this.message.textContent = texte;
        this.message.className = `message ${type}`;
    },

    effacerMessage() {
        this.message.textContent = "";
        this.message.className = "message";
    },

    afficherChargement() {
        this.liste.textContent = "Chargement des réclamations...";
    },

    afficherErreur(texte) {
        this.liste.textContent = texte;
    },

    remplirFiltre(reclamations) {
        const matieres = [
            ...new Set(reclamations.map(r => r.matiere))
        ].sort();

        this.filtre.replaceChildren();

        const optionToutes = document.createElement("option");
        optionToutes.value = "";
        optionToutes.textContent = "Toutes les matières";
        this.filtre.appendChild(optionToutes);

        matieres.forEach(matiere => {
            const option = document.createElement("option");
            option.value = matiere;
            option.textContent = matiere;
            this.filtre.appendChild(option);
        });
    },

    afficherReclamations(reclamations) {
        this.liste.replaceChildren();

        if (reclamations.length === 0) {
            const message = document.createElement("p");
            message.textContent = "Aucune réclamation à traiter.";
            this.liste.appendChild(message);
            return;
        }

        reclamations.forEach(reclamation => {
            this.liste.appendChild(this.creerCarte(reclamation));
        });
    },

    creerCarte(reclamation) {
        const carte = document.createElement("article");
        carte.className = "reclamation-card";

        const titre = document.createElement("h3");
        titre.textContent = reclamation.matiere || "Matière inconnue";
        carte.appendChild(titre);

        const etudiant = document.createElement("p");
        etudiant.textContent = `Étudiant : ${reclamation.etudiantId}`;
        carte.appendChild(etudiant);

        const note = document.createElement("p");
        note.textContent = `Note actuelle : ${reclamation.valeurActuelle}`;
        carte.appendChild(note);

        const motif = document.createElement("p");
        motif.className = "motif";
        motif.textContent = `Motif : ${reclamation.motif}`;
        carte.appendChild(motif);

        const date = document.createElement("p");
        date.textContent = `Déposée le : ${reclamation.deposeeLe}`;
        carte.appendChild(date);

        const formulaire = document.createElement("form");
        formulaire.className = "form-decision";
        formulaire.dataset.id = reclamation.id;

        const labelStatut = document.createElement("label");
        labelStatut.textContent = "Décision :";

        const statut = document.createElement("select");
        statut.name = "statut";
        statut.required = true;

        const optionAcceptee = document.createElement("option");
        optionAcceptee.value = "acceptee";
        optionAcceptee.textContent = "Accepter";

        const optionRefusee = document.createElement("option");
        optionRefusee.value = "refusee";
        optionRefusee.textContent = "Refuser";

        statut.append(optionAcceptee, optionRefusee);
        labelStatut.appendChild(statut);

        const labelValeur = document.createElement("label");
        labelValeur.textContent = "Nouvelle note (facultative) :";

        const nouvelleValeur = document.createElement("input");
        nouvelleValeur.type = "number";
        nouvelleValeur.name = "nouvelleValeur";
        nouvelleValeur.min = "0";
        nouvelleValeur.max = "20";
        nouvelleValeur.step = "0.01";
        nouvelleValeur.placeholder = "Exemple : 11.5";
        labelValeur.appendChild(nouvelleValeur);

        const labelReponse = document.createElement("label");
        labelReponse.textContent = "Réponse à l'étudiant :";

        const reponse = document.createElement("textarea");
        reponse.name = "reponse";
        reponse.required = true;
        reponse.maxLength = 500;
        reponse.rows = 3;
        reponse.placeholder = "Saisir votre réponse";
        labelReponse.appendChild(reponse);

        const erreur = document.createElement("p");
        erreur.className = "form-error";
        erreur.setAttribute("role", "alert");

        const bouton = document.createElement("button");
        bouton.type = "submit";
        bouton.textContent = "Envoyer la décision";

        formulaire.append(
            labelStatut,
            labelValeur,
            labelReponse,
            erreur,
            bouton
        );

        carte.appendChild(formulaire);
        return carte;
    },

    afficherErreurFormulaire(formulaire, texte) {
        formulaire.querySelector(".form-error").textContent = texte;
    },

    viderErreurFormulaire(formulaire) {
        formulaire.querySelector(".form-error").textContent = "";
    },

    afficherConfirmation(resultat) {
        this.afficherMessage(
            `Décision enregistrée : ${resultat.statut}. Note finale : ${resultat.valeurNote}.`,
            "success"
        );
    }
};
