package dev.elapsed.tcg.database.data.fields.price;

public record PriceField (
        int productId,
        double lowPrice,
        double midPrice,
        double highPrice,
        double marketPrice,
        double directLowPrice,
        String subTypeName
) {}
