# Système d'Expédition Logistique — Design Patterns

> **Examen Design Patterns | FI GLSID | ENSET Mohammedia**
> Étudiant : **SEKKAT Badr** | Encadrant : **Pr. YOUSSFI Mohamed** | Année : 2025–2026

---

## 📦 Description

Système de gestion et de suivi d'expéditions logistiques de colis entre sites,
implémenté en Java 21 en appliquant **9 design patterns** couvrant les familles
Créationnel, Structurel, Comportemental et AOP.

---

## 🏗️ Architecture

```
src/main/java/ma/enset/logistique/
│
├── model/          → Colis, Site, Troncon, Expedition
├── strategy/       → PolitiqueTarifaire, TarifStandard, TarifExpress
├── adapter/        → AncienCalculateur (legacy), AncienCalculateurAdapter
├── decorator/      → TronconDecorator, OptionSuiviRenforce, OptionManutentionSpeciale
├── state/          → EtatExpedition, EtatPreparation, EtatEnTransit, EtatLivree
├── observer/       → ObservateurExpedition, TableauDeBord, ServiceInfoClient
├── builder/        → ExpeditionBuilder
├── factory/        → PolitiqueTarifaireFactory
├── command/        → CommandeExpedition, CommandeAjouterTroncon, CommandeExpedier, GestionnaireCommandes
├── aspect/         → LoggingAspect, SecurityAspect
├── security/       → SessionUtilisateur
└── ui/             → MainApp (JavaFX)
```

---

## 🎨 Design Patterns appliqués

| Pattern | Package | Rôle |
|---|---|---|
| **Strategy** | `strategy` | Encapsule les politiques tarifaires, remplaçables sans modifier `Troncon` |
| **Adapter** | `adapter` | Adapte l'ancien calculateur legacy (centimes/grammes) à l'interface actuelle |
| **Decorator** | `decorator` | Ajoute dynamiquement des options cumulables aux tronçons |
| **State** | `state` | Gère le cycle de vie : Préparation → En Transit → Livrée |
| **Observer** | `observer` | Notifie les abonnés à chaque changement d'état réussi |
| **Builder** | `builder` | Construit une expédition complète de façon fluide |
| **Factory Method** | `factory` | Centralise la création des politiques tarifaires |
| **Command** | `command` | Historise et rejoue les opérations |
| **AOP** | `aspect` | Journalisation transversale et contrôle d'accès par rôle |

---

## 💰 Formules tarifaires

| Tarif | Formule |
|---|---|
| Standard | `5 + 0.08 × d + 1.50 × p` DH |
| Express | `10 + 0.12 × d + 2 × p` DH |
| Legacy (Adapter) | `prixCentimes(grammes, km) / 100` DH |

> `d` = distance en km, `p` = poids en kg

---

## 🔄 Cycle de vie d'une expédition

```
Préparation ──expedier()──► En Transit ──confirmerLivraison()──► Livrée
     │                           │                                  │
  ajouterTroncon()          (refusé)                           (tout refusé)
  estimerCout()
```

**Règle de sécurité :** seul un utilisateur avec le rôle `AGENT` peut appeler
`expedier()` et `confirmerLivraison()`.

---

## 🚀 Lancer le projet

### Prérequis
- Java 21
- IntelliJ IDEA
- Dépendances dans `libs/` (AspectJ, JavaFX, JUnit 5)

### Démo console
```
Run → Main.java
```

### Interface JavaFX
```
Run → MainApp.java
```
Avec les VM options :
```
--module-path "libs" --add-modules javafx.controls,javafx.fxml
```

### Tests
```
Run → ExpeditionTest.java
```

---

## 📁 Structure des fichiers

```
exam_design_patterns/
├── src/
│   ├── main/java/ma/enset/logistique/   ← Code source
│   └── test/java/ma/enset/logistique/   ← Tests JUnit 5
├── libs/                                ← JARs (AspectJ, JavaFX, JUnit)
├── pom.xml                              ← Configuration Maven
├── .gitignore
└── README.md
```

---

## 🧪 Tests

| Test | Pattern vérifié |
|---|---|
| `testTarifStandard()` | Strategy |
| `testTarifExpress()` | Strategy |
| `testAdapter()` | Adapter |
| `testDecoratorSuiviRenforce()` | Decorator |
| `testDecoratorManutention()` | Decorator |
| `testDecoratorCumul()` | Decorator |
| `testEtatInitial()` | State |
| `testTransitionEnTransit()` | State |
| `testTransitionLivree()` | State |
| `testAjoutTronconEnTransitRefuse()` | State |
| `testObserver()` | Observer |
| `testDesabonnement()` | Observer |
| `testSecuriteClientNePeutPasExpedier()` | Security / AOP |
| `testSecuriteAgentPeutExpedier()` | Security / AOP |
| `testEstimerCout()` | Strategy + Model |
| `testBuilder()` | Builder |
| `testFactoryStandard()` | Factory |
| `testFactoryExpress()` | Factory |
| `testFactoryLegacy()` | Factory + Adapter |
| `testCommand()` | Command |

---

## 👤 Auteur

**SEKKAT Badr**
FI GLSID — Génie du Logiciel et Systèmes Informatiques Distribués
ENSET Mohammedia — 2025/2026
