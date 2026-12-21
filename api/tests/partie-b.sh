#!/usr/bin/env bash

BASE="http://localhost:8080"
PASS=0
FAIL=0

test_status() {
    NAME="$1"
    EXPECTED="$2"
    shift 2
    CODE=$(curl -s -o response.tmp -w "%{http_code}" "$@")
    if [ "$CODE" = "$EXPECTED" ]; then
        echo "OK  - $NAME ($CODE)"
        PASS=$((PASS+1))
    else
        echo "FAIL- $NAME (expected $EXPECTED, got $CODE)"
        cat response.tmp
        echo
        FAIL=$((FAIL+1))
    fi
}

echo "=== Tests Partie B ==="

test_status "Liste des reclamations" 200 "$BASE/api/decisions"
test_status "ID non numerique" 400 -X PUT "$BASE/api/decisions/abc"
test_status "Reclamation inconnue" 404 -X PUT "$BASE/api/decisions/999" -H "Content-Type: application/json" -d '{"statut":"acceptee","reponse":"Test"}'
test_status "JSON mal forme" 400 -X PUT "$BASE/api/decisions/2" -H "Content-Type: application/json" -d '{bad json}'
test_status "Statut inconnu" 400 -X PUT "$BASE/api/decisions/2" -H "Content-Type: application/json" -d '{"statut":"autre","reponse":"Test"}'
test_status "Reponse vide" 400 -X PUT "$BASE/api/decisions/2" -H "Content-Type: application/json" -d '{"statut":"refusee","reponse":"   "}'
test_status "Nouvelle valeur avec refus" 400 -X PUT "$BASE/api/decisions/2" -H "Content-Type: application/json" -d '{"statut":"refusee","reponse":"Test","nouvelleValeur":10}'
test_status "Valeur superieure a 20" 400 -X PUT "$BASE/api/decisions/2" -H "Content-Type: application/json" -d '{"statut":"acceptee","reponse":"Test","nouvelleValeur":25}'
test_status "Acceptation avec nouvelle note" 200 -X PUT "$BASE/api/decisions/1" -H "Content-Type: application/json" -d '{"statut":"acceptee","reponse":"Verification effectuee","nouvelleValeur":11}'
test_status "Deuxieme decision sur la meme reclamation" 409 -X PUT "$BASE/api/decisions/1" -H "Content-Type: application/json" -d '{"statut":"refusee","reponse":"Deuxieme decision"}'
test_status "Verification des notes de l'etudiant 3" 200 "$BASE/api/notes?etudiant=3"

echo
echo "Resultat: $PASS tests OK, $FAIL tests echoues."
rm -f response.tmp
