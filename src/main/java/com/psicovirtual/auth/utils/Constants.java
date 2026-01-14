package com.psicovirtual.auth.utils;

public class Constants {

    private Constants(){}

    //ENDPOINTS
    public static final String [] SWAGGER_ENDPOINTS = {"swagger-ui/**","swagger-resources/**", "v3/api-docs/**", "/webjars/**", "api-docs/**"};
    public static final String [] LOGIN_ENDPOINTS = {"/auth/**"};
    public static final String [] H2_ENDPOINTS = {"/h2-console/**"};
    public static final String[] ACTUATOR_ENDPOINTS = {"/actuator/health", "/actuator/info", "/actuator/metrics", "/actuator/prometheus"};
    public static final String[] USER_ENDPOINTS = {"/users"};

    //ENVIRONMENT
    public static final String LOCAL_ENV = "local";
    public static final String TEST_ENV = "test";

    //HTTP HEADERS
    public static final String BEARER = "Bearer";
    //SPRING ROLES
    public static final String ROLE_PREFIX = "ROLE_";
    //CHARACTERS USED
    public static final String AT = "@";
    //JWT
    public static final String AUTHORITIES = "authorities";
    public static final String USER_ID = "userId";
    //MESSAGE FOR CUSTOM ERRORS
    public static final String INVALID_LOGIN_MSG = "Denied request. Please verify your user and password.";
    public static final String FORBIDDEN_MSG = "You don't have the enough privileges to access to this resource.";
    //INTERNAL USE
    public final static String DOUBLE_QUOTE = "\"";

}
