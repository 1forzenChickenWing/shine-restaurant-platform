package com.sky.handler.exception;

import com.sky.constant.MessageConstant;

public class DeletionNotAllowedException extends Exception{
    public DeletionNotAllowedException(String message){
        super(message);
    }
}
