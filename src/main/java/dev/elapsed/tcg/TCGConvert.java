package dev.elapsed.tcg;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.elapsed.tcg.database.Configurations;
import dev.elapsed.tcg.database.TCGDatabase;
import dev.elapsed.tcg.database.serializer.Persist;
import dev.elapsed.tcg.modules.*;
import lombok.Getter;
import lombok.extern.java.Log;

import java.net.http.HttpClient;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.EnumMap;
import java.util.logging.Level;
import java.util.logging.Logger;

public class TCGConvert {

    private static volatile TCGConvert instance;

    @Getter
    private Persist persist;
    @Getter
    private HttpClient client;
    @Getter
    private ObjectMapper mapper;

    private EnumMap<ScannerType, TCGScanner> scanners;

    public static void main(String[] args) {
        TCGConvert.getInstance().initialize();
    }

    /**
     * Add a token bucket system for rate limiting.
     *
     * Create a manifest hash comparison system to avoid unnecessary scans.
     *
     * Create a better price placeholder system. Where the client has more control for CSV output.
     */

    public static TCGConvert getInstance() {
        if (instance == null) {
            synchronized (TCGConvert.class) {
                if (instance == null) {
                    instance = new TCGConvert();
                }
            }
        }
        return instance;
    }

    private void registerModules() {

        this.scanners = new EnumMap<>(ScannerType.class);
        this.scanners.put(ScannerType.TIMESTAMP_SCAN, new TimeStampScan());
        this.scanners.put(ScannerType.GROUP_SCAN, new GroupScan());
        this.scanners.put(ScannerType.PRODUCT_SCAN, new ProductScan());
        this.scanners.put(ScannerType.PRICE_SCAN, new PriceScan());
        this.scanners.put(ScannerType.CSV_EXPORT, new CSVExport());
    }

    public void scan() {

        long start = System.currentTimeMillis();

        // Must be in order
        this.scanners.get(ScannerType.TIMESTAMP_SCAN).scan();

        if (!TCGDatabase.TIMESTAMP_ALLOWANCE && !Configurations.FORCE_SCAN) {
            Logger.getLogger("TCGConvert").log(Level.INFO, "Skipping Scan as Update Change has not changed");
            return;
        }

        if (TCGDatabase.MANIFEST_HASH_CHANGE || Configurations.FORCE_SCAN) {
            this.scanners.get(ScannerType.GROUP_SCAN).scan();
            this.scanners.get(ScannerType.PRODUCT_SCAN).scan();
            Logger.getLogger("TCGConvert").log(Level.INFO, "Manifest Hash Change Detected, Re-Scanning Groups and Products");
        }

        this.scanners.get(ScannerType.PRICE_SCAN).scan();
        this.scanners.get(ScannerType.CSV_EXPORT).scan();

        long end = System.currentTimeMillis();
        Logger.getLogger("TCGConvert").log(Level.INFO, "Finished Scanning in " + (end - start) + "ms");

        TCGDatabase.LAST_SCAN = OffsetDateTime.now(ZoneOffset.UTC).toString();
        TCGDatabase.MANIFEST_HASH_CHANGE = false;
        TCGDatabase.save();
    }

    private void initialize() {
        persist = new Persist();

        TCGDatabase.load();
        Configurations.load();

        if (Configurations.USER_AGENT.equals("REPLACE_WITH_YOUR_USER_AGENT")) {
            Logger.getLogger("TCGConvert").log(Level.INFO, "You must replace User-Agent in config.json to continue");
            System.exit(0);
            return;
        }

        this.client = HttpClient.newHttpClient();
        this.mapper = new ObjectMapper();

        registerModules();
        scan();

        Logger.getLogger("TCGConvert").log(Level.INFO, "Finished Scanning " + TCGDatabase.SCAN_COUNT + " URL Queries");
    }

}
