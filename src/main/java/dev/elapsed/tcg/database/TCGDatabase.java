package dev.elapsed.tcg.database;


import dev.elapsed.tcg.TCGConvert;
import dev.elapsed.tcg.database.data.TCGGroup;
import dev.elapsed.tcg.database.data.TCGProduct;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TCGDatabase {

    private static transient TCGDatabase instance = new TCGDatabase();

    public static int SCAN_COUNT = 0;
    public static boolean MANIFEST_HASH_CHANGE = true;
    public static boolean TIMESTAMP_ALLOWANCE = true;
    public static String LAST_SCAN = "";
    public static Map<Integer, TCGGroup> GROUPS = new HashMap<>();
    public static Map<Integer, TCGProduct> PRODUCTS = new ConcurrentHashMap<>();

    public static void save() {
        TCGConvert.getInstance().getPersist().save(instance, "tcg-database");
    }

    public static void load() {
        TCGConvert.getInstance().getPersist().loadOrSaveDefault(instance, TCGDatabase.class, "tcg-database");
    }

}
