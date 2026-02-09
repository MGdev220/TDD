# TDD - Panier d'achat

## Atelier 1 - Test d'une classe générée

### Étape 1 - Classe `Cart`
Classe `Cart` implémentée en Java avec les fonctionnalités suivantes :
- Constructeur initialisant un panier vide
- Ajout d'un produit (référence, prix, quantité) sans doublon pour un couple référence/prix
- Retrait d'une quantité d'une référence, en commençant par les articles les plus chers
- Accesseur du montant total du panier
- Accesseur listant les références sans doublon
- Accesseur listant les prix unitaires pour une référence donnée
- Accesseur retournant la quantité totale d'une référence (avec ou sans prix spécifié)
- Accesseur retournant le montant total pour un couple référence/prix
- Gestion des erreurs pour toute entrée invalide (référence vide/null, prix ≤ 0, quantité ≤ 0, etc.)

### Étape 2 - Tests unitaires
Tests écrits au format AAA (Arrange, Act, Assert) couvrant :
- Cas nominaux (ajout, retrait, accesseurs)
- Cas extrêmes (retrait total, même référence à prix différents)
- Cas d'erreur (référence vide, prix négatif, quantité nulle, retrait excessif, référence absente)

### Étape 3 - Corrections
Corrections appliquées suite aux résultats des tests.

---

## Atelier 2 - Ajout par TDD

### Étape 1 - Code promo (%)
- Activation d'un code promo inconnu retourne `false`
- Enregistrement d'un code promo N% sur une référence non présente dans le panier
- Application de la réduction lorsque le code est activé
- Promos cumulables pour des références différentes
- Promos non cumulables pour une même référence (activation retourne `false`)
- Possibilité de définir un prix minimum pour l'application de la réduction

### Étape 2 - N achetés, 1 offert
- Enregistrement d'une promo « N achetés, 1 offert » pour une référence donnée
- Gestion des différents cas de quantité (insuffisante, exacte, large, très large)
- Les articles offerts sont les moins chers
- Diminution de la quantité impacte l'application de la promo
- Cumul possible avec une promo pourcentage sur la même référence

---

## Stack technique
- **Langage** : Java
- **Tests** : JUnit 5
