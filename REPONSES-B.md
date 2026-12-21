# Réponses – Partie B

## 1. Requête HTTP pour accepter la réclamation 1 avec la note 11

La méthode utilisée est PUT, car on modifie l'état d'une réclamation existante.

```http
PUT /api/decisions/1 HTTP/1.1
Host: localhost:8080
Content-Type: application/json

{
  "statut": "ACCEPTEE",
  "nouvelleValeur": 11
}
La réponse attendue si l'opération réussit :
HTTP/1.1 200 OK
Content-Type: application/json


La réponse confirme que la réclamation a été traitée et que la note a été mise à jour.
2. Pourquoi utiliser PUT ? Que se passe-t-il lors d'une deuxième décision ?
PUT est adapté parce qu'on modifie une ressource existante : la décision d'une réclamation.

Lorsqu'une première décision est enregistrée, la réclamation change d'état et ne peut plus être traitée une deuxième fois.

Une deuxième tentative sur la même réclamation retourne donc le code HTTP 409 Conflict.

La route n'est pas strictement idempotente du point de vue des réponses HTTP : la première requête peut retourner 200, tandis que la deuxième retourne 409. Cependant, l'état final de la base de données ne change pas après la première décision.
3. Pourquoi utiliser une transaction ? Pourquoi une seule requête JOIN ?
La transaction garantit que la mise à jour de la note et le changement d'état de la réclamation sont réalisés ensemble.

Si une erreur survient, un rollback annule les modifications. Sinon, un commit valide les changements.

SELECT ... FOR UPDATE permet de verrouiller la réclamation pendant son traitement. Cela évite que deux enseignants prennent simultanément une décision sur la même réclamation.

Une seule requête SQL avec JOIN permet de récupérer les informations de plusieurs tables et évite une requête supplémentaire pour chaque réclamation.
4. Risque XSS : qui est la victime et comment l'éviter ?
L'enseignant qui consulte la page des décisions est la victime potentielle.

Si le code utilise innerHTML pour afficher directement le motif d'une réclamation, un contenu malveillant peut être interprété comme du HTML et exécuter du JavaScript dans le navigateur.

Un attaquant pourrait alors effectuer des actions au nom de l'enseignant ou accéder aux informations accessibles depuis sa session.

Pour éviter ce risque, il faut utiliser textContent pour afficher les données comme du texte, sans interpréter leur contenu comme du HTML.
5. Polling, SSE ou WebSocket : quelle solution choisir ?
- Polling : le navigateur interroge régulièrement le serveur pour vérifier s'il existe de nouvelles décisions.
- SSE : le serveur envoie automatiquement des notifications au navigateur. Cette solution convient lorsque les informations circulent principalement du serveur vers le client.
- WebSocket : permet une communication bidirectionnelle en temps réel entre le navigateur et le serveur.
Pour notifier un étudiant d'une décision concernant sa réclamation, le serveur doit identifier l'étudiant concerné grâce à son identifiant, puis envoyer la notification à sa session ou à sa connexion.
