package core;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.converter.jackson.JacksonConverterFactory;
import utils.ConfigReader;
import utils.OAuthorization;

import java.io.IOException;

public class BaseTestClass {
    private BoardApi createBoardApi(final OkHttpClient client) {
        return new Retrofit.Builder()
                .baseUrl(ConfigReader.getValue("baseUri"))
                .client(client)
                .addConverterFactory(JacksonConverterFactory.create())
                .build()
                .create(BoardApi.class);
    }

    public BoardApi getUnauthenticatedApi() {
        return createBoardApi(new OkHttpClient());
    }

    private Response addAuthorizationHeader(final Interceptor.Chain chain) throws IOException {
        final Request request = chain.request().newBuilder()
                .header("Authorization", OAuthorization.getAuthorizationHeaderValue())
                .build();
        return chain.proceed(request);
    }

    public BoardApi getAuthenticatedApi() {
        final OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(this::addAuthorizationHeader)
                .build();
        return createBoardApi(client);
    }

    public <T> retrofit2.Response<T> executeRequest(final Call<T> call) {
        try {
            return call.execute();
        } catch (IOException e) {
            throw new RuntimeException("Request failed: " + call.request(), e);
        }
    }
}
