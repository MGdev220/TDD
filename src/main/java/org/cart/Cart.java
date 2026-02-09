package org.cart;

import java.util.*;
import java.util.stream.Collectors;

public class Cart {


    private record ItemKey(String reference, double price) {}


    private final Map<ItemKey, Integer> items;
    public enum PromoType { PERCENT, BUY_N_GET_1 }


    // --- [NOUVEAU CODE ATELIER 2]
    // Record pour les promos
    private record Promo(String code, String reference, PromoType type, double value, double minPrice) {}
    // Stockage des promos
    private final Map<String, Promo> availablePromos = new HashMap<>();
    private final Set<String> activePromos = new HashSet<>();

    public Cart() {
        this.items = new HashMap<>();
    }

    public void addPromo(String code, String reference, int percent, double minPrice) {
        boolean refExists = items.keySet().stream().anyMatch(k -> k.reference().equals(reference));
        if (refExists) throw new IllegalArgumentException("Impossible d'ajouter une promo sur un produit déjà dans le panier");

        // Correction : On utilise PromoType.PERCENT et on passe 'percent' dans le champ 'value'
        availablePromos.put(code, new Promo(code, reference, PromoType.PERCENT, percent, minPrice));
    }

    // Surcharge pour garder la compatibilité avec tes tests existants
    public void addPromo(String code, String reference, int percent) {
        addPromo(code, reference, percent, 0.0);
    }
    public boolean activatePromo(String code) {
        if (!availablePromos.containsKey(code)) return false;

        //  on ne peut pas activer 2 codes pour la même ref
        Promo newPromo = availablePromos.get(code);
        boolean refAlreadyDiscounted = activePromos.stream()
                .map(availablePromos::get)
                .anyMatch(p -> p.reference().equals(newPromo.reference()));

        if (refAlreadyDiscounted) return false;

        activePromos.add(code);
        return true;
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
        // Construction de la map "plate" (Reference -> Liste de prix)
        Map<String, List<Double>> allItemsByRef = new HashMap<>();
        for (var entry : items.entrySet()) {
            String ref = entry.getKey().reference();
            double price = entry.getKey().price();
            int qty = entry.getValue();
            allItemsByRef.computeIfAbsent(ref, k -> new ArrayList<>())
                    .addAll(Collections.nCopies(qty, price));
        }

        return allItemsByRef.entrySet().stream()
                .mapToDouble(e -> calculateReferenceTotal(e.getKey(), e.getValue()))
                .sum();
    }

    private double calculateReferenceTotal(String reference, List<Double> prices) {
        prices.sort(Collections.reverseOrder()); // Plus cher en premier

        Promo percentPromo = findActivePromo(reference, PromoType.PERCENT);
        Promo batchPromo = findActivePromo(reference, PromoType.BUY_N_GET_1);

        double total = 0.0;

        // Application Promo Lot
        if (batchPromo != null) {
            int batchSize = (int) batchPromo.value() + 1;
            for (int i = 0; i < prices.size(); i++) {
                // On saute le gratuit (le moins cher du lot courant)
                if ((i + 1) % batchSize != 0) {
                    total += prices.get(i);
                }
            }
        } else {
            total = prices.stream().mapToDouble(d -> d).sum();
        }

        // Application Promo Pourcentage (Cumul)
        if (percentPromo != null) {
            // Appliquer si au moins un article respecte le prix min (simplification)
            boolean conditionMet = prices.stream().anyMatch(p -> p >= percentPromo.minPrice());
            if (conditionMet) {
                total *= (1.0 - (percentPromo.value() / 100.0));
            }
        }

        return total;
    }

    private Promo findActivePromo(String reference, PromoType type) {
        return activePromos.stream()
                .map(availablePromos::get)
                .filter(p -> p.reference().equals(reference) && p.type() == type)
                .findFirst()
                .orElse(null);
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

    public void addPromoBuyNGet1(String code, String reference, int quantityRequired) {
        boolean refExists = items.keySet().stream().anyMatch(k -> k.reference().equals(reference));
        if (refExists) throw new IllegalArgumentException("Produit déjà présent");

        // Correction : On passe 'quantityRequired' dans le champ 'value'
        availablePromos.put(code, new Promo(code, reference, PromoType.BUY_N_GET_1, quantityRequired, 0.0));
    }
}