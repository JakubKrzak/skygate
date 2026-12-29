package com.bush.skygate;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest(properties = {
        "app.document-number-encryption.current-version=000",
        "app.document-number-encryption.keys.000=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=",
        "app.document-number-hash.key=AQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQEBAQE="
})
@Import(TestcontainersConfiguration.class)
class SkygateApplicationTests {

    @Test
    void contextLoads() {
    }

}
