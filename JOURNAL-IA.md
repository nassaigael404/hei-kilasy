# Journal IA — Kilasy

Outil utilisé : Junie, dans l’environnement de développement

## Changement : pénalité de retard (C1)

### Échange 1 — 17/12/2026, 20:01
Demande : « Applique une pénalité de 10 % par jour de retard entamé, plafonnée à 50 %, avec la même note dans la correction, le relevé et le CSV ; une note ne doit jamais être négative. »
Proposition : centraliser le calcul dans une méthode partagée du modèle `Exercise`, compter les jours calendaires après l’échéance et arrondir une seule fois au dixième.
Décision : gardé. La correction, le détail d’une soumission, le relevé et l’export CSV appellent désormais le même calcul. Le découpage existant a été conservé.
Pourquoi : avant le changement, 27,5/40 produisait 13,8 dans la correction et le relevé, mais 13,7 dans le CSV ; à minuit le lendemain de l’échéance, une soumission était marquée en retard sans recevoir de pénalité.
Vérification : `mvn test` compile le projet mais ne trouve aucun test existant. Vérification ciblée de la méthode : 16,0 à l’heure, 14,4 après un jour, 11,2 après trois jours, 8,0 après huit jours, 14,4 à minuit le lendemain, 13,8 pour 27,5/40, et 0 pour une note brute négative.

## Bilan
- Fichiers modifiés : `Exercise.java`, `SubmissionController.java`, `GradeReport.java`, `CsvExport.java`.
- Fichier ajouté pour le journal demandé : `JOURNAL-IA.md`.

## Changement : notification par SMS (C2)

### Échange 1 — 17/12/2026, 20:31
Demande : « À la publication d'une note, conserver l'email et simuler aussi un SMS ; une panne SMS ne doit pas empêcher la publication, et le fournisseur doit pouvoir changer sans modifier la notation. »
Proposition : faire dépendre la correction d'une interface `SmsNotifier`, fournir un simulateur par configuration Spring et isoler son échec dans un `try/catch` après l'enregistrement de la note.
Décision : gardé. Le simulateur est configurable avec `kilasy.sms.simulate-failure=true` pour vérifier la panne sans changer le code de notation.
Pourquoi : l'envoi direct dans le contrôleur couplait la notation au canal SMS et une exception pouvait interrompre la réponse.
Vérification : `mvn test` réussit la compilation (aucun test automatisé n'existe). En fonctionnement normal, noter la soumission 5 renvoie HTTP 200, affiche le SMS au numéro de Felix et envoie l'email visible dans Mailpit. Avec `kilasy.sms.simulate-failure=true`, le fournisseur lève une `IllegalStateException` ; l'API renvoie toujours HTTP 200, la note et le commentaire sont persistés en base, et l'email est envoyé.

- Fichiers modifiés pour C2 : `SubmissionController.java`, `KilasyApplication.java`, `JOURNAL-IA.md`.

## Changement : exercices minutés (C3)

### Échange 1 — 17/12/2026, 20:52
Demande : « Ajouter des exercices à durée limitée, démarrer le chronomètre à l'ouverture, refuser une soumission après expiration, garder la pénalité C1 et afficher le temps utilisé dans le relevé. »
Proposition : conserver le schéma et les contrôleurs existants, rendre l'enregistrement du début idempotent et atomique, centraliser la vérification de l'expiration et tester cette règle avec la pénalité C1.
Décision : gardé. Un redémarrage ou deux démarrages simultanés réutilisent le même `started_at`; les exercices sans durée ne sont pas concernés.
Pourquoi : le code C3 existant acceptait déjà le parcours courant, mais une collision entre démarrages simultanés pouvait faire échouer une requête. La vérification temporelle était aussi directement intégrée au contrôleur.
Vérification : `mvn test` réussit avec 3 tests ciblés. Les tests HTTP confirment qu'un seul démarrage est créé lors de deux appels concurrents (`201` et `200`, même `startedAt`), qu'une soumission après expiration renvoie `422`, qu'une durée seule et un exercice non minuté restent utilisables, et que le relevé indique `timeUsedMinutes` (7 minutes dans le cas vérifié). Les soumissions valides renvoient `201`; les enregistrements temporaires créés pour ces essais ont été supprimés.

- Fichiers modifiés pour C3 : `Exercise.java`, `ExerciseController.java`, `SubmissionController.java`, `pom.xml`, `ExerciseTimerTest.java`, `JOURNAL-IA.md`.

## Changement : application des principes de conception

### Échange 1 — 17/12/2026, 21:23
Demande : « Appliquer au projet Kilasy les pratiques de clean code et les principes de conception vus dans le module. »
Proposition : séparer les règles de notation et de durée dans `domain`, définir des ports dans `application`, isoler les adaptateurs JDBC et de notification dans `infrastructure`, puis tester ces règles sans démarrer Spring.
Décision : gardé et adapté. J’ai ajouté `GradeRules`, `SubmissionWindow`, `ExerciseRepository`, `GradeNotifier` et leurs implémentations, remplacé l’injection par champs par l’injection constructeur et remplacé le `null` du relevé par `Optional`. J’ai conservé la configuration de panne SMS, rendu le démarrage du chronomètre atomique, et corrigé le comptage des retards à la seconde près.
Pourquoi : ces frontières réduisent le couplage aux fournisseurs et à JDBC, donnent une place unique aux règles métier et rendent les dépendances visibles et substituables. La référence clean ne préservait pas l’idempotence atomique de C3 ni le paramètre de panne SMS ; je les ai donc maintenus.
Vérification : `mvn test` réussit avec 17 tests unitaires ; ils couvrent la note plancher à zéro, les pénalités et arrondis, l’expiration des durées et la tolérance aux échecs des notifications non critiques. `git diff --check` ne signale pas d’erreur. Aucun test d’intégration ni démarrage de l’application n’a été effectué.

- Fichiers concernés : contrôleurs et relevé existants, `KilasyApplication.java`, `JOURNAL-IA.md`, nouveaux packages `domain`, `application` et `infrastructure`, et tests associés.

## Changement : injection constructeur, JPA et séparation MVC

### Échange 1 — 17/12/2026, 21:26
Demande : « Remplacer l'injection `@Autowired` par l'injection constructeur, utiliser Lombok, SRP et MVC, `JpaRepository` plutôt que `JdbcTemplate`, et éviter les classes utilitaires statiques. »
Proposition : mapper les tables en entités JPA, déplacer les cas d'usage des contrôleurs vers des services, utiliser les repositories Spring Data et injecter le calcul de note comme service de domaine.
Décision : gardé. Les contrôleurs restent responsables des routes et réponses HTTP, les services portent les cas d'usage, et les interfaces `JpaRepository` isolent les accès aux données. Lombok génère les constructeurs des dépendances et les accesseurs des entités. Le contrat atomique de démarrage C3 est conservé dans une requête native limitée au repository ; les notifications sont publiées seulement après le commit.
Pourquoi : les responsabilités sont séparées et les dépendances visibles par constructeur ; les règles de notation ne reposent plus sur une méthode utilitaire statique, et une erreur de notification ne peut pas annuler une note déjà validée.
Vérification : `mvn test` réussit avec 17 tests unitaires. Les contrôles HTTP sur le catalogue, le relevé, le détail d'une soumission et le CSV ont répondu `200`; démarrer le chronomètre d'un exercice non minuté renvoie `400` avec l'erreur attendue. Aucune soumission ni note n'a été créée ou modifiée pendant ces contrôles ; il ne s'agit pas d'une suite d'intégration automatisée.

- Fichiers concernés : `pom.xml`, les contrôleurs et services, les entités JPA, les repositories Spring Data, la configuration Spring, `application.properties`, les tests et `JOURNAL-IA.md`.