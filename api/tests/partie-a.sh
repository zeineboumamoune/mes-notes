#!/usr/bin/env bash
# Lancer une fois sur les données de départ, avec Jetty sur le port 8080.
# Le dépôt réussi ajoute une réclamation sur la note 1 de l'étudiant 3.

base="http://localhost:8080"
api="$base/api/reclamations"
page="$base/mes-reclamations?etudiant=3"
erreurs=0

verifier() {
    local nom="$1" attendu="$2" obtenu
    shift 2
    # Les arguments restants sont les options et l'adresse de curl.
    obtenu=$(curl -sS --max-time 15 -o /dev/null -w '%{http_code}' "$@")
    if [ "$obtenu" = "$attendu" ]; then
        printf '%-33s attendu %s | obtenu %s   OK\n' "$nom" "$attendu" "$obtenu"
    else
        printf '%-33s attendu %s | obtenu %s   ECHEC\n' "$nom" "$attendu" "$obtenu"
        erreurs=$((erreurs + 1))
    fi
}

deposer() {
    verifier "$1" "$2" -H 'Content-Type: application/json' -d "$3" "$api"
}

# Lecture des réclamations
verifier "Liste de l'etudiant 3" 200 "$api?etudiant=3"
verifier "Etudiant manquant" 400 "$api"
verifier "Reclamation existante" 200 "$api/1"
verifier "Reclamation inconnue" 404 "$api/99999"

# Données invalides. La note 3 appartient à l'étudiant 4.
deposer "Motif trop court" 400 '{"etudiantId":3,"noteId":1,"motif":"abc"}'
deposer "Etudiant envoye en texte" 400 '{"etudiantId":"3","noteId":1,"motif":"Revoir ma note"}'
deposer "JSON mal forme" 400 '{"etudiantId":3,'
deposer "Note d'un autre etudiant" 404 '{"etudiantId":3,"noteId":3,"motif":"Revoir ma note"}'

# Même demande deux fois pour vérifier la contrainte UNIQUE.
corps='{"etudiantId":3,"noteId":1,"motif":"Revoir ma note"}'
deposer "Premier depot" 201 "$corps"
deposer "Second depot sur la meme note" 409 "$corps"

# Formulaire et vue JSP
verifier "Page de l'etudiant" 200 "$page"
verifier "Motif court par le formulaire" 400 -d 'noteId=1&motif=abc' "$page"
verifier "Acces direct a la JSP" 404 "$base/WEB-INF/mes-reclamations.jsp"

# Un code de sortie non nul signale qu'au moins un test a échoué.
exit "$erreurs"
