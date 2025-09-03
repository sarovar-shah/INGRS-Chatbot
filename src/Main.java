import java.util.*;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Parser parser = new Parser();
        DatabaseHelper db = new DatabaseHelper();
        db.createSchema();
        db.populateSampleData();

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.print("Enter your query: ");
            String line = sc.nextLine();
            if (line == null) break;
            line = line.trim();
            if (line.equalsIgnoreCase("exit") || line.equalsIgnoreCase("quit")) break;
            if (line.isEmpty()) continue;

            Map<String, String> params = parser.parse(line);
            System.out.println("Parsed Parameters: " + params);

            List<Map<String, String>> results = db.queryGroundwaterData(params);
            if (results.isEmpty()) {
                System.out.println("No data found for your query.\n");
            } else {
                System.out.println("Results:");
                for (Map<String, String> r : results) {
                    System.out.println(r);
                }
                System.out.println();
            }
        }

        sc.close();
        System.out.println("Bye.");
    }
}
