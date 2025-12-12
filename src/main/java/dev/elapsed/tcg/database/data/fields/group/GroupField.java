package dev.elapsed.tcg.database.data.fields.group;

public record GroupField (

        int groupId,
        int categoryId,
        String name,
        String abbreviation,
        boolean isSupplemental,
        String publishedOn,
        String modifiedOn

) {}
