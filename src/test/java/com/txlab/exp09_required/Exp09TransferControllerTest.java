package com.txlab.exp09_required;

import static org.assertj.core.api.Assertions.assertThat;

import com.txlab.LabIntegrationTest;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.web.client.RestClient;

/** Experiment 09 over real HTTP: controller -> TransferService proxy -> debit/credit proxies. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class Exp09TransferControllerTest extends LabIntegrationTest {

    @Value("${local.server.port}")
    int port;

    @Test
    void transferOverHttp() {
        Long alice = createAccount("alice", "100.00");
        Long bob = createAccount("bob", "0.00");

        String body = RestClient.create("http://localhost:" + port).post()
                .uri("/api/transfers?from={f}&to={t}&amount=25", alice, bob)
                .retrieve().body(String.class);

        System.out.println("response: " + body);
        assertThat(body).contains("TransferService.transfer");
        assertThat(balanceOf(alice)).isEqualByComparingTo("75.00");
        assertThat(balanceOf(bob)).isEqualByComparingTo("25.00");
    }
}
