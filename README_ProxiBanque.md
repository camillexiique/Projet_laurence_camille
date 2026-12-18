# ProxiBanque

Application bancaire développée avec Java 21, Spring Boot 3.4.5, Maven, Spring Data JPA, Hibernate, H2 et Lombok.

## Périmètre

- Gestion des clients : création, consultation, modification et suppression.
- Gestion des comptes : comptes courants et comptes épargne, consultation, modification du solde et suppression.
- Virements : prévus dans le périmètre, mais pas encore implémentés.
- Gestion des clients fortunés : exclue.

## Architecture

```text
fr.epita.camille.proxibanque
├── controller
│   ├── ClientController
│   └── CompteController
├── dto
├── entity
│   ├── Client
│   ├── Compte
│   ├── CompteCourant
│   └── CompteEpargne
├── repository
│   ├── ClientRepository
│   └── CompteRepository
├── service
│   ├── ClientService / ClientServiceImpl
│   └── CompteService / CompteServiceImpl
└── ProxiBanqueApplication
```

Les comptes utilisent l'héritage JPA `SINGLE_TABLE`. Le champ discriminant `type_compte` distingue les types `COURANT` et `EPARGNE`.

## Démarrage

Ouvrir le projet dans IntelliJ, recharger Maven puis lancer `ProxiBanqueApplication`.

URL de base : `http://localhost:8080`.

## Base H2

- JDBC URL : `jdbc:h2:file:./data/proxibanque`
- Utilisateur : `sa`
- Mot de passe : vide
- Console : `http://localhost:8080/h2-console`

## API Clients

| Méthode | Route | Description |
|---|---|---|
| POST | `/clients` | Créer un client |
| GET | `/clients` | Lister les clients |
| GET | `/clients/{id}` | Consulter un client |
| PUT | `/clients/{id}` | Modifier un client |
| DELETE | `/clients/{id}` | Supprimer un client |

Exemple `POST /clients` :

```json
{
  "nom": "Dupont",
  "prenom": "Jean",
  "adresse": "12 rue de Paris",
  "codePostal": "75001",
  "ville": "Paris",
  "telephone": "0612345678"
}
```

## API Comptes

| Méthode | Route | Description |
|---|---|---|
| POST | `/comptes` | Créer un compte |
| GET | `/comptes` | Lister les comptes |
| GET | `/comptes/{id}` | Consulter un compte |
| GET | `/comptes/client/{clientId}` | Lister les comptes d'un client |
| PUT | `/comptes/{id}/solde` | Modifier uniquement le solde |
| DELETE | `/comptes/{id}` | Supprimer un compte |

### Créer un compte courant

`POST /comptes`

```json
{
  "type_compte": "COURANT",
  "numeroCompte": "CC10001",
  "solde": 0.00,
  "dateOuverture": "2026-12-18",
  "client": {
    "id": 1
  }
}
```

**Ne pas envoyer `decouvertAutorise` :** cette propriété est initialisée à `1000.00` dans `CompteCourant`. Si elle est absente du JSON, la valeur par défaut est conservée.

### Créer un compte épargne

`POST /comptes`

```json
{
  "type_compte": "EPARGNE",
  "numeroCompte": "CE10001",
  "solde": 0.00,
  "dateOuverture": "2026-12-18",
  "client": {
    "id": 1
  }
}
```

Le taux de rémunération est initialisé à `0.03` (3 %) dans `CompteEpargne`. Il n'est pas nécessaire de l'envoyer dans le JSON.

Le champ `type_compte` permet à Jackson de choisir la sous-classe. Valeurs admises : `COURANT` et `EPARGNE`.

Le `client.id` doit correspondre à un client existant en base, sinon l'insertion échoue à cause de la clé étrangère.

### Modifier le solde

`PUT /comptes/{id}/solde`

Corps JSON (nombre brut) :

```json
1500.00
```

Seul le solde est modifiable via cette route.

## Règles métier

- Un client peut posséder au maximum un compte courant et un compte épargne (contrôle à appliquer lors de la création).
- Découvert autorisé d'un compte courant : 1 000 € par défaut.
- Taux de rémunération d'un compte épargne : 3 % par défaut.
- La suppression d'un compte est refusée si son solde est non nul.
- La suppression d'un client est refusée si au moins un compte associé a un solde non nul.
- Si la suppression du client est autorisée, ses comptes associés sont supprimés.
- Les montants sont représentés avec `BigDecimal`.

## Tests avec RESTer

Pour les requêtes POST et PUT avec un corps, définir l'en-tête `Content-Type: application/json`.

Codes attendus pour les cas nominaux :
- `201 Created` pour une création.
- `200 OK` pour une consultation ou modification réussie.
- `204 No Content` pour une suppression réussie.

La gestion centralisée des erreurs HTTP n'est pas encore documentée comme implémentée.
