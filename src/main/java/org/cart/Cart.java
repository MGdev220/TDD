package org.cart;

import java.util.*;
import java.util.stream.Collectors;

public class Cart {

    // Clé composite pour garantir l'unicité du couple Référence/Prix
    private record ItemKey(String reference, double price) {}

    // Stockage : Map<Couple, Quantité>
    private final Map<ItemKey, Integer> items;


    // --- [NOUVEAU CODE ATELIER 2]
    // Record pour les promos
    private record Promo(String code, String reference, int percent, double minPrice) {}
    // Stockage des promos
    private final Map<String, Promo> availablePromos = new HashMap<>();
    private final Set<String> activePromos = new HashSet<>();

    public Cart() {
        this.items = new HashMap<>();
    }

    // Dans Cart.java
    public boolean activatePromo(String code) {
        return false; // Implémentation naïve suffisante pour le moment
    }

    /**
     * Ajoute une quantité d'un produit au panier.
     */
    public void addItem(String reference, double price, int quantity) {
        validateInput(reference, price, quantity);

        ItemKey key = new ItemKey(reference, price);
        this.items.merge(key, quantity, Integer::sum);
    }

    /**
     * Retire une quantité d'un produit, en priorité sur les prix les plus élevés.
     */
    public void removeItem(String reference, int quantity) {
        if (reference == null || reference.trim().isEmpty()) {
            throw new IllegalArgumentException("La référence doit être une chaîne non vide.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("La quantité doit être un entier positif non nul.");
        }

        // 1. Récupérer toutes les clés correspondant à la référence
        List<ItemKey> candidates = items.keySet().stream()
                .filter(k -> k.reference().equals(reference))
                .sorted(Comparator.comparingDouble(ItemKey::price).reversed()) // Tri décroissant (plus cher en premier)
                .collect(Collectors.toList());

        if (candidates.isEmpty()) {
            throw new IllegalArgumentException("La référence '" + reference + "' n'est pas dans le panier.");
        }

        // 2. Vérifier si on a assez de stock total
        int totalAvailable = candidates.stream().mapToInt(items::get).sum();
        if (totalAvailable < quantity) {
            throw new IllegalArgumentException("Quantité insuffisante dans le panier pour ce retrait.");
        }

        // 3. Algorithme de retrait
        int remainingToRemove = quantity;

        for (ItemKey key : candidates) {
            if (remainingToRemove == 0) break;

            int available = items.get(key);

            if (available > remainingToRemove) {
                // On réduit simplement la quantité
                items.put(key, available - remainingToRemove);
                remainingToRemove = 0;
            } else {
                // On vide cette ligne de prix et on passe à la suivante
                remainingToRemove -= available;
                items.remove(key);
            }
        }
    }

    /**
     * Retourne le montant total du panier.
     */
    public double getTotalAmount() {
        return items.entrySet().stream()
                .mapToDouble(entry -> entry.getKey().price() * entry.getValue())
                .sum();
    }

    /**
     * Liste les références présentes sans doublon.
     */
    public List<String> getReferences() {
        return items.keySet().stream()
                .map(ItemKey::reference)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * Liste les prix unitaires pour une référence donnée.
     */
    public List<Double> getUnitPrices(String reference) {
        return items.keySet().stream()
                .filter(k -> k.reference().equals(reference))
                .map(ItemKey::price)
                .collect(Collectors.toList());
    }

    /**
     * Retourne la quantité totale pour une référence (ou pour un couple précis si le prix est fourni).
     */
    public int getTotalQuantity(String reference, Double price) {
        if (price != null) {
            return items.getOrDefault(new ItemKey(reference, price), 0);
        }
        return items.entrySet().stream()
                .filter(e -> e.getKey().reference().equals(reference))
                .mapToInt(Map.Entry::getValue)
                .sum();
    }

    // Surcharge pour faciliter l'appel sans prix
    public int getTotalQuantity(String reference) {
        return getTotalQuantity(reference, null);
    }

    /**
     * Retourne le montant total pour un couple référence/prix spécifique.
     */
    public double getCoupleAmount(String reference, double price) {
        Integer qty = items.get(new ItemKey(reference, price));
        if (qty == null) {
            throw new IllegalArgumentException("Ce couple référence/prix n'existe pas.");
        }
        return qty * price;
    }

    private void validateInput(String reference, double price, int quantity) {
        if (reference == null || reference.trim().isEmpty()) {
            throw new IllegalArgumentException("La référence doit être une chaîne non vide.");
        }
        if (price <= 0) {
            throw new IllegalArgumentException("Le prix doit être positif non nul.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("La quantité doit être un entier positif non nul.");
        }
    }
}