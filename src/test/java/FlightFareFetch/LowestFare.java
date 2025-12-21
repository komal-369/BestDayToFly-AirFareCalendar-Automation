package FlightFareFetch;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.FileReader;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class LowestFare {

    public static void getLowest(String filePath) throws Exception {
        JsonElement element = JsonParser.parseReader(new FileReader(filePath));

        // Handle double-encoded JSON string
        JsonObject json = element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()
                ? JsonParser.parseString(element.getAsString()).getAsJsonObject()
                : element.getAsJsonObject();

        double minPrice = Double.MAX_VALUE;
        Map<String, String> lowestDates = new LinkedHashMap<>();
        int count = 0;

        if (json.has("fares")) {
            // MMT / Goibibo style
            JsonObject fares = json.getAsJsonObject("fares");
            for (var entry : fares.entrySet()) {
                if (count++ >= 30) break;
                JsonObject fare = entry.getValue().getAsJsonObject();
                double price = Double.parseDouble(fare.get("fr").getAsString().replace(",", "").trim());
                String date = fare.get("txt").getAsString();

                if (price < minPrice) {
                    minPrice = price;
                    lowestDates.clear();
                    lowestDates.put(entry.getKey(), date);
                } else if (price == minPrice) {
                    lowestDates.put(entry.getKey(), date);
                }
            }
        } else if (json.has("dayData")) {
            // Cleartrip style
            JsonArray dayData = json.getAsJsonArray("dayData");
            for (JsonElement e : dayData) {
                if (count++ >= 30) break;
                JsonObject fare = e.getAsJsonObject();
                if (!fare.get("farePresent").getAsBoolean()) continue;

                double price = fare.get("amount").getAsDouble();
                String date = fare.get("date").getAsString();

                if (price < minPrice) {
                    minPrice = price;
                    lowestDates.clear();
                    lowestDates.put(date, date);
                } else if (price == minPrice) {
                    lowestDates.put(date, date);
                }
            }
        } else {
            System.out.println("Unknown JSON format");
            return;
        }

        System.out.println("Lowest price: ₹" + minPrice);
        System.out.println("Dates with lowest price:");
        lowestDates.values().forEach(System.out::println);

    }
}
