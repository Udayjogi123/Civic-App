package com.ws.e_samadhan;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface ApiService {
    @POST("api/issues")
    Call<Void> submitIssue(@Body Issue issue);
}
