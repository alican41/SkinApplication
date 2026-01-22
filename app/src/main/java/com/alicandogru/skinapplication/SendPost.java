package com.alicandogru.skinapplication;

import com.google.gson.annotations.SerializedName;

public class SendPost {

    @SerializedName("image_url")
    String image;

    public SendPost(String image) {
        this.image = image;
    }
}
