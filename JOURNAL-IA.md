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