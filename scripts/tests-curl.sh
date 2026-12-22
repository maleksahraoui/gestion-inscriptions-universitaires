#!/usr/bin/env bash
# Tests cURL + jq : Etudiant, Groupe-cours et F1
# Redemarrer l'API avant chaque section.

echo "===== Etudiant (redemarrer l API avant cette section) ====="
echo "--- Test 1 : Retrouver tous les étudiants"
curl -s http://localhost:9090/api/etudiants | jq .

echo "--- Test 2 : Retrouver un étudiant existant"
curl -s http://localhost:9090/api/etudiants/CHEC03039903 | jq .

echo "--- Test 3 : Retrouver un étudiant qui n'existe pas"
curl -s http://localhost:9090/api/etudiants/INCO00000000 | jq .

echo "--- Test 4 : Créer un nouvel étudiant"
curl -s -X POST http://localhost:9090/api/etudiants \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"GAGE07079907","nom":"Gagnon","prenom":"Emma","codeProgramme":7316,"statut":"QUEBEC"}' | jq .

echo "--- Test 5 : Créer un étudiant qui existe déjà"
curl -s -X POST http://localhost:9090/api/etudiants \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"GAGE07079907","nom":"Gagnon","prenom":"Emma","codeProgramme":7316,"statut":"QUEBEC"}' | jq .

echo "--- Test 6 : Créer un étudiant dans un programme qui n'existe pas"
curl -s -X POST http://localhost:9090/api/etudiants \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"BELN08089908","nom":"Belanger","prenom":"Noah","codeProgramme":9999,"statut":"QUEBEC"}' | jq .

echo "--- Test 7 : Créer un étudiant avec un statut invalide"
curl -s -X POST http://localhost:9090/api/etudiants \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"BELN08089908","nom":"Belanger","prenom":"Noah","codeProgramme":7416,"statut":"ETRANGER"}' | jq .

echo "--- Test 8 : Créer un étudiant avec un code permanent mal formé"
curl -s -X POST http://localhost:9090/api/etudiants \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"BEL123","nom":"Belanger","prenom":"Noah","codeProgramme":7416,"statut":"QUEBEC"}' | jq .

echo "--- Test 9 : Créer un étudiant avec un nom vide"
curl -s -X POST http://localhost:9090/api/etudiants \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"BELN08089908","nom":"","prenom":"Noah","codeProgramme":7416,"statut":"QUEBEC"}' | jq .

echo "--- Test 10 : Créer un étudiant avec un JSON mal formaté"
curl -s -X POST http://localhost:9090/api/etudiants \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"BELN08089908", "nom":' | jq .

echo "--- Test 11 : Créer un étudiant avec un code de programme du mauvais type"
curl -s -X POST http://localhost:9090/api/etudiants \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"BELN08089908","nom":"Belanger","prenom":"Noah","codeProgramme":"informatique","statut":"QUEBEC"}' | jq .

echo "--- Test 12 : Mettre à jour un étudiant (programme et statut)"
curl -s -X PUT http://localhost:9090/api/etudiants/GAGE07079907 \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"GAGE07079907","nom":"Gagnon","prenom":"Emma","codeProgramme":7416,"statut":"INTERNATIONAL"}' | jq .

echo "--- Test 13 : Mettre à jour le prénom d'un étudiant qui a des inscriptions"
curl -s -X PUT http://localhost:9090/api/etudiants/TREA01019901 \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"TREA01019901","nom":"Tremblay","prenom":"Alice-Marie","codeProgramme":7316,"statut":"QUEBEC"}' | jq .

echo "--- Test 14 : Mettre à jour un étudiant qui n'existe pas"
curl -s -X PUT http://localhost:9090/api/etudiants/INCO00000000 \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"INCO00000000","nom":"Inconnu","prenom":"Jean","codeProgramme":7316,"statut":"QUEBEC"}' | jq .

echo "--- Test 15 : Mettre à jour un étudiant avec un code permanent différent de celui de l'URI"
curl -s -X PUT http://localhost:9090/api/etudiants/ROYM02029902 \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"ROYM02029999","nom":"Roy","prenom":"Marc","codeProgramme":7316,"statut":"CANADA_HORS_QUEBEC"}' | jq .

echo "--- Test 16 : Changer le programme d'un étudiant qui a des inscriptions"
curl -s -X PUT http://localhost:9090/api/etudiants/ROYM02029902 \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"ROYM02029902","nom":"Roy","prenom":"Marc","codeProgramme":7416,"statut":"CANADA_HORS_QUEBEC"}' | jq .

echo "--- Test 17 : Mettre à jour un étudiant avec un programme qui n'existe pas"
curl -s -X PUT http://localhost:9090/api/etudiants/GAGE07079907 \
  -H "Content-Type: application/json" \
  -d '{"codePermanent":"GAGE07079907","nom":"Gagnon","prenom":"Emma","codeProgramme":9999,"statut":"QUEBEC"}' | jq .

echo "--- Test 18 : Supprimer un étudiant"
curl -s -o /dev/null -w "%{http_code}\n" -X DELETE http://localhost:9090/api/etudiants/GAGE07079907

echo "--- Test 19 : Supprimer un étudiant qui n'existe pas"
curl -s -X DELETE http://localhost:9090/api/etudiants/GAGE07079907 | jq .

echo "--- Test 20 : Supprimer un étudiant qui a des inscriptions"
curl -s -X DELETE http://localhost:9090/api/etudiants/CHEC03039903 | jq .

echo "===== Groupe-cours (redemarrer l API avant cette section) ====="
echo "--- Test 1 : Retrouver tous les groupes-cours"
curl -s http://localhost:9090/api/groupes-cours | jq '{nombre: length, premier: .[0]}'

echo "--- Test 2 : Retrouver un groupe-cours existant"
curl -s http://localhost:9090/api/groupes-cours/INF5153-20263-PK-1140 | jq .

echo "--- Test 3 : Retrouver un groupe-cours qui n'existe pas"
curl -s http://localhost:9090/api/groupes-cours/INF9999-20263-PK-0000 | jq .

echo "--- Test 4 : Créer un groupe-cours"
curl -s -X POST http://localhost:9090/api/groupes-cours \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF2120","codeSession":20271,"local":"SH-2800","codeEnseignant":"GAGL03","maxInscriptions":25}' | jq .

echo "--- Test 5 : Créer un groupe-cours sans capacité (30 par défaut)"
curl -s -X POST http://localhost:9090/api/groupes-cours \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF3135","codeSession":20271,"local":"PK-1620","codeEnseignant":"GAGL03"}' | jq .

echo "--- Test 6 : Créer un groupe-cours qui existe déjà"
curl -s -X POST http://localhost:9090/api/groupes-cours \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF2120","codeSession":20271,"local":"SH-2800","codeEnseignant":"TREJ02"}' | jq .

echo "--- Test 7 : Créer un groupe-cours pour un cours qui n'existe pas"
curl -s -X POST http://localhost:9090/api/groupes-cours \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF9999","codeSession":20271,"local":"PK-1140","codeEnseignant":"BERC01"}' | jq .

echo "--- Test 8 : Créer un groupe-cours avec un enseignant qui n'existe pas"
curl -s -X POST http://localhost:9090/api/groupes-cours \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF1070","codeSession":20271,"local":"PK-1140","codeEnseignant":"INCONNU"}' | jq .

echo "--- Test 9 : Créer un groupe-cours dans une session qui n'existe pas"
curl -s -X POST http://localhost:9090/api/groupes-cours \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF1070","codeSession":20301,"local":"PK-1140","codeEnseignant":"BERC01"}' | jq .

echo "--- Test 10 : Créer un groupe-cours avec une capacité invalide"
curl -s -X POST http://localhost:9090/api/groupes-cours \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF1070","codeSession":20271,"local":"PK-1140","codeEnseignant":"BERC01","maxInscriptions":0}' | jq .

echo "--- Test 11 : Créer un groupe-cours sans local"
curl -s -X POST http://localhost:9090/api/groupes-cours \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF1070","codeSession":20271,"codeEnseignant":"BERC01"}' | jq .

echo "--- Test 12 : Créer un groupe-cours avec un JSON mal formaté"
curl -s -X POST http://localhost:9090/api/groupes-cours \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF1070", "codeSession":' | jq .

echo "--- Test 13 : Créer un groupe-cours avec un code de session du mauvais type"
curl -s -X POST http://localhost:9090/api/groupes-cours \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF1070","codeSession":"automne","local":"PK-1140","codeEnseignant":"BERC01"}' | jq .

echo "--- Test 14 : Mettre à jour un groupe-cours (enseignant et capacité)"
curl -s -X PUT http://localhost:9090/api/groupes-cours/INF2120-20271-SH-2800 \
  -H "Content-Type: application/json" \
  -d '{"identifiant":"INF2120-20271-SH-2800","sigle":"INF2120","codeSession":20271,"local":"SH-2800","codeEnseignant":"TREJ02","maxInscriptions":40}' | jq .

echo "--- Test 15 : Mettre à jour un groupe-cours qui n'existe pas"
curl -s -X PUT http://localhost:9090/api/groupes-cours/INF9999-20271-SH-2800 \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF9999","codeSession":20271,"local":"SH-2800","codeEnseignant":"TREJ02","maxInscriptions":40}' | jq .

echo "--- Test 16 : Mettre à jour un groupe-cours avec un identifiant différent de celui de l'URI"
curl -s -X PUT http://localhost:9090/api/groupes-cours/INF2120-20271-SH-2800 \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF2120","codeSession":20271,"local":"PK-9999","codeEnseignant":"TREJ02","maxInscriptions":40}' | jq .

echo "--- Test 17 : Mettre à jour un groupe-cours avec un enseignant qui n'existe pas"
curl -s -X PUT http://localhost:9090/api/groupes-cours/INF2120-20271-SH-2800 \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF2120","codeSession":20271,"local":"SH-2800","codeEnseignant":"INCONNU","maxInscriptions":40}' | jq .

echo "--- Test 18 : Réduire la capacité sous le nombre d'inscrits"
curl -s -X PUT http://localhost:9090/api/groupes-cours/INF5153-20263-PK-1140 \
  -H "Content-Type: application/json" \
  -d '{"sigle":"INF5153","codeSession":20263,"local":"PK-1140","codeEnseignant":"BERC01","maxInscriptions":1}' | jq .

echo "--- Test 19 : Supprimer un groupe-cours"
curl -s -o /dev/null -w "%{http_code}\n" -X DELETE http://localhost:9090/api/groupes-cours/INF2120-20271-SH-2800

echo "--- Test 20 : Supprimer un groupe-cours qui n'existe pas"
curl -s -X DELETE http://localhost:9090/api/groupes-cours/INF2120-20271-SH-2800 | jq .

echo "--- Test 21 : Supprimer un groupe-cours qui a des inscriptions"
curl -s -X DELETE http://localhost:9090/api/groupes-cours/INF5153-20263-PK-1140 | jq .

echo "===== Étudiants inscrits à un cours durant la session en cours (F1) (redemarrer l API avant cette section) ====="
echo "--- Test 1 : Étudiants inscrits au cours INF5153 (deux groupes-cours)"
curl -s "http://localhost:9090/api/etudiants/inscrits?cours=INF5153" | jq .

echo "--- Test 2 : Étudiants inscrits au cours INF1070 (une inscription abandonnée est exclue)"
curl -s "http://localhost:9090/api/etudiants/inscrits?cours=INF1070" | jq .

echo "--- Test 3 : Cours qui n'a aucun groupe-cours durant la session en cours"
curl -s "http://localhost:9090/api/etudiants/inscrits?cours=MAT1060" | jq .

echo "--- Test 4 : Paramètre cours absent"
curl -s http://localhost:9090/api/etudiants/inscrits | jq .

echo "--- Test 5 : Cours qui n'existe pas"
curl -s "http://localhost:9090/api/etudiants/inscrits?cours=INF0000" | jq .
