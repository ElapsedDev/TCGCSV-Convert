package dev.elapsed.tcg.modules;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import dev.elapsed.tcg.TCGConvert;
import dev.elapsed.tcg.database.Configurations;
import dev.elapsed.tcg.database.TCGDatabase;
import dev.elapsed.tcg.database.data.TCGGroup;
import dev.elapsed.tcg.database.data.fields.group.GroupField;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class GroupScan implements TCGScanner {


    @Override
    public void scan() {

        // Make a better cache system with reading the manifest endpoint
        if (Configurations.CACHE_GROUP_QUERY) return;

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://tcgcsv.com/tcgplayer/3/groups"))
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

                GroupField field = TCGConvert.getInstance().getMapper().treeToValue(node, GroupField.class);

                TCGGroup group = new TCGGroup();
                group.setGroupID(field.groupId());
                group.setName(field.name());
                group.setCategoryID(field.categoryId());
                group.setAbbreviation(field.abbreviation());
                group.setSupplemental(field.isSupplemental());
                group.setPublishedOn(field.publishedOn());
                group.setModifiedOn(field.modifiedOn());

                TCGDatabase.GROUPS.put(field.groupId(), group);
                counter++;
            }

            System.out.println("Added " + counter + " groups");
        } catch (Exception e) {
            // At least log the exception so you know *why* it failed
            System.err.println("Issue running the update command:");
            e.printStackTrace();
        }
    }
}
