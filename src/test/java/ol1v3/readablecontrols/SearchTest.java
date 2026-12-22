package ol1v3.readablecontrols;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ol1v3.readablecontrols.model.Search;
import org.junit.jupiter.api.Test;

class SearchTest {
    @Test
    void everyWordAnyOrder() {
        Search search = new Search("  Inventory OPEN ");
        assertTrue(search.matches(Search.normal("Open/Close Inventory")));
        assertFalse(search.matches(Search.normal("Open Chat")));
        assertTrue(new Search("").empty());
        assertTrue(new Search(" ").matches("anything"));
    }

    @Test
    void oneKey() {
        assertTrue(new Search("G ").is("g"));
        assertFalse(new Search("g h").is("g"));
    }
}
