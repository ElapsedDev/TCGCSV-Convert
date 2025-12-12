package dev.elapsed.tcg.modules;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import dev.elapsed.tcg.TCGConvert;
import dev.elapsed.tcg.database.TCGDatabase;
import dev.elapsed.tcg.database.data.TCGProduct;
import dev.elapsed.tcg.database.data.fields.price.PriceField;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class PriceScan implements TCGScanner {

    @Override
    public void scan() {

        try {
            for (int groupID : TCGDatabase.GROUPS.keySet()) {

                String URL = "https://tcgcsv.com/tcgplayer/3/" + groupID + "/prices";

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(URL))
                        .header("Accept", "application/json")
                        .header("User-Agent", "TCGConvert/1.0 (+https://tcgconvert)")
                        .GET()
                        .build();

                HttpResponse<String> response = TCGConvert.getInstance().getClient().send(
                        request,
                        HttpResponse.BodyHandlers.ofString()
                );

                if (response.statusCode() != 200) {
                    throw new IOException("HTTP " + response.statusCode() + " — " + response.body());
                }

                TCGConvert.getInstance().incrementScanCount();

                JsonNode root = TCGConvert.getInstance().getMapper().readTree(response.body());

                ArrayNode items = (ArrayNode) root.get("results");;

                int counter = 0;

                for (JsonNode node : items) {

                    PriceField field = TCGConvert.getInstance().getMapper().treeToValue(node, PriceField.class);

                    if (!TCGDatabase.PRODUCTS.containsKey(field.productId())) continue;

                    TCGProduct product = TCGDatabase.PRODUCTS.get(field.productId());
                    product.registerSubType(field.subTypeName(), field);

                    counter++;
                }
            }

        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }


    }
}
