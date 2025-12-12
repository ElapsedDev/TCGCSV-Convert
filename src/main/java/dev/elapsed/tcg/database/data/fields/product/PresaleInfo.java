package dev.elapsed.tcg.database.data.fields.product;

public record PresaleInfo(
    boolean isPresale,
    String releasedOn,
    String note
) {}
