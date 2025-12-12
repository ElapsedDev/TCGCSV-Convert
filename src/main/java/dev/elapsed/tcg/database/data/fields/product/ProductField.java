package dev.elapsed.tcg.database.data.fields.product;

import java.util.List;

public record ProductField(
    int productId,
    String name,
    String cleanName,
    String imageUrl,
    int categoryId,
    int groupId,
    String url,
    String modifiedOn,
    int imageCount,
    PresaleInfo presaleInfo,
    List<CardExtendedInfo> extendedData
) {}

