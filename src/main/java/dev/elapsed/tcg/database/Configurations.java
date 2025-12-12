package dev.elapsed.tcg.database;
import dev.elapsed.tcg.TCGConvert;

public class Configurations {

    private static transient Configurations instance = new Configurations();

    public static boolean FORCE_SCAN = true;

    public static boolean CACHE_GROUP_QUERY = true;
    public static boolean CACHE_PRODUCT_QUERY = true;
    public static String CSV_HEADER = "Group ID,Group Name,Category ID,Product ID,Product Name";
    public static String ROW_FORMAT = "{group_id},{group_name},{group_category_id},{product_id},{product_name}";

    public static void save() {
        TCGConvert.getInstance().getPersist().save(instance, "config");
    }

    public static void load() {
        TCGConvert.getInstance().getPersist().loadOrSaveDefault(instance, Configurations.class, "config");
    }


}
