# Mes notes — Partie A

## 1. Dépôt par le formulaire et par l’API

Pour la note 1 de l’étudiant 3, voici deux façons d’envoyer le même motif. Les exemples gardent les en-têtes utiles.

**Depuis la page**

```http
POST /mes-reclamations?etudiant=3 HTTP/1.1
Host: localhost:8080
Content-Type: application/x-www-form-urlencoded
Content-Length: 29

noteId=1&motif=Revoir+ma+note
```

Le formulaire envoie les champs `noteId` et `motif`. Le numéro de l’étudiant reste dans l’URL de la page.

**Avec curl vers l’API**

```http
POST /api/reclamations HTTP/1.1
Host: localhost:8080
Content-Type: application/json
Content-Length: 52

{"etudiantId":3,"noteId":1,"motif":"Revoir ma note"}
```

Dans le JSON, les deux identifiants sont des nombres. Un formulaire HTML classique ne propose pas `application/json` parmi ses encodages. Pour envoyer du JSON depuis la page, on peut utiliser JavaScript avec `fetch` et `JSON.stringify`.

## 2. Que se passe-t-il avec F5 ?

Sans redirection, le navigateur peut proposer de renvoyer le POST. Si l’étudiant confirme, la même note fait l’objet d’une deuxième demande et le serveur répond 409. Avec `sendRedirect`, la page est rechargée par un GET. F5 répète alors la lecture. C’est le principe Post/Redirect/Get.

## 3. Pourquoi utiliser UNIQUE ?

Deux demandes peuvent arriver presque en même temps. Les deux peuvent lire un compteur à zéro avant la première insertion. Avec `UNIQUE` sur `note_id`, la base accepte une seule insertion. Le DAO traduit le code SQL `23505` de la seconde en erreur HTTP 409.

## 4. Identité de l’étudiant et session

Dans l’API fournie, le client envoyait son jeton dans l’en-tête `Authorization: Bearer …`. Après vérification du jeton, le serveur connaissait l’identité et le rôle de l’utilisateur. Il limitait l’accès de l’étudiant à ses propres notes. Changer le paramètre `etudiant` dans l’URL ne donnait donc pas les droits d’un autre étudiant.

Avec une session, le serveur doit retrouver l’identité à partir de la session. Pour son cookie, je choisirais ces attributs.

- `HttpOnly` empêche JavaScript de lire le cookie.
- `Secure` réserve son envoi aux connexions HTTPS.
- `SameSite=Lax` limite son envoi depuis un autre site, notamment pour un POST.

Le navigateur joint automatiquement les cookies autorisés. Si un autre site provoque un POST et que le cookie est envoyé, le serveur risque de prendre cette demande pour celle de l’étudiant connecté. C’est le risque de CSRF. Un jeton anti-CSRF placé dans le formulaire et vérifié côté serveur permet de contrôler la demande.

## 5. Affichage et MVC2

La note et la réponse viennent de l’enseignant. Le statut dépend de sa décision après traitement. La base fixe la date du dépôt. L’étudiant écrit le motif.

Avec `${r.motif}` seul, le navigateur pourrait interpréter des balises enregistrées dans le motif et exécuter du code dans la page. C’est une XSS stockée. Dans le tableau, `<c:out>` échappe les caractères HTML et affiche le motif comme du texte.

| Rôle | Dans cette page |
| --- | --- |
| Modèle | Les notes et les réclamations, lues et enregistrées par `NoteDao` et `DepotDao`. |
| Vue | `WEB-INF/mes-reclamations.jsp` affiche le formulaire et le tableau. |
| Contrôleur | `MesReclamationsServlet` reçoit les requêtes, appelle les DAO et choisit entre affichage et redirection. |

### Références

- TP de la séance 2, étapes 2 et 3. TP6, étape 7.
- MDN, [formulaires HTML](https://developer.mozilla.org/fr/docs/Web/HTML/Reference/Elements/form), [attributs du cookie](https://developer.mozilla.org/fr/docs/Web/HTTP/Reference/Headers/Set-Cookie) et [CSRF](https://developer.mozilla.org/en-US/docs/Web/Security/Attacks/CSRF).
