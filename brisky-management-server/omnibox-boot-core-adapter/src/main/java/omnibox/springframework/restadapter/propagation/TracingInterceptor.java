package omnibox.springframework.restadapter.propagation;

import io.micrometer.tracing.TraceContext;
import io.micrometer.tracing.Tracer;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import omnibox.springframework.restadapter.InternalServiceClientHttpRequestInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class TracingInterceptor implements InternalServiceClientHttpRequestInterceptor {
    public static final String TRACE_PARENT_DELIMITER = ":";
    public static final String TRACE_ID_DELIMITER = "-";

    private final Tracer tracer;

    @Value("${rest-template.header.transfer-id-param}")
    private String transferIdParam;

    @Override
    public @NonNull ClientHttpResponse intercept(HttpRequest request, byte @NonNull [] body, ClientHttpRequestExecution execution) throws IOException {
        HttpHeaders requestHeaders = request.getHeaders();

        requestHeaders.add(transferIdParam, buildTraceParent());
        return execution.execute(request, body);
    }

    private String buildTraceParent() {
        StringBuilder traceParent =
                new StringBuilder(Optional.ofNullable(tracer.getAllBaggage().get(transferIdParam)).orElse(""));

        if (!traceParent.isEmpty()) {
            traceParent.append(TRACE_PARENT_DELIMITER);
        }

        TraceContext context = tracer.currentTraceContext().context();
        return traceParent.append(context != null ? context.traceId() : "")
                .append(TRACE_ID_DELIMITER)
                .append(context != null ? context.spanId() : "")
                .toString();
    }
}