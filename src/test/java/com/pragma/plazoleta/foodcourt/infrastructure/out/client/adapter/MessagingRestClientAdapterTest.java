package com.pragma.plazoleta.foodcourt.infrastructure.out.client.adapter;

import com.pragma.plazoleta.foodcourt.infrastructure.exception.MessagingServiceUnavailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withNoContent;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;

class MessagingRestClientAdapterTest {

    private static final String BASE_URL = "http://messaging";

    private MockRestServiceServer server;
    private MessagingRestClientAdapter adapter;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE_URL);
        server = MockRestServiceServer.bindTo(builder).build();
        adapter = new MessagingRestClientAdapter(builder.build());
    }

    @Test
    void sendSms_postsPhoneAndMessage() {
        server.expect(requestTo(BASE_URL + "/api/v1/sms"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.phoneNumber").value("+573005698325"))
                .andExpect(jsonPath("$.message").value("Tu pin es 482913"))
                .andRespond(withNoContent());

        assertDoesNotThrow(() -> adapter.sendSms("+573005698325", "Tu pin es 482913"));
        server.verify();
    }

    @Test
    void sendSms_whenMessagingFails_throwsServiceUnavailable() {
        server.expect(requestTo(BASE_URL + "/api/v1/sms")).andRespond(withServerError());

        assertThrows(MessagingServiceUnavailableException.class,
                () -> adapter.sendSms("+573005698325", "Tu pin es 482913"));
    }
}
