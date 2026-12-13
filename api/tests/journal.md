# Journal de tests — Séance 2

## 1. Environnement de travail

- Système : Kali Linux
- Outils : Bash, curl, Node.js, npm, Python et Git.
- API : http://localhost:3000

## 2. Vérification du serveur

Commande :
curl -i http://localhost:3000/api/moi

Code obtenu : 401 Unauthorized.

Conclusion : Le serveur fonctionne et refuse
les requêtes sans jeton d'authentification.

## 3. Exécution du scénario existant

Commande :
./api/tests/scenario.sh

| Test | Attendu | Obtenu |
|---|---|---|
| GET /api/etudiants | 200 | 200 |
| GET /api/moi | 200 | 200 |
| POST /api/notes | 201 | 201 |
| PATCH /api/notes/82 | 200 | 200 |
| DELETE /api/notes/82 | 204 | 204 |
| POST valeur=25 | 400 | 400 |
| GET sans jeton | 401 | 401 |
| POST par un étudiant | 403 | 403 |

Conclusion : Les huit tests ont réussi.
Les codes obtenus correspondent aux codes attendus.
## 4. Tests d'authentification

### 4.1. Mauvais mot de passe

Commande :
curl -i -X POST http://localhost:3000/api/auth/connexion \
-H "Content-Type: application/json" \
-d '{"email":"etudiant1@fst.mr","motDePasse":"incorrect"}'

Code obtenu : 401 Unauthorized.

### 4.2. E-mail inexistant

Commande :
curl -i -X POST http://localhost:3000/api/auth/connexion \
-H "Content-Type: application/json" \
-d '{"email":"inconnu@fst.mr","motDePasse":"Etu2026!"}'

Code obtenu : 401 Unauthorized.

Conclusion : Les deux requêtes renvoient le même code
et le même message d'erreur. L'API ne révèle pas
l'existence d'un compte dans ces réponses, ce qui
limite l'énumération des utilisateurs.
### 4.3. Connexion réussie et récupération du jeton

Commande :
E=$(curl -s -X POST http://localhost:3000/api/auth/connexion \
-H "Content-Type: application/json" \
-d '{"email":"etudiant1@fst.mr","motDePasse":"Etu2026!"}' \
| python3 -c "import sys,json; print(json.load(sys.stdin)['jeton'])")

Résultat : Jeton récupéré avec succès.

## 5. Consultation des ressources

### 5.1. GET /api/moi

Commande :
curl -i http://localhost:3000/api/moi \
-H "Authorization: Bearer $E"

Code obtenu : 200 OK.

Conclusion : Le jeton est valide. L'utilisateur
authentifié possède l'identifiant 3 et le rôle étudiant.
### 5.2. GET /api/matieres

Commande :
curl -i http://localhost:3000/api/matieres \
-H "Authorization: Bearer $E"

Code obtenu : 200 OK.

Conclusion : L'étudiant peut consulter les cinq matières.

### 5.3. GET /api/notes

Commande :
curl -i http://localhost:3000/api/notes \
-H "Authorization: Bearer $E"

Code obtenu : 200 OK.

Conclusion : Les quatre notes retournées appartiennent
à l'étudiant authentifié (etudiantId = 3).
### 5.4. Consultation d'une note personnelle

Commande :
curl -i http://localhost:3000/api/notes/1 \
-H "Authorization: Bearer $E"

Code obtenu : 200 OK.

Conclusion : L'étudiant peut consulter sa propre note.

### 5.5. Consultation de la moyenne

Commande :
curl -i http://localhost:3000/api/etudiants/3/moyenne \
-H "Authorization: Bearer $E"

Code obtenu : 200 OK.

Résultat : moyenne = 12.72, admis = true.

Conclusion : L'étudiant peut consulter sa moyenne.


## 6. Tests de sécurité
### Authentification de l'enseignant

Commande :
T=$(curl -s -X POST http://localhost:3000/api/auth/connexion \
-H "Content-Type: application/json" \
-d '{"email":"prof@fst.mr","motDePasse":"Prof2026!"}' \
| python3 -c "import sys,json; print(json.load(sys.stdin)['jeton'])")

Résultat : Jeton enseignant récupéré avec succès.
### 6.1. Manipulation du filtre

Commande :
curl -i "http://localhost:3000/api/notes?etudiant=4" \
-H "Authorization: Bearer $E"

Code obtenu : 200 OK.

Conclusion : Le filtre ne permet pas de consulter
les notes d'un autre étudiant.

### 6.2. Accès non autorisé à une note

Commande :
curl -i http://localhost:3000/api/notes/10 \
-H "Authorization: Bearer $E"

Code obtenu : 404 Not Found.

Vérification avec le compte enseignant :
curl -i http://localhost:3000/api/notes/10 \
-H "Authorization: Bearer $T"

Code obtenu : 200 OK.

Conclusion : La note existe et appartient à
l'étudiant 5. L'API masque cette ressource
à l'étudiant non autorisé.

### 6.3. Création d'une note par un étudiant

Commande :
curl -i -X POST http://localhost:3000/api/notes \
-H "Authorization: Bearer $E" \
-H "Content-Type: application/json" \
-d '{"etudiantId":3,"matiereId":1,"valeur":20}'

Code obtenu : 403 Forbidden.

Conclusion : La création des notes est réservée
aux enseignants.

### 6.4. Absence de jeton

Commande :
curl -i http://localhost:3000/api/notes

Code obtenu : 401 Unauthorized.

Conclusion : L'authentification est obligatoire.

### 6.5. Jeton tronqué

Commande :
curl -i http://localhost:3000/api/notes \
-H "Authorization: Bearer ${E:0:-10}"

Code obtenu : 401 Unauthorized.

Conclusion : L'API rejette les jetons invalides.

### 6.6. Falsification du JWT

Commande de modification :
F=$(python3 - "$E" <<'PY'
import sys, json, base64

h, p, s = sys.argv[1].split(".")
data = json.loads(base64.urlsafe_b64decode(p + "=" * (-len(p) % 4)))
data["role"] = "enseignant"
p = base64.urlsafe_b64encode(json.dumps(data).encode()).decode().rstrip("=")
print(h + "." + p + "." + s)
PY
)

Commande de test :
curl -i http://localhost:3000/api/moi \
-H "Authorization: Bearer $F"

Code obtenu : 401 Unauthorized.

Conclusion : La modification du rôle dans le
payload sans recalculer la signature rend
le JWT invalide.
## 7. Opérations enseignant et validation

### 7.1. Création d'une note

Commande :
curl -i -X POST http://localhost:3000/api/notes \
-H "Authorization: Bearer $T" \
-H "Content-Type: application/json" \
-d '{"etudiantId":4,"matiereId":1,"valeur":15,"commentaire":"Test TP2"}'

Code obtenu : 201 Created.
Location : /api/notes/83

Conclusion : La note est créée avec l'identifiant 83.

### 7.2. Modification d'une note

Commande :
curl -i -X PATCH http://localhost:3000/api/notes/83 \
-H "Authorization: Bearer $T" \
-H "Content-Type: application/json" \
-d '{"valeur":16}'

Code obtenu : 200 OK.

Conclusion : La valeur de la note passe de 15 à 16.

### 7.3. Suppression et idempotence

Commande exécutée deux fois :
curl -i -X DELETE http://localhost:3000/api/notes/83 \
-H "Authorization: Bearer $T"

Premier résultat : 204 No Content.
Deuxième résultat : 404 Not Found.

Conclusion : DELETE est idempotent car l'état final
de la ressource reste identique malgré les codes
HTTP différents.

### 7.4. Valeur hors intervalle

Commande :
curl -i -X POST http://localhost:3000/api/notes \
-H "Authorization: Bearer $T" \
-H "Content-Type: application/json" \
-d '{"etudiantId":4,"matiereId":1,"valeur":25}'

Code obtenu : 400 Bad Request.

Champ invalide : valeur.
Message : nombre entre 0 et 20, deux décimales au plus.

Conclusion : L'API refuse les notes supérieures à 20.

### 7.5. Type de donnée incorrect

Commande :
curl -i -X POST http://localhost:3000/api/notes \
-H "Authorization: Bearer $T" \
-H "Content-Type: application/json" \
-d '{"etudiantId":4,"matiereId":1,"valeur":"quinze"}'

Code obtenu : 400 Bad Request.

Champ invalide : valeur.
Message : nombre entre 0 et 20, deux décimales au plus.

Conclusion : L'API exige une valeur numérique.

### 7.6. JSON mal formé

Commande :
curl -i -X POST http://localhost:3000/api/notes \
-H "Authorization: Bearer $T" \
-H "Content-Type: application/json" \
-d '{"etudiantId":4,"matiereId":1,"valeur":15'

Code obtenu : 400 Bad Request.
Message : JSON mal formé.
Champ "champs" : absent.

Conclusion : L'API rejette les JSON syntaxiquement invalides.

### 7.7. Non-idempotence de POST

Commande exécutée deux fois :
curl -i -X POST http://localhost:3000/api/notes \
-H "Authorization: Bearer $T" \
-H "Content-Type: application/json" \
-d '{"etudiantId":4,"matiereId":1,"valeur":15}'

Premier résultat : 201 Created, id = 84.
Deuxième résultat : 201 Created, id = 85.

Conclusion : Deux requêtes POST identiques créent
deux ressources distinctes. POST n'est donc pas
idempotent dans ce cas.

### 7.8. Protection des champs non modifiables

Commande :
curl -i -X PATCH http://localhost:3000/api/notes/1 \
-H "Authorization: Bearer $T" \
-H "Content-Type: application/json" \
-d '{"valeur":12,"etudiantId":9}'

Code obtenu : 200 OK.

Résultat : valeur = 12, etudiantId = 3.

Conclusion : L'API modifie la valeur de la note,
mais ignore la modification du champ etudiantId.
## 8. Découverte de HTTP et HTTPS

### 8.1. Observation d'une requête HTTP

Commande :
curl -i https://httpbin.org/anything \
-H "X-Binome: 7" \
-H "Content-Type: application/json" \
-d '{"valeur":15}'

Code obtenu : HTTP/2 200.

Résultats :
- Méthode : POST.
- En-tête personnalisé : X-Binome: 7.
- Content-Type : application/json.
- Corps : {"valeur":15}.

Conclusion : Le serveur reçoit correctement la méthode,
les en-têtes et le corps de la requête.

### 8.2. Code HTTP 418

Commande :
curl -i https://httpbin.org/status/418

Code obtenu : HTTP/2 418 (I'm a teapot).

Conclusion : Le serveur renvoie le code HTTP demandé.

### 8.3. Certificat TLS expiré

Commande :
curl -i https://expired.badssl.com/

Erreur obtenue : curl (60).
Message : certificate has expired.
Code HTTP : aucun.

Conclusion : curl refuse d'établir une connexion
sécurisée lorsque le certificat TLS est expiré.
La vérification du certificat contribue à
l'authentification du serveur.

## 9. Validation du scénario automatisé

Commandes :
chmod +x api/tests/scenario.sh
bash -n api/tests/scenario.sh
./api/tests/scenario.sh

Résultats :
- Tests initiaux : 8/8 réussis.
- Tests complémentaires : 10/10 réussis.
- Total : 18/18 tests réussis.

Conclusion : Tous les codes HTTP obtenus
correspondent aux codes attendus.
Le scénario récupère les jetons dynamiquement
sans les coder en dur.

# TP7 — Spring Boot et JPA

## Étape 0 — Initialisation

Le serveur Tomcat est intégré à Spring Boot.

@SpringBootApplication regroupe :
- @SpringBootConfiguration
- @EnableAutoConfiguration
- @ComponentScan

Configuration :
- spring.application.name : nom de l'application.
- server.port : port 8081.
- spring.datasource.url : base H2 en mémoire.
- ddl-auto=create-drop : création et suppression des tables.
- show-sql=true : affichage des requêtes SQL.
- defer-datasource-initialization=true : exécution de data.sql
  après la création des tables.

La configuration de la datasource et Hibernate remplacent
les principales responsabilités de la classe Base.

## Étape 1 — Entités JPA

Le constructeur sans argument permet à JPA
d'instancier les entités.

Hibernate génère automatiquement les tables.
Les noms etudiant_id et matiere_id suivent
la convention de nommage SQL.

@ManyToOne crée une relation entre Note et Matiere
avec une clé étrangère.

La base H2 en mémoire est réinitialisée au redémarrage.

## Étape 2 — Repositories

Spring Data JPA génère les implémentations des
repositories au démarrage.

La faute findByEtudiantIdd provoque une
QueryCreationException, car la propriété etudiantIdd
n'existe pas.

JPQL manipule les entités et leurs attributs,
alors que SQL manipule les tables et leurs colonnes.

Le paramètre :id est lié à la requête et non
concaténé, ce qui protège contre l'injection SQL.

## Étape 3 — MatiereController

GET /api/matieres retourne 200 et cinq matières.

Spring fournit le repository au constructeur :
c'est l'injection de dépendances.

Après déplacement du contrôleur dans mr.fst.autre,
la route retourne 404, car ce paquet se trouve
hors du périmètre du Component Scanning.

Après restauration, la route retourne 200.

Contrairement à MatieresServlet, Spring gère
le routage et la sérialisation JSON.

## Étape 4 — Service et DTO

L'étudiant 3 possède deux notes : 15.5 et 9.
Sa moyenne pondérée est 12.25 et admis=true.

Le retour direct de l'entité Note expose un objet
matiere complet au lieu du seul matiereId.

Le DTO permet :
- De respecter le contrat de l'API.
- De limiter l'exposition des données internes.

Architecture en couches :
- Présentation : MatiereController, NoteController,
  GestionErreurs.
- Métier : NoteService, DonneeInvalide.
- Accès aux données : MatiereRepository, NoteRepository.
- Modèle : Matiere, Note.
- DTO : NoteVue, NouvelleNote, Correction, Moyenne.

## Étape 5 — Publication, correction et suppression

| Requête | Code obtenu | Résultat |
|---|---|---|
| POST /api/notes | 201 | Location: /api/notes/6 |
| PATCH /api/notes/6 | 200 | Valeur modifiée à 16 |
| DELETE /api/notes/6 | 204 | Note supprimée |

Les opérations correspondent aux instructions
SQL INSERT, UPDATE et DELETE.

Hibernate détecte les modifications des entités
gérées grâce au Dirty Checking.

Sans @Transactional :
- PATCH retourne la valeur 18.
- GET retourne encore la valeur 15.5.

La modification n'est donc pas persistée.
L'annotation a été restaurée.

Le PATCH contenant valeur=12 et etudiantId=9
modifie uniquement la valeur.
L'identifiant de l'étudiant reste 3.

Le DTO Correction limite les champs modifiables
et protège contre le Mass Assignment.

## Étape 6 — Gestion des erreurs

| Test | Code obtenu |
|---|---|
| etudiant=abc | 400 |
| Injection SQL | 400 |
| Note inexistante | 404 |
| Valeur supérieure à 20 | 400 |
| Matière inconnue | 400 |
| JSON mal formé | 400 |
| Paramètre absent | 400 |

@RestControllerAdvice centralise les erreurs.
Les réponses contiennent erreur, message et champs,
sans trace Java dans les cas testés.

Spring refuse l'injection avant l'accès au repository
lors de la conversion du paramètre en Long.

Avec un paramètre String, la liaison des paramètres
JPQL reste une protection contre l'injection SQL.

## Étape 7 — Optimisation

Avant JOIN FETCH : 3 requêtes SELECT.
Après JOIN FETCH : 1 requête SELECT.

Pour 30 notes associées à 30 matières différentes,
la première approche peut produire 31 requêtes.

Il s'agit du problème N+1.

EAGER : chargement immédiat des données associées.
LAZY : chargement différé.

@ManyToOne : EAGER par défaut.
@OneToMany : LAZY par défaut.

## Étape 8 — Tests et comparaison

Les 11 tests automatisés de l'API Spring ont réussi.

| Tâche | TP6 — Servlet | TP7 — Spring Boot |
|---|---|---|
| Routage | Servlet et doGet/doPost | Spring MVC et annotations |
| Conversion des paramètres | Conversion manuelle | Spring MVC |
| Connexion à la base | Base et JDBC | DataSource et Spring Boot |
| Requêtes SQL | DAO et PreparedStatement | JPA et Hibernate |
| Production du JSON | Construction manuelle | Jackson |
| Validation | Vérifications manuelles | Jakarta Validation |
| Transactions | JDBC | Spring et @Transactional |

Nombre de lignes Java :
- TP6 : 325 lignes.
- TP7 : 432 lignes.
- Total : 757 lignes.

Le TP7 contient davantage de classes et de fonctionnalités.
Le framework réduit cependant les tâches techniques
à réaliser manuellement.

## Sécurité

Un POST sans jeton retourne HTTP 201 avec
Location: /api/notes/6.

L'API Spring ne possède donc pas encore de mécanisme
d'authentification ni de contrôle d'accès.

La validation et la protection contre les injections SQL
ne remplacent pas l'autorisation des utilisateurs.

