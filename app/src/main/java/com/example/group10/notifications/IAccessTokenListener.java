package com.example.group10.notifications;

public interface IAccessTokenListener {

    void onAccessTokenReceived(String token);
    void onAccessTokenError(Exception exception);
}
