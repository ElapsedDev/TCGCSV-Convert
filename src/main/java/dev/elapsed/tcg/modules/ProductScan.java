package dev.elapsed.tcg.modules;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import dev.elapsed.tcg.TCGConvert;
import dev.elapsed.tcg.database.Configurations;
import dev.elapsed.tcg.database.TCGDatabase;
import dev.elapsed.tcg.database.data.TCGProduct;
import dev.elapsed.tcg.database.data.fields.product.CardExtendedInfo;
import dev.elapsed.tcg.database.data.fields.product.ProductField;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

public class ProductScan implements TCGScanner {

    @Override
    public void scan() {

        // Make a better cache system with reading the manifest endpoint
        if (Configurations.CACHE_PRODUCT_QUERY) return;

        try {
            for (int groupID : TCGDatabase.GROUPS.keySet()) {

                String URL = "https://tcgcsv.com/tcgplayer/3/" + groupID + "/products";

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

                    ProductField field = TCGConvert.getInstance().getMapper().treeToValue(node, ProductField.class);

                    List<CardExtendedInfo> extendedInfo = new ArrayList<>();

                    for (JsonNode extended : node.get("extendedData")) {

                        String dataName = extended.get("name").asText();
                        String dataDisplayName = extended.get("displayName").asText();
                        String dataValue = extended.get("value").asText();

                        extendedInfo.add(new CardExtendedInfo(dataName, dataDisplayName, dataValue));
                    }

                    TCGProduct product = new TCGProduct();
                    product.setProductId(field.productId());
                    product.setGroupId(field.groupId());
                    product.setName(field.name());
                    product.setCleanName(field.cleanName());
                    product.setImageUrl(field.imageUrl());
                    product.setCategoryId(field.categoryId());
                    product.setUrl(field.url());
                    product.setModifiedOn(field.modifiedOn());
                    product.setImageCount(field.imageCount());
                    product.setExtendedInfo(extendedInfo);
                    product.setPresale(field.presaleInfo().isPresale());
                    product.setReleasedOn(field.presaleInfo().releasedOn());
                    product.setNote(field.presaleInfo().note());

                    TCGDatabase.PRODUCTS.put(product.getProductId(), product);
                    counter++;
                }
            }

        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
        }

    }
}
