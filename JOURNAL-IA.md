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