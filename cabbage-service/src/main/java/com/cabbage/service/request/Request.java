package com.cabbage.service.request;


import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "统一API请求结构")
public class Request<T> {

    private AccessKey accessKey;

    @Valid
    private T data;

}

record AccessKey(String ak, String sk) {
}



