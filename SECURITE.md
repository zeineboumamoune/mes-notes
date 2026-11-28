# Registre des failles



## Acteurs

* Étudiant : consulte ses notes et ses informations personnelles.
* Enseignant : saisit et modifie les notes.
* Administrateur : gère les utilisateurs et le système.
* Attaquant : cherche à accéder aux données sans autorisation.

## Biens à protéger

* Les notes des étudiants.
* Les informations personnelles des utilisateurs.
* Les mots de passe et les jetons d'authentification.
* La disponibilité du site et de l'API.

## Points d'entrée

* Le formulaire de connexion.
* L'API et ses routes.
* Les pages web et leurs liens.
* Les dépendances installées avec npm.

## Scénarios de risque

### Scénario 1 : Vol de mot de passe

Un attaquant récupère le mot de passe d'un étudiant et accède à ses notes personnelles.

### Scénario 2 : Accès non autorisé

Un étudiant essaie d'accéder à l'espace enseignant pour modifier les notes.

### Scénario 3 : Dépendance malveillante

Une dépendance npm compromise peut exécuter du code malveillant sur le système.

\## Ce que l'API fournie refuse



Les tests de sécurité réalisés montrent que l'API refuse plusieurs tentatives d'accès non autorisé :



1\. \*\*Accès sans jeton :\*\* une requête GET `/api/etudiants` sans jeton retourne `401 Unauthorized`.



2\. \*\*Jeton invalide :\*\* une requête avec un faux jeton retourne `401 Unauthorized`.



3\. \*\*Modification du jeton JWT :\*\* après modification du rôle dans le payload, la requête retourne `401 Unauthorized`, car la signature ne correspond plus.



4\. \*\*Tentative de création d'une note par un étudiant :\*\* une requête POST `/api/notes` avec un compte étudiant retourne `403 Forbidden`.



5\. \*\*Accès à une note inexistante :\*\* une requête GET `/api/notes/10` retourne `404 Not Found`.



\*\*Observation :\*\* le test GET `/api/notes?etudiant=4` a retourné `200 OK`, mais les notes reçues appartenaient toujours à l'étudiant d'identifiant 3. Le filtre demandé ne semblait donc pas être appliqué.

