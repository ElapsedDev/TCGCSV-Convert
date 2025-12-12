package dev.elapsed.tcg;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.elapsed.tcg.database.Configurations;
import dev.elapsed.tcg.database.TCGDatabase;
import dev.elapsed.tcg.database.serializer.Persist;
import dev.elapsed.tcg.modules.*;
import lombok.Getter;
import lombok.Setter;

import java.net.http.HttpClient;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class TCGConvert {

    @Getter
    private static TCGConvert instance;

    @Getter
    private Persist persist;
    @Getter
    private HttpClient client;
    @Getter
    private ObjectMapper mapper;

    private Map<Class<?>, TCGScanner> scanners;

    @Getter @Setter
    private boolean scanUpdateChange = false;
    private int scanCount = 0;

    public static void main(String[] args) {
        new TCGConvert();
    }

    /**
     * Make a better query system involving bucket overflow system (forgot what its called)
     *
     * Create a better cache system with using the manifest endpoint so we dont spam the API for no reason.
     *
     * Create a better price placeholder system. Where the client has more control
     */

    public TCGConvert() {
        instance = this;

        // Must be run in this order
        initialize();
        registerModules();
        scan();

        Logger.getLogger("TCGConvert").log(Level.INFO, "Finished Scanning " + this.scanCount + " URL Queries");
    }

    public void incrementScanCount() {
        this.scanCount++;
    }

    private void registerModules() {

        this.scanners = new HashMap<>();
        this.scanners.put(TimeStampScan.class, new TimeStampScan());
        this.scanners.put(GroupScan.class, new GroupScan());
        this.scanners.put(ProductScan.class, new ProductScan());
        this.scanners.put(PriceScan.class, new PriceScan());
        this.scanners.put(CSVExport.class, new CSVExport());
    }

    public void scan() {

        long start = System.currentTimeMillis();

        // Must be in order
        this.scanners.get(TimeStampScan.class).scan();

        if (!this.scanUpdateChange && !Configurations.FORCE_SCAN) {
            Logger.getLogger("TCGConvert").log(Level.INFO, "Skipping Scan as Update Change has not changed");
            return;
        }

        TCGDatabase.LAST_SCAN = OffsetDateTime.now(ZoneOffset.UTC).toString();

        this.scanners.get(GroupScan.class).scan();
        this.scanners.get(ProductScan.class).scan();
        this.scanners.get(PriceScan.class).scan();

        this.scanners.get(CSVExport.class).scan();

        long end = System.currentTimeMillis();
        Logger.getLogger("TCGConvert").log(Level.INFO, "Finished Scanning in " + (end - start) + "ms");

        TCGDatabase.save();
    }

    private void initialize() {
        persist = new Persist();

        TCGDatabase.load();
        Configurations.load();

        this.client = HttpClient.newHttpClient();
        this.mapper = new ObjectMapper();
    }

}
