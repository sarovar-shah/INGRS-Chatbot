import java.util.*;

public class DatabaseHelper {
    private final List<Map<String, String>> data = new ArrayList<>();

    // simple "schema": just clear the list
    public void createSchema() {
        data.clear();
    }

    // populate with sample rows (includes Patiala 2019 and Hisar etc.)
    public void populateSampleData() {
        data.clear();

        addRow("punjab", "patiala", "over-exploited", 2019);
        addRow("punjab", "amritsar", "critical", 2020);
        addRow("punjab", "ludhiana", "unsafe", 2021);
        addRow("haryana", "hisar", "safe", 2020);
        addRow("haryana", "rohtak", "critical", 2020);
        addRow("delhi", "north", "safe", 2020);

        // add more rows to make dataset richer
        addRow("punjab", "patiala", "critical", 2020);
        addRow("punjab", "ludhiana", "critical", 2020);
        addRow("haryana", "gurugram", "over-exploited", 2019);
        addRow("rajasthan", "jaipur", "safe", 2020);
        addRow("maharashtra", "pune", "unsafe", 2021);
        addRow("bihar", "patna", "critical", 2019);

        // add some duplicates/variants to simulate real DB
        addRow("punjab", "patiala", "over-exploited", 2020);
        addRow("punjab", "amritsar", "safe", 2019);
        addRow("haryana", "hisar", "critical", 2019);
        addRow("haryana", "hisar", "safe", 2021);

        // ✅ Example: backend me khud se add & delete karna
        addRecord("delhi", "rohini", "safe", 2023);
        deleteRecord("punjab", "ludhiana", 2020);
    }

    // 🔹 Internal row adder
    private void addRow(String state, String block, String status, int year) {
        Map<String, String> r = new LinkedHashMap<>();
        r.put("state", state.toLowerCase());
        r.put("block", block.toLowerCase());
        r.put("status", status.toLowerCase());
        r.put("year", String.valueOf(year));
        data.add(r);
    }

    // ✅ Public method to add new record dynamically (backend me call karega)
    public void addRecord(String state, String block, String status, int year) {
        addRow(state, block, status, year);
    }

    // ✅ Delete record by state+block+year
    public boolean deleteRecord(String state, String block, int year) {
        return data.removeIf(row ->
                row.get("state").equalsIgnoreCase(state) &&
                        row.get("block").equalsIgnoreCase(block) &&
                        row.get("year").equals(String.valueOf(year))
        );
    }

    // 📋 Print all records (testing purpose)
    public void printAll() {
        if (data.isEmpty()) {
            System.out.println("Database is empty.");
        } else {
            for (Map<String, String> row : data) {
                System.out.println(row);
            }
        }
    }

    /**
     * Filter data using params. Supported keys: state, block, status, year, year_from, year_to
     */
    public List<Map<String, String>> queryGroundwaterData(Map<String, String> params) {
        List<Map<String, String>> out = new ArrayList<>();
        for (Map<String, String> row : data) {
            boolean ok = true;

            if (params.containsKey("state")) {
                if (!row.get("state").equalsIgnoreCase(params.get("state"))) ok = false;
            }
            if (params.containsKey("block")) {
                if (!row.get("block").equalsIgnoreCase(params.get("block"))) ok = false;
            }
            if (params.containsKey("status")) {
                if (!row.get("status").equalsIgnoreCase(params.get("status"))) ok = false;
            }
            if (params.containsKey("year")) {
                if (!row.get("year").equals(params.get("year"))) ok = false;
            }
            if (params.containsKey("year_from")) {
                try {
                    int yFrom = Integer.parseInt(params.get("year_from"));
                    if (Integer.parseInt(row.get("year")) < yFrom) ok = false;
                } catch (NumberFormatException ignored) {}
            }
            if (params.containsKey("year_to")) {
                try {
                    int yTo = Integer.parseInt(params.get("year_to"));
                    if (Integer.parseInt(row.get("year")) > yTo) ok = false;
                } catch (NumberFormatException ignored) {}
            }

            if (ok) out.add(row);
        }
        return out;
    }
}
