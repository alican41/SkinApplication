package com.alicandogru.skinapplication;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Headers;
import retrofit2.http.POST;

public interface ApiInterface {

    @Headers("Content-type: application/json")
    @POST("/predictbnmal")
    Call<Model> getModelInformation(@Body SendPost sendPost);

    @Headers("Content-type: application/json")
    @POST("/predictnvmel")
    Call<Model> getModelInformationTwo(@Body SendPost sendPost);


}
