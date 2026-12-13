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


# Tests complémentaires

# Consultation des ressources par un étudiant
for route in moi matieres notes notes/1 etudiants/3/moyenne
do
    code=$(curl -s -o /dev/null -w "%{http_code}" \
    "$B/api/$route" -H "Authorization: Bearer $E")
    echo "GET /api/$route : attendu 200, obtenu $code"
done

# Mauvais mot de passe
code=$(curl -s -o /dev/null -w "%{http_code}" \
-X POST "$B/api/auth/connexion" \
-H "Content-Type: application/json" \
-d '{"email":"etudiant1@fst.mr","motDePasse":"incorrect"}')
echo "Mauvais mot de passe : attendu 401, obtenu $code"

# E-mail inexistant
code=$(curl -s -o /dev/null -w "%{http_code}" \
-X POST "$B/api/auth/connexion" \
-H "Content-Type: application/json" \
-d '{"email":"inconnu@fst.mr","motDePasse":"Etu2026!"}')
echo "E-mail inexistant : attendu 401, obtenu $code"

# Absence de jeton
code=$(curl -s -o /dev/null -w "%{http_code}" \
"$B/api/notes")
echo "GET /api/notes sans jeton : attendu 401, obtenu $code"

# Jeton tronqué
code=$(curl -s -o /dev/null -w "%{http_code}" \
"$B/api/notes" -H "Authorization: Bearer ${E:0:-10}")
echo "Jeton tronqué : attendu 401, obtenu $code"

# Deuxième suppression
code=$(curl -s -o /dev/null -w "%{http_code}" \
-X DELETE "$B/api/notes/$id" \
-H "Authorization: Bearer $T")
echo "Deuxième DELETE : attendu 404, obtenu $code"
# Tests API Java - Séance 6

J=http://localhost:8080

# GET /api/matieres
code=$(curl -s -o /dev/null -w "%{http_code}" "$J/api/matieres")
echo "GET Java /api/matieres : attendu 200, obtenu $code"

# GET /api/notes?etudiant=3
code=$(curl -s -o /dev/null -w "%{http_code}" "$J/api/notes?etudiant=3")
echo "GET Java /api/notes?etudiant=3 : attendu 200, obtenu $code"

# Identifiant invalide
code=$(curl -s -o /dev/null -w "%{http_code}" "$J/api/notes?etudiant=abc")
echo "GET Java etudiant=abc : attendu 400, obtenu $code"

# Tentative injection SQL
code=$(curl -s -o /dev/null -w "%{http_code}" "$J/api/notes?etudiant=3%20OR%201=1")
echo "GET Java injection OR : attendu 400, obtenu $code"

code=$(curl -s -o /dev/null -w "%{http_code}" "$J/api/notes?etudiant=3%20UNION%20SELECT%201")
echo "GET Java injection UNION : attendu 400, obtenu $code"

# Protection de WEB-INF
code=$(curl -s -o /dev/null -w "%{http_code}" "$J/releve?etudiant=3")
echo "GET Java /releve : attendu 200, obtenu $code"

code=$(curl -s -o /dev/null -w "%{http_code}" "$J/WEB-INF/releve.jsp")
echo "GET Java /WEB-INF/releve.jsp : attendu 404, obtenu $code"

# Validation des notes
code=$(curl -s -o /dev/null -w "%{http_code}" -X POST "$J/releve" \
-d "etudiant=3&matiereId=1&valeur=25&commentaire=Test")
echo "POST Java valeur=25 : attendu 400, obtenu $code"

# Ajout d'une note valide
code=$(curl -s -o /dev/null -w "%{http_code}" -X POST "$J/releve" \
-d "etudiant=3&matiereId=3&valeur=17&commentaire=Test")
echo "POST Java note valide : attendu 302, obtenu $code"

# Tests API Spring Boot - Seance 7

B3=http://localhost:8081

echo "===== Tests Spring Boot ====="

test_spring() {
    attendu=$1
    shift
    code=$(curl -s -o /dev/null -w "%{http_code}" "$@")
    echo "$* : attendu $attendu, obtenu $code"
}

test_spring 200 "$B3/api/matieres"
test_spring 200 "$B3/api/notes?etudiant=3"
test_spring 200 "$B3/api/etudiants/3/moyenne"

test_spring 400 "$B3/api/notes?etudiant=abc"
test_spring 400 "$B3/api/notes?etudiant=3%20OR%201%3D1"

reponse=$(curl -s -w "\n%{http_code}" \
-X POST "$B3/api/notes" \
-H "Content-Type: application/json" \
-d '{"etudiantId":4,"matiereId":2,"valeur":14.5,"commentaire":"Test Spring"}')

code=$(echo "$reponse" | tail -n 1)
id=$(echo "$reponse" | sed '$d' | python3 -c "import sys,json; print(json.load(sys.stdin)['id'])")

echo "POST Spring : attendu 201, obtenu $code"

test_spring 400 -X POST "$B3/api/notes" \
-H "Content-Type: application/json" \
-d '{"etudiantId":4,"matiereId":2,"valeur":25}'

test_spring 400 -X POST "$B3/api/notes" \
-H "Content-Type: application/json" \
-d '{"valeur":'

test_spring 200 -X PATCH "$B3/api/notes/$id" \
-H "Content-Type: application/json" \
-d '{"valeur":16}'

test_spring 204 -X DELETE "$B3/api/notes/$id"

test_spring 404 -X DELETE "$B3/api/notes/$id"

