package de.stuff.nftgenerator.service.utils;

import lombok.extern.slf4j.Slf4j;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
public class LoggingOkHttpInterceptor implements Interceptor {

    @Value("${debug:false}")
    private boolean enableDebug;

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();

        long t1 = System.nanoTime();
        if (enableDebug) {
            log.debug("^ OkHttp: {}", String.format("Sending request %s on %s%n%s",
                    request.url(), chain.connection(), request.headers(), request.body()));
        }
        Response response = chain.proceed(request);
        long t2 = System.nanoTime();
        if (enableDebug) {
            log.debug("^ OkHttp: {}", String.format("Received response for %s in %.1fms%n%s",
                    response.request().url(), (t2 - t1) / 1e6d, response.headers(), request.body()));
        }

        return response;
    }
}
