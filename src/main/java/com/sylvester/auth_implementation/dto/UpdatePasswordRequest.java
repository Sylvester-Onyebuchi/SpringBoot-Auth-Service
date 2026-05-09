package com.sylvester.auth_implementation.dto;

public record UpdatePasswordRequest(String token, String password) {

}
