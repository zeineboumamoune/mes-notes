
const Modele = {
    matieres: [],
    notes: [],

    async charger() {
        this.matieres = await appeler("/api/matieres");
        this.notes = await appeler("/api/notes");
    },

    ajouter(note) {
        this.notes.push(note);
    },

    nomMatiere(id) {
        return this.matieres.find(m => m.id === id)?.intitule;
    },

    estInsuffisante(note) {
        return note.valeur < 10;
    }
};
