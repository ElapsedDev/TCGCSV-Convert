package dev.elapsed.tcg.modules;

import dev.elapsed.tcg.TCGConvert;
import dev.elapsed.tcg.database.Configurations;
import dev.elapsed.tcg.database.TCGDatabase;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public class TimeStampScan implements TCGScanner {

    @Override
    public void scan() {
        try {
            String URL = "https://tcgcsv.com/last-updated.txt";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(URL))
                    .header("Accept", "application/json")
                    .header("User-Agent", "TCGConvert/1.0 (+https://tcgconvert)")
                    .GET()
                    .build();

            HttpResponse<String> response = TCGConvert.getInstance().getClient().send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            String lastUpdated = response.body();

            if (lastUpdated.length() == 24) {
                lastUpdated = lastUpdated.substring(0, 22) + ":" + lastUpdated.substring(22);
            }

            OffsetDateTime lastUpdatedTime = OffsetDateTime.parse(lastUpdated, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);

            TCGDatabase.TIMESTAMP_ALLOWANCE = now.isAfter(lastUpdatedTime);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
