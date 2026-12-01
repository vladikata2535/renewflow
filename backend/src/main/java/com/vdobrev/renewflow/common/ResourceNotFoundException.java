package com.vdobrev.renewflow.common;

public class ResourceNotFoundException extends BusinessException {

    public ResourceNotFoundException(String resource, Object id) {
        super(ErrorCode.NOT_FOUND, resource + " " + id + " was not found");
    }
}
