package com.example.group10.util;

public interface ResultCallback<T> {
    void onSuccess(T result);
    void onFailure(String errorMessage);
}
