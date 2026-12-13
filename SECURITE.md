# Registre des failles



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

## Ce que l'API fournie refuse

Les tests réalisés montrent que l'API protège
les ressources contre plusieurs tentatives
d'accès non autorisé.

| Tentative | Code HTTP | Résultat |
|---|---|---|
| Mauvais mot de passe | 401 | Authentification refusée |
| E-mail inexistant | 401 | Authentification refusée |
| Absence de jeton | 401 | Accès refusé |
| Jeton tronqué | 401 | Jeton invalide |
| Modification du JWT | 401 | Signature invalide |
| Création d'une note par un étudiant | 403 | Action interdite |
| Accès à la note d'un autre étudiant | 404 | Ressource masquée |
| Note supérieure à 20 | 400 | Valeur invalide |
| Valeur non numérique | 400 | Type invalide |
| JSON mal formé | 400 | Syntaxe invalide |

### Observations complémentaires

- Énumération des utilisateurs : un mauvais mot
  de passe et un e-mail inexistant produisent
  le même code et le même message d'erreur.

- Contrôle d'accès : la note 10 appartient à
  l'étudiant 5. Elle est accessible à l'enseignant
  (200), mais pas à l'étudiant 3 (404).

- Manipulation du filtre : GET /api/notes?etudiant=4
  retourne 200, mais uniquement les notes de
  l'étudiant authentifié (id = 3).

- Protection des champs : une requête PATCH
  contenant etudiantId=9 retourne 200, mais
  conserve l'identifiant initial de l'étudiant.

### Conclusion

Les tests confirment l'efficacité des mécanismes
d'authentification, de contrôle d'accès, de
vérification des jetons et de validation des
données dans les cas étudiés.

Ces résultats ne garantissent toutefois pas
l'absence de toute vulnérabilité.
## Validation

La validation côté client peut être contournée en supprimant
l'attribut max avec l'inspecteur du navigateur.

L'API refuse la note 25 avec le code HTTP 400 Bad Request.

La validation côté serveur est donc indispensable.
Il ne faut jamais faire confiance aux données du client.


## XSS stockée

- Charge utilisée : <img src=x onerror="alert('Test XSS')">
- Victime : l'étudiant qui consulte ses notes.
- Cause : utilisation de innerHTML avec les données de l'API.
- Risque : vol du jeton stocké dans sessionStorage.
- Correction : utilisation de createElement et textContent.
- Résultat : le commentaire est affiché comme du texte,
  sans exécution de JavaScript.

## Temps réel

Le jeton d'authentification est transmis dans l'URL de la connexion SSE
car EventSource ne permet pas d'envoyer un en-tête Authorization.

Risque : le jeton peut apparaître dans les journaux du serveur
et être exposé.

Solutions possibles :
- Utiliser un cookie HttpOnly avec l'attribut SameSite.
- Utiliser un ticket à usage unique, valable quelques secondes.
## XSS dans le relevé JSP

- Charge utilisée : <script>alert(1)</script>
- Cause : affichage direct du commentaire avec ${n.commentaire}.
- Correction : utilisation de <c:out value="${n.commentaire}"/>.
- Résultat : le script est affiché comme du texte
  (&lt;script&gt;alert(1)&lt;/script&gt;) sans exécution de JavaScript.

## Séance 7 — Sécurité de l'API Spring Boot

### Protections vérifiées

- Validation des données côté serveur avec Jakarta Validation.
- Rejet des notes supérieures à 20 : HTTP 400.
- Rejet des paramètres non numériques : HTTP 400.
- Rejet des tentatives d'injection SQL grâce au typage
  des paramètres et aux requêtes paramétrées de JPA.
- Rejet des requêtes JSON mal formées : HTTP 400.
- Gestion centralisée des exceptions avec @RestControllerAdvice.
- Absence de traces Java dans les réponses d'erreur testées.
- Protection contre la modification de champs non autorisés
  grâce aux DTO. Le champ etudiantId envoyé dans un PATCH
  est ignoré et conserve sa valeur initiale.
- Gestion des transactions avec @Transactional.

### Protections manquantes

- Authentification des utilisateurs.
- Autorisation selon les rôles.
- Contrôle de l'accès aux notes des autres étudiants.
- Protection des opérations POST, PATCH et DELETE.
- Chiffrement des communications avec HTTPS.

### Conclusion

Spring Boot et JPA facilitent la validation des données,
la gestion des erreurs et la prévention des injections SQL.

Cependant, ces mécanismes ne remplacent pas
l'authentification et le contrôle d'accès.
L'intégration de Spring Security reste nécessaire
pour sécuriser les ressources de cette API.


### Test sans authentification

POST /api/notes sans jeton :
- Code obtenu : HTTP 201 Created.
- Location : /api/notes/6.

La création d'une note est possible sans authentification.
Cette absence de contrôle d'accès constitue une faille
de sécurité de l'API actuelle.

