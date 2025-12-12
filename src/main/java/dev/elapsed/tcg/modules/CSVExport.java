package dev.elapsed.tcg.modules;
import dev.elapsed.tcg.database.Configurations;
import dev.elapsed.tcg.database.TCGDatabase;
import dev.elapsed.tcg.database.data.TCGGroup;
import dev.elapsed.tcg.database.data.TCGProduct;

import java.io.FileWriter;
import java.util.Map;

public class CSVExport implements TCGScanner {

    @Override
    public void scan() {
        try {
            String filePath = "tcg_products_export.csv";

            try (FileWriter writer = new FileWriter(filePath)) {

                writer.append(Configurations.CSV_HEADER).append("\n");

                for (Map.Entry<Integer, TCGGroup> groupEntry : TCGDatabase.GROUPS.entrySet()) {

                    TCGGroup group = groupEntry.getValue();

                    for (TCGProduct product : TCGDatabase.PRODUCTS.values()) {

                        if (product.getGroupId() != group.getGroupID()) continue;

                        String row = Configurations.ROW_FORMAT
                                .replace("{group_id}", String.valueOf(group.getGroupID()))
                                .replace("{group_name}", group.getName())
                                .replace("{group_abbreviation}", group.getAbbreviation())
                                .replace("{group_supplemental}", String.valueOf(group.isSupplemental()))
                                .replace("{group_published_on}", group.getPublishedOn())
                                .replace("{group_modified_on}", group.getModifiedOn())
                                .replace("{group_category_id}", String.valueOf(product.getCategoryId()))
                                .replace("{product_id}", String.valueOf(product.getProductId()))
                                .replace("{product_name}", product.getName())
                                .replace("{product_clean_name}", product.getCleanName() == null ? "" : product.getCleanName())
                                .replace("{product_image_url}", product.getImageUrl())
                                .replace("{product_presale}", String.valueOf(product.isPresale()))
                                .replace("{product_released_on}", product.getReleasedOn() == null ? "" : product.getReleasedOn())
                                .replace("{product_note}", product.getNote() == null ? "" : product.getNote())
                                .replace("{product_url}", product.getUrl())
                                .replace("{product_modified_on}", product.getModifiedOn())
                                .replace("{product_image_count}", String.valueOf(product.getImageCount()));

                        /*
                         Implement a better way to placeholder the prices
                         Since there are so many subtypes. We assume we can do for all or each. Gives more control
                         */


                        writer.append(row).append("\n");
                    }
                }

                writer.flush();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
