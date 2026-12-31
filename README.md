# Projet SOA et Services Web - Portefeuille électronique

**Auteur :** Wissem Chtiba  
**Classe :** TD2 - Tp3  
**Auditoire :** LI3  
**Année universitaire :** 2026-2027  
**Statut :** Réalisé seul (pas de coéquipier)

---

## Sujet choisi

**Portefeuille électronique et paiement mobile** :
rechargement d'un compte, transfert entre utilisateurs, paiement chez un commerçant.

Une seule entité (`Compte`),

---

## Architecture (cahier des charges respectée)

Couches `model / service / resource (RestRouter)` :

- `com.ewallet.model.Compte` — entité JPA (id, titulaire, solde)
- `com.ewallet.service.CompteService` — logique métier (JPA/Hibernate)
- `com.ewallet.resource.CompteRestRouter` — ressources REST (JAX-RS/Jersey)

Persistance : JPA/Hibernate avec `persistence.xml` (base H2 embarquée, fichier `data/ewallet.mv`, **aucune installation de MySQL requise**).

---

## Technologies

- Java 17
- Maven (empaquetage WAR)
- JAX-RS / Jersey 2.34 (servlet Tomcat)
- Jackson (réponses JSON)
- Hibernate 5.6 + H2 (JPA)
- Déploiement : Apache Tomcat 8/9/10 via Eclipse

---

## Installation dans Eclipse

1. `File > Import > Existing Maven Projects`
2. Sélectionner le dossier du projet (celui qui contient ce README et le fichier `pom.xml`)
3. Terminer. Eclipse résout les dépendances Maven.
4. Ajouter un serveur **Apache Tomcat** dans Eclipse (Window > Show View > Servers).
5. Déployer le projet sur Tomcat et démarrer le serveur.

Ou en ligne de commande :
```
mvn clean package
```
puis déposer le WAR généré (`target/portefeuille-electronique.war`) dans le `webapps/` de Tomcat.

---

## URLs des services (après démarrage Tomcat)

Base : `http://localhost:8080/portefeuille-electronique/api/comptes`

| Méthode | URL | Rôle | Code HTTP |
|---------|-----|------|-----------|
| GET | `/comptes` | Lister tous les comptes | 200 |
| GET | `/comptes/{id}` | Consulter un compte | 200 / 404 |
| POST | `/comptes` | Créer un compte | 201 / 400 |
| PUT | `/comptes/{id}/crediter` | Recharger un compte | 200 / 400 / 404 |
| PUT | `/comptes/{id}/debiter` | Payer (débit) | 200 / 400 / 404 |
| POST | `/comptes/{id}/virement/{destId}` | Transfert entre comptes | 200 / 400 |
| DELETE | `/comptes/{id}` | Supprimer un compte | 200 / 404 |

---

## Exemples Postman (corps JSON)

**Créer un compte** `POST /comptes`
```json
{ "titulaire": "Alice", "solde": 100 }
```

**Recharger** `PUT /comptes/1/crediter`
```json
{ "montant": 50 }
```

**Payer** `PUT /comptes/1/debiter`
```json
{ "montant": 30 }
```

**Transfert** `POST /comptes/1/virement/2`
```json
{ "montant": 20 }
```

---

## Tests

Une collection Postman est fournie dans ce dossier : `postman_collection.json`.  
Importez-la dans Postman pour tester chaque endpoint et vérifier les codes HTTP (200, 201, 400, 404).

---

## Rapport (rapide)

Ce projet remplit le cahier des charges :
- Architecture model / service / resource (RestRouter)
- JPA/Hibernate avec persistence.xml
- API REST : GET, POST, PUT, DELETE + réponses JSON
- Codes HTTP corrects (200, 201, 404, 400, 500)
- Collection Postman exportée
- README (installation, URL des services, exemples)

