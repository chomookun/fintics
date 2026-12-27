package org.chomookun.fintics.core.asset.client.asset.market;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.hc.client5.http.impl.DefaultHttpRequestRetryStrategy;
import org.apache.poi.ss.usermodel.*;
import org.chomookun.arch4j.core.common.support.RestTemplateBuilder;
import org.chomookun.fintics.core.asset.client.asset.AssetClient;
import org.chomookun.fintics.core.asset.client.asset.AssetClientProperties;
import org.chomookun.fintics.core.asset.model.Asset;
import org.chomookun.fintics.core.common.client.YahooClientSupport;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;

public class GbAssetClient extends AssetClient implements YahooClientSupport {

    private static final String MARKET_GB = "GB";

    private final RestTemplate restTemplate;

    private final ObjectMapper objectMapper;

    /**
     * Constructor
     *
     * @param assetClientProperties asset client properties
     */
    public GbAssetClient(AssetClientProperties assetClientProperties, ObjectMapper objectMapper) {
        super(assetClientProperties);
        this.restTemplate = RestTemplateBuilder.create()
                .httpRequestRetryStrategy(new DefaultHttpRequestRetryStrategy())
                .build();
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean isSupport(Asset asset) {
        return asset.getAssetId().startsWith("GB.");
    }

    @Override
    public List<Asset> getAssets() {
        String url = "https://www.londonstockexchange.com/content/dam/lse/en_us/documents/reports/etf-and-etp-categorisation.xlsx";
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpHeaders.USER_AGENT, "Mozilla/5.0");
        ResponseEntity<byte[]> res = restTemplate.exchange(
                url, HttpMethod.GET, new HttpEntity<>(headers), byte[].class
        );
        byte[] body = res.getBody();
        if (body == null || body.length == 0) {
            throw new IllegalStateException("Downloaded LSE categorisation xlsx file is empty.");
        }

        DataFormatter formatter = new DataFormatter();
        List<Asset> assets = new ArrayList<>();
        try (InputStream is = new ByteArrayInputStream(body);
             Workbook workbook = WorkbookFactory.create(is)) {

            Sheet sheet = workbook.getSheetAt(0);
            Map<String, Integer> headerIndex = new HashMap<>();
            int headerRowIdx = -1;

            for (Row row : sheet) {
                Map<String, Integer> candidate = new HashMap<>();
                for (Cell cell : row) {
                    String title = formatter.formatCellValue(cell).trim();
                    if (!title.isEmpty()) {
                        candidate.put(title, cell.getColumnIndex());
                    }
                }
                if (candidate.containsKey("ISIN Code")
                        && candidate.containsKey("TIDM")
                        && candidate.containsKey("Mifir Identifier")) {
                    headerIndex = candidate;
                    headerRowIdx = row.getRowNum();
                    break;
                }
            }

            if (headerRowIdx < 0) {
                throw new IllegalStateException("Expected LSE categorisation header columns not found.");
            }

            int isinCol = headerIndex.get("ISIN Code");
            int tidmCol = headerIndex.get("TIDM");
            int mifirCol = headerIndex.get("Mifir Identifier");
            int currencyCol = headerIndex.get("Currency");
            int nameCol = headerIndex.get("Instrument Name");
            Integer leveragedCol = headerIndex.get("Leveraged / N/A");

            for (int r = headerRowIdx + 1; r <= sheet.getLastRowNum(); r++) {
                Row row = sheet.getRow(r);
                if (row == null) {
                    continue;
                }

                String isin = formatter.formatCellValue(row.getCell(isinCol)).trim().toUpperCase();
                String tidm = formatter.formatCellValue(row.getCell(tidmCol)).trim().toUpperCase();
                String mifirId = formatter.formatCellValue(row.getCell(mifirCol)).trim().toUpperCase();
                String currencyCode = formatter.formatCellValue(row.getCell(currencyCol)).trim().toUpperCase();
                String name = formatter.formatCellValue(row.getCell(nameCol)).trim();
                if (isin.length() < 2 || tidm.isBlank()) {
                    continue;
                }
                if (!"ETFS".equals(mifirId)) {
                    continue;
                }
                // filter only USD
                if (!"USD".equals(currencyCode)) {
                    continue;
                }
                String assetId = toAssetId(MARKET_GB, tidm);
                Currency currency = Currency.getInstance(currencyCode);
                Asset asset = Asset.builder()
                        .assetId(assetId)
                        .name(name)
                        .market(MARKET_GB)
                        .exchange("LSE")
                        .currency(currency)
                        .type("ETF")
                        .build();
                assets.add(asset);
            }

        } catch (IOException e) {
            throw new IllegalStateException("Failed to parse LSE categorisation xlsx file.", e);
        }
        return assets;
    }

    @Override
    public void populateAsset(Asset asset) {

    }

}
