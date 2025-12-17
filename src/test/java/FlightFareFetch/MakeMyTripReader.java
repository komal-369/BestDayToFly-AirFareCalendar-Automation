package FlightFareFetch;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class MakeMyTripReader {
    public static void MakeMyTripFare() {
        try {
            ObjectMapper mapper = new ObjectMapper();

            JsonNode root = mapper.readTree(
                    new File("D:\\My_Work\\Proj_jdk\\src\\main\\resources\\mmt_flight_result.json")
            );

            JsonNode faresNode = root.get("fares");

            if (faresNode == null || faresNode.isEmpty()) {
                System.out.println("❌ No fares found");
                return;
            }

            int lowestPrice = Integer.MAX_VALUE;
            List<String> lowestResults = new ArrayList<>();
            LocalDate lowestPriceDate = null;
            String lowestPriceAirline = null;

            DateTimeFormatter jsonDateFormatter = DateTimeFormatter.ofPattern("ddMMyy");
            LocalDate today = LocalDate.now();
            LocalDate lastDate = today.plusDays(30);

            Iterator<Map.Entry<String, JsonNode>> dates = faresNode.fields();

            while (dates.hasNext()) {
                Map.Entry<String, JsonNode> entry = dates.next();

                String dateKey = entry.getKey();
                JsonNode fareObj = entry.getValue();

                // 1️⃣ Parse date from key
                LocalDate fareDate;
                try {
                    fareDate = LocalDate.parse(dateKey, jsonDateFormatter);
                } catch (Exception e) {
                    continue; // invalid date format
                }

                // 2️⃣ Filter only next 30 days
                if (fareDate.isBefore(today) || fareDate.isAfter(lastDate)) {
                    continue;
                }

                // 3️⃣ Price safe parsing
                String priceStr = fareObj.path("fr").asText("").replace(",", "").trim();
                if (priceStr.isEmpty()) continue;

                int price;
                try {
                    price = Integer.parseInt(priceStr);
                } catch (NumberFormatException e) {
                    continue;
                }

                // AIRLINE (SAFE)
                String airline = "UNKNOWN";

                JsonNode airlineInfo = fareObj.get("airlineInfo");
                if (airlineInfo != null && airlineInfo.has("name")) {
                    airline = airlineInfo.get("name").asText();
                }

                String resultLine =
                        "Date: " + fareDate +
                                " | Airline: " + airline +
                                " | Price: ₹" + price;

                if (price < lowestPrice) {
                    lowestPrice = price;
                    lowestResults.clear();          // reset old results
                    lowestResults.add(resultLine);  // add new lowest
                } else if (price == lowestPrice) {
                    lowestResults.add(resultLine);  // add same lowest
                }
            }

            if (!lowestResults.isEmpty()) {
                System.out.println("Lowest price in next 30 days: ₹" + lowestPrice);
                lowestResults.forEach(System.out::println);
            } else {
                System.out.println("No valid fares found in next 30 days");
            }


        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
