#!/usr/bin/env bash
B=http://localhost:3000
T=$(curl -s -X POST "$B/api/auth/connexion" -H "Content-Type: application/json" -d '{"email":"prof@fst.mr","motDePasse":"Prof2026!"}' | python -c "import sys,json; print(json.load(sys.stdin)['jeton'])")
code=$(curl -s -o /dev/null -w "%{http_code}" "$B/api/etudiants" -H "Authorization: Bearer $T")
echo "GET /api/etudiants : attendu 200, obtenu $code"
code=$(curl -s -o /dev/null -w "%{http_code}" "$B/api/moi" -H "Authorization: Bearer $T")
echo "GET /api/moi : attendu 200, obtenu $code"
reponse=$(curl -s -w "\n%{http_code}" -X POST "$B/api/notes" -H "Authorization: Bearer $T" -H "Content-Type: application/json" -d '{"etudiantId":4,"matiereId":1,"valeur":15,"commentaire":"Test scenario"}')
code=$(echo "$reponse" | tail -n 1)
id=$(echo "$reponse" | sed '$d' | python -c "import sys,json; print(json.load(sys.stdin)['id'])")
echo "POST /api/notes : attendu 201, obtenu $code"
code=$(curl -s -o /dev/null -w "%{http_code}" -X PATCH "$B/api/notes/$id" -H "Authorization: Bearer $T" -H "Content-Type: application/json" -d '{"valeur":16}')
echo "PATCH /api/notes/$id : attendu 200, obtenu $code"
code=$(curl -s -o /dev/null -w "%{http_code}" -X DELETE "$B/api/notes/$id" -H "Authorization: Bearer $T")
echo "DELETE /api/notes/$id : attendu 204, obtenu $code"
code=$(curl -s -o /dev/null -w "%{http_code}" -X POST "$B/api/notes" -H "Authorization: Bearer $T" -H "Content-Type: application/json" -d '{"etudiantId":4,"matiereId":1,"valeur":25}')
echo "POST /api/notes valeur=25 : attendu 400, obtenu $code"
code=$(curl -s -o /dev/null -w "%{http_code}" "$B/api/etudiants")
echo "GET /api/etudiants sans jeton : attendu 401, obtenu $code"
E=$(curl -s -X POST "$B/api/auth/connexion" -H "Content-Type: application/json" -d '{"email":"etudiant1@fst.mr","motDePasse":"Etu2026!"}' | python -c "import sys,json; print(json.load(sys.stdin)['jeton'])")
code=$(curl -s -o /dev/null -w "%{http_code}" -X POST "$B/api/notes" -H "Authorization: Bearer $E" -H "Content-Type: application/json" -d '{"etudiantId":3,"matiereId":1,"valeur":15}')
echo "POST /api/notes par étudiant : attendu 403, obtenu $code"