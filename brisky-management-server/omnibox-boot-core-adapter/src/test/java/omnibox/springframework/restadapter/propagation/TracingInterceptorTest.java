package omnibox.springframework.restadapter.propagation;

import io.micrometer.tracing.CurrentTraceContext;
import io.micrometer.tracing.TraceContext;
import io.micrometer.tracing.Tracer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import static omnibox.springframework.restadapter.propagation.TracingInterceptor.TRACE_ID_DELIMITER;
import static omnibox.springframework.restadapter.propagation.TracingInterceptor.TRACE_PARENT_DELIMITER;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.springframework.test.util.AssertionErrors.assertEquals;

@ExtendWith(MockitoExtension.class)
public class TracingInterceptorTest {
    private static final String TRANSFER_ID_PARAM = "transferId";
    private TracingInterceptor tracingInterceptor;

    @Mock
    private ClientHttpRequestExecution mockClientHttpRequestExecution;

    @Mock
    private Tracer tracer;

    @Mock
    private CurrentTraceContext currentTraceContext;

    @Mock
    private HttpRequest mockHttpRequest;

    @BeforeEach
    public void beforeEach() {
        tracingInterceptor = new TracingInterceptor(tracer);
    }

    @Test
    public void interceptor_addTraceParent_OK() throws IOException {
        //given
        String transferId = "requestTransferId";
        String traceId = UUID.randomUUID().toString();
        String spanId = "currentSpanId";
        byte[] body = null;
        mockTraceContext(transferId, traceId, spanId);
        doReturn(new HttpHeaders()).when(mockHttpRequest).getHeaders();

        //when
        tracingInterceptor.intercept(mockHttpRequest, body, mockClientHttpRequestExecution);

        //then
        ArgumentCaptor<HttpRequest> argumentCapture = ArgumentCaptor.forClass(HttpRequest.class);
        verify(mockClientHttpRequestExecution).execute(argumentCapture.capture(), eq(body));
        assertEquals("Equals result expected!", transferId + TRACE_PARENT_DELIMITER + traceId + TRACE_ID_DELIMITER + spanId,
                Objects.requireNonNull(argumentCapture.getValue().getHeaders().get(TRANSFER_ID_PARAM)).get(0));
    }

    @Test
    public void interceptor_addTraceParentWithEmptyTransferId_OK() throws IOException {
        //given
        String traceId = UUID.randomUUID().toString();
        String spanId = "currentSpanId";
        byte[] body = null;
        mockTraceContext(null, traceId, spanId);
        doReturn(new HttpHeaders()).when(mockHttpRequest).getHeaders();

        //when
        tracingInterceptor.intercept(mockHttpRequest, body, mockClientHttpRequestExecution);

        //then
        ArgumentCaptor<HttpRequest> argumentCapture = ArgumentCaptor.forClass(HttpRequest.class);
        verify(mockClientHttpRequestExecution).execute(argumentCapture.capture(), eq(body));
        assertEquals("Equals result expected!", traceId + TRACE_ID_DELIMITER + spanId,
                Objects.requireNonNull(argumentCapture.getValue().getHeaders().get(TRANSFER_ID_PARAM)).get(0));
    }

    private void mockTraceContext(String transferId, String traceId, String spanId) {
        Map<String, String> baggage = new HashMap<>();
        baggage.put(TRANSFER_ID_PARAM, transferId);
        doReturn(baggage).when(tracer).getAllBaggage();

        TraceContext context = new TraceContext() {
            @Override
            public String traceId() {
                return traceId;
            }

            @Override
            public String parentId() {
                return null;
            }

            @Override
            public String spanId() {
                return spanId;
            }

            @Override
            public Boolean sampled() {
                return null;
            }
        };
        doReturn(currentTraceContext).when(tracer).currentTraceContext();
        doReturn(context).when(currentTraceContext).context();
    }
}
