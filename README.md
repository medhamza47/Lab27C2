# TP 27 · Test de charge et métriques

Partir du stack fourni dans ce dépôt. La configuration expose aussi
`/actuator/metrics` sur les trois instances du service livre.

Créer un livre avec un stock de 10 via `POST /api/books`, puis fournir son
identifiant à `bash loadtest.sh ID 50` ou à
`./loadtest.ps1 -BookId ID -Requests 50`. Le verrou MySQL sérialise les
mises à jour du stock même si les appels arrivent dans plusieurs JVM.

Pour le scénario de panne, créer un nouveau livre avant d'arrêter
`pricing-service`. Les emprunts disponibles doivent renvoyer un prix
de 0. Le circuit breaker limite les appels au service indisponible et
le fallback produit le prix utilisé par la réponse.
