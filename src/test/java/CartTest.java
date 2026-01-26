import org.cart.Cart;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.List;


import static org.junit.Assert.assertEquals;
import static org.junit.jupiter.api.Assertions.*;
import static org.testng.Assert.assertThrows;

class CartTest {

    private Cart cart;

    @BeforeEach
    void setUp() {
        cart = new Cart();
    }

    // --- Tests d'ajout (ADD) ---

    @Test
    void testAddItemNominal() {
        // Arrange
        String ref = "Pomme";
        double price = 1.5;
        int qty = 10;

        // Act
        cart.addItem(ref, price, qty);

        // Assert
        assertEquals(10, cart.getTotalQuantity(ref));
        assertEquals(15.0, cart.getTotalAmount(), 0.001);
    }

    @Test
    void testAddItemUpdatesQuantityForSameCouple() {
        // Arrange
        cart.addItem("Stylo", 2.0, 5);
        // Act
        cart.addItem("Stylo", 2.0, 3); // Même ref, même prix
        // Assert
        assertEquals(8, cart.getTotalQuantity("Stylo", 2.0));
    }

    @Test
    void testAddItemErrors() {
        // Act & Assert
        Assertions.assertThrows(IllegalArgumentException.class, () -> cart.addItem("", 10.0, 1));
        Assertions.assertThrows(IllegalArgumentException.class, () -> cart.addItem("A", -5.0, 1));
        Assertions.assertThrows(IllegalArgumentException.class, () -> cart.addItem("A", 10.0, 0));
    }

    // --- Tests de retrait (REMOVE - Logique métier complexe) ---

    @Test
    void testRemoveItemHighestPriceFirst() {
        // Arrange : Cas critique de l'énoncé
        // On a des stylos chers (Gold) et des stylos pas chers (Silver)
        cart.addItem("Stylo", 100.0, 2); // Valeur 200
        cart.addItem("Stylo", 10.0, 10); // Valeur 100
        // Total stylos : 12, Valeur Totale : 300

        // Act : On retire 3 stylos. 
        // Attendu : Les 2 à 100.0 partent d'abord, puis 1 à 10.0 part.
        cart.removeItem("Stylo", 3);

        // Assert
        assertEquals(9, cart.getTotalQuantity("Stylo")); // 12 - 3

        // Il ne doit rester AUCUN stylo à 100.0
        assertEquals(0, cart.getTotalQuantity("Stylo", 100.0));

        // Il doit rester 9 stylos à 10.0
        assertEquals(9, cart.getTotalQuantity("Stylo", 10.0));

        // Valeur restante : 9 * 10 = 90
        assertEquals(90.0, cart.getTotalAmount(), 0.001);
    }

    @Test
    void testRemoveItemThrowsIfQuantityTooHigh() {
        cart.addItem("A", 10.0, 5);
        Assertions.assertThrows(IllegalArgumentException.class, () -> cart.removeItem("A", 6));
    }

    @Test
    void testRemoveItemThrowsIfRefNotFound() {
        cart.addItem("A", 10.0, 5);
        Assertions.assertThrows(IllegalArgumentException.class, () -> cart.removeItem("Z", 1));
    }

    // --- Tests Accesseurs ---

    @Test
    void testAccessors() {
        cart.addItem("A", 10.0, 1);
        cart.addItem("B", 20.0, 1);
        cart.addItem("A", 30.0, 1);

        // Références uniques
        List<String> refs = cart.getReferences();
        assertEquals(2, refs.size());
        assertTrue(refs.contains("A") && refs.contains("B"));

        // Prix unitaires pour A
        List<Double> pricesA = cart.getUnitPrices("A");
        assertEquals(2, pricesA.size());
        assertTrue(pricesA.contains(10.0) && pricesA.contains(30.0));
    }

    @Test
    void testGetCoupleAmount() {
        cart.addItem("Ordi", 1000.0, 2);
        assertEquals(2000.0, cart.getCoupleAmount("Ordi", 1000.0), 0.001);
    }


    @Test
    void testActivateUnknownPromoReturnsFalse() {
        assertFalse(cart.activatePromo("CODE_INEXISTANT"));
    }

    @Test
    void testApplyPromoPercentage() {
        // 1. D'abord on enregistre la promo (car la référence ne doit pas être dans le panier)
        cart.addPromo("NOEL10", "Ecran", 10);

        // 2. Ensuite on ajoute le produit
        cart.addItem("Ecran", 100.0, 1);

        // 3. Enfin on active le code
        boolean activated = cart.activatePromo("NOEL10");

        // Assert
        assertTrue(activated, "Le code devrait s'activer");
        // 100 - 10% = 90
        assertEquals(90.0, cart.getTotalAmount(), 0.001);
    }
}