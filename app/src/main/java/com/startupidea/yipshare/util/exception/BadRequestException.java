package com.startupidea.yipshare.util.exception;

import androidx.annotation.StringRes;

public class BadRequestException extends AppException {

    public BadRequestException(String message, @StringRes int messageRes) {
        super(message, messageRes);
    }
}
