package de.stuff.nftgenerator.service.cloudclient;

import lombok.RequiredArgsConstructor;
import okhttp3.*;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;

import static java.util.Objects.nonNull;
import static org.apache.commons.lang3.StringUtils.isBlank;

/**
 * HTTP client for using within OAuthClient
 */
@Component
@RequiredArgsConstructor
public class HttpRestClient {

    private final OkHttpClient okHttpClient;

    public Response postRequest(String url, RequestBody body, Map<String, String> requestHeader) throws IOException {
        Request.Builder req = new Request.Builder()
                .url(url)
                .post(body);
        if (nonNull(requestHeader)) {
            for (Map.Entry<String, String> entry : requestHeader.entrySet()) {
                req.addHeader(entry.getKey(), entry.getValue());
            }
        }
        return okHttpClient.newCall(req.build()).execute();
    }

    public Response getRequest(String url, Map<String, String> requestHeader, Map<String, String> params) throws IOException {
        if (isBlank(url)) {
            return null;
        }
        HttpUrl.Builder httpBuilder = Objects.requireNonNull(HttpUrl.parse(url)).newBuilder();
        if (params != null) {
            for (Map.Entry<String, String> param : params.entrySet()) {
                httpBuilder.addQueryParameter(param.getKey(), param.getValue());
            }
        }
        Request.Builder req = new Request.Builder()
                .url(httpBuilder.build())
                .get();
        if (nonNull(requestHeader)) {
            for (Map.Entry<String, String> entry : requestHeader.entrySet()) {
                req.addHeader(entry.getKey(), entry.getValue());
            }
        }
        return okHttpClient.newCall(req.build()).execute();
    }
}
