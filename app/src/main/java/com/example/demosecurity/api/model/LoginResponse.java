package com.example.demosecurity.api.model;

public class LoginResponse {
    private boolean success;
    private String message;
    private Data data;

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Data getData() {
        return data;
    }

    public void setData(Data data) {
        this.data = data;
    }

    public static class Data {
        private String accessToken;
        private String refreshToken;
        private int accessTokenExpiresIn;
        private String accessTokenExpiresAtUtc;
        private int refreshTokenExpiresIn;
        private String refreshTokenExpiresAtUtc;

        public String getAccessToken() {
            return accessToken;
        }

        public void setAccessToken(String accessToken) {
            this.accessToken = accessToken;
        }

        public String getRefreshToken() {
            return refreshToken;
        }

        public void setRefreshToken(String refreshToken) {
            this.refreshToken = refreshToken;
        }

        public int getAccessTokenExpiresIn() {
            return accessTokenExpiresIn;
        }

        public void setAccessTokenExpiresIn(int accessTokenExpiresIn) {
            this.accessTokenExpiresIn = accessTokenExpiresIn;
        }

        public String getAccessTokenExpiresAtUtc() {
            return accessTokenExpiresAtUtc;
        }

        public void setAccessTokenExpiresAtUtc(String accessTokenExpiresAtUtc) {
            this.accessTokenExpiresAtUtc = accessTokenExpiresAtUtc;
        }

        public int getRefreshTokenExpiresIn() {
            return refreshTokenExpiresIn;
        }

        public void setRefreshTokenExpiresIn(int refreshTokenExpiresIn) {
            this.refreshTokenExpiresIn = refreshTokenExpiresIn;
        }

        public String getRefreshTokenExpiresAtUtc() {
            return refreshTokenExpiresAtUtc;
        }

        public void setRefreshTokenExpiresAtUtc(String refreshTokenExpiresAtUtc) {
            this.refreshTokenExpiresAtUtc = refreshTokenExpiresAtUtc;
        }
    }
}
