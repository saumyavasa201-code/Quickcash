package com.example.group10.util;

import com.example.group10.models.User;

public interface ResultCallback<T> {
    void onSuccess(T result);
    void onFailure(String errorMessage);
}
