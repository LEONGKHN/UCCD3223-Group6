package com.example.group6.network;

import com.google.gson.annotations.SerializedName;

public class TipResponse {
    @SerializedName("slip")
    private Slip slip;

    public Slip getSlip() {
        return slip;
    }

    public void setSlip(Slip slip) {
        this.slip = slip;
    }

    public static class Slip {
        @SerializedName("advice")
        private String advice;

        public String getAdvice() {
            return advice;
        }

        public void setAdvice(String advice) {
            this.advice = advice;
        }
    }
}
