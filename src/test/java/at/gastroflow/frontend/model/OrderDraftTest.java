package at.gastroflow.frontend.model;

import at.gastroflow.backend.dto.ProductDTO;
import at.gastroflow.backend.dto.OrderDTO;
import at.gastroflow.backend.model.OrderStatus;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class OrderDraftTest {

    private OrderDraft draft;
    private ProductDTO burger;
    private ProductDTO cola;

    @BeforeEach
    void setUp() {

        draft = new OrderDraft(1);

        burger = new ProductDTO(
                UUID.randomUUID(),
                "Classic Burger",
                new BigDecimal("12.90"),
                "Burger",
                true,
                "Speisen"
        );

        cola = new ProductDTO(
                UUID.randomUUID(),
                "Cola",
                new BigDecimal("3.50"),
                "Getränk",
                true,
                "Getränke"
        );
    }

    @Test
    void addingSameProductIncreasesQuantity() {

        OrderDraft.Line first = draft.add(burger);
        OrderDraft.Line second = draft.add(burger);

        assertSame(first, second);
        assertEquals(1, draft.getLines().size());
        assertEquals(2, first.getQuantity());
    }

    @Test
    void quantityStaysBetweenOneAndMaximum() {

        OrderDraft.Line line = draft.add(burger);

        draft.decrease(line);

        assertEquals(1, line.getQuantity());

        for (int i = 0; i < 200; i++) {
            draft.increase(line);
        }

        assertEquals(
                OrderDraft.MAX_QUANTITY,
                line.getQuantity()
        );
    }

    @Test
    void removeDeletesOnlyThatLine() {

        OrderDraft.Line line = draft.add(burger);

        draft.add(cola);
        draft.remove(line);

        assertEquals(1, draft.getLines().size());

        assertSame(
                cola,
                draft.getLines().get(0).getProduct()
        );
    }

    @Test
    void totalIsSumOfAllLines() {

        OrderDraft.Line line = draft.add(burger);

        draft.increase(line);
        draft.add(cola);

        assertEquals(
                new BigDecimal("29.30"),
                draft.getTotal()
        );

        assertEquals(3, draft.getItemCount());
    }

    @Test
    void totalIsCalculatedExactly() {

        ProductDTO cheap = new ProductDTO(
                UUID.randomUUID(),
                "Test",
                new BigDecimal("0.10"),
                "Testprodukt",
                true,
                "Speisen"
        );

        OrderDraft.Line line = draft.add(cheap);

        draft.increase(line);
        draft.increase(line);

        assertEquals(
                new BigDecimal("0.30"),
                draft.getTotal()
        );
    }

    @Test
    void emptyDraftCostsNothing() {

        assertEquals(BigDecimal.ZERO, draft.getTotal());
        assertTrue(draft.isEmpty());
    }

    @Test
    void sameProductWithAndWithoutRequestAreSeparateLines() {

        OrderDraft.Line withRequest = draft.add(burger);

        withRequest.setNote("ohne Zwiebeln");

        OrderDraft.Line normal = draft.add(burger);

        assertEquals(2, draft.getLines().size());
        assertEquals("", normal.getNote());

        assertEquals(
                "1× Classic Burger: ohne Zwiebeln",
                draft.getNoteText()
        );
    }

    @Test
    void lineBreaksInARequestStayOnOneLine() {

        draft.add(burger)
                .setNote("ohne Zwiebeln\n\n  extra Käse");

        assertEquals(
                "1× Classic Burger: ohne Zwiebeln, extra Käse",
                draft.getNoteText()
        );
    }

    @Test
    void creatingOrderRequest() {

        draft.add(burger);
        draft.add(cola);

        OrderDTO order = draft.toRequest("Service", 2);

        assertEquals(draft.getId(), order.getId());
        assertEquals(1, order.getTableNumber());
        assertEquals("Service", order.getWaiter());
        assertEquals(2, order.getGuests());
        assertEquals(OrderStatus.NEU, order.getStatus());
        assertEquals(2, order.getItems().size());

        assertEquals(
                new BigDecimal("16.40"),
                order.getTotal()
        );
    }

    @Test
    void orderCanBeMarkedAsSent() {

        assertFalse(draft.isSent());

        draft.markSent();

        assertTrue(draft.isSent());
    }

    @Test
    void clearingDraftRemovesAllProducts() {

        draft.add(burger);
        draft.add(cola);

        draft.clear();

        assertTrue(draft.isEmpty());
        assertEquals(0, draft.getItemCount());
        assertEquals(BigDecimal.ZERO, draft.getTotal());
    }
}