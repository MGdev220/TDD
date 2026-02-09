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

        cart.addItem("Stylo", 2.0, 5);

        cart.addItem("Stylo", 2.0, 3); // Même ref, même prix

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


        cart.addItem("Stylo", 100.0, 2); // Valeur 200
        cart.addItem("Stylo", 10.0, 10); // Valeur 100
        // Total stylos : 12, Valeur Totale : 300

        // Act : On retire 3 stylos. 
        // Attendu : Les 2 à 100.0 partent d'abord, puis 1 à 10.0 part.
        cart.removeItem("Stylo", 3);

        // Assert
        assertEquals(9, cart.getTotalQuantity("Stylo")); // 12 - 3


        assertEquals(0, cart.getTotalQuantity("Stylo", 100.0));


        assertEquals(9, cart.getTotalQuantity("Stylo", 10.0));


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

        cart.addPromo("NOEL10", "Ecran", 10);


        cart.addItem("Ecran", 100.0, 1);


        boolean activated = cart.activatePromo("NOEL10");


        assertTrue(activated, "Le code devrait s'activer");

        assertEquals(90.0, cart.getTotalAmount(), 0.001);
    }
    @Test
    void testAddBuyNGet1FreePromo() {
        // On veut une promo : 2 achetés, le 3ème offert sur les "Cahiers"
        cart.addPromoBuyNGet1("CAHIER3POUR2", "Cahier", 2);

        // Vérification basique que ça ne plante pas et que c'est activable
        cart.addItem("Cahier", 5.0, 3);
        boolean activated = cart.activatePromo("CAHIER3POUR2");

        assertTrue(activated);
    }

    @Test
    void testBuy2Get1FreeAppliesToCheapest() {
        // Arrange
        cart.addPromoBuyNGet1("PROMO_STYLO", "Stylo", 2); // 2 achetés = 1 offert

        // On ajoute 3 stylos avec des prix différents
        cart.addItem("Stylo", 10.0, 1); // Cher
        cart.addItem("Stylo", 5.0, 2);  // Pas cher
        // Total articles : 3.
        // Prix total brut : 10 + 5 + 5 = 20.
        // Promo : pour chaque lot de 3 (2+1), le moins cher (5.0) est offert.
        // Attendu : 20 - 5 = 15.

        // Act
        cart.activatePromo("PROMO_STYLO");

        // Assert
        assertEquals(15.0, cart.getTotalAmount(), 0.001);
    }

    @Test
    void testCumulatePromos() {
        // 2 achetés 1 offert
        cart.addPromoBuyNGet1("3POUR2", "Livre", 2);
        // ET -10% sur le reste
        cart.addPromo("SOLDE10", "Livre", 10);

        cart.addItem("Livre", 10.0, 3); // Total brut 30.0

        cart.activatePromo("3POUR2");
        cart.activatePromo("SOLDE10");

        // Calcul attendu :
        // 1. Lot : 3 livres -> 1 gratuit. Reste à payer : 2 * 10.0 = 20.0
        // 2. Pourcentage : 20.0 - 10% = 18.0

        assertEquals(18.0, cart.getTotalAmount(), 0.001);
    }


}