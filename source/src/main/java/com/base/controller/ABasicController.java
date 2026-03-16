package com.base.controller;

import com.base.dto.ApiResponse;

public class ABasicController {
    public <T> ApiResponse<T> makeSuccessResponse(String message) {
        return makeResponse(true, null, message, null);
    }

    public <T> ApiResponse<T> makeSuccessResponse(T data, String message){
        ApiResponse<T> apiMessageDto = new ApiResponse<>();
        apiMessageDto.setData(data);
        apiMessageDto.setMessage(message);
        return apiMessageDto;
    }

    public <T> ApiResponse<T> makeResponse(Boolean result, T data, String message, String code) {
        ApiResponse<T> apiMessageDto = new ApiResponse<>();
        apiMessageDto.setResult(result);
        apiMessageDto.setData(data);
        apiMessageDto.setMessage(message);
        apiMessageDto.setCode(code);
        return apiMessageDto;
    }
}
