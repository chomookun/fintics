package org.chomookun.fintics.core.asset.client.asset.market;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.chomookun.arch4j.core.common.test.CoreTestSupport;
import org.chomookun.fintics.core.FinticsCoreConfiguration;
import org.chomookun.fintics.core.asset.client.asset.AssetClientProperties;
import org.chomookun.fintics.core.asset.model.Asset;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes= FinticsCoreConfiguration.class)
@RequiredArgsConstructor
@Slf4j
class GBAssetClientTest extends CoreTestSupport {

    private final AssetClientProperties assetClientProperties;

    private final ObjectMapper objectMapper;

    /**
     * Creates us asset client
     * @return us asset client
     */
    GbAssetClient createGbAssetClient() {
        return new GbAssetClient(assetClientProperties, objectMapper);
    }

    @Test
    @Tag("manual")
    void getAssets() {
        List<Asset> assets = createGbAssetClient().getAssets();
        log.info("assets: {}", assets);
    }

}