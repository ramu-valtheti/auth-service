package org.amro.gift.auth.constants;

public class Constants {

    private Constants() {
    }

    public static final String INVALID_USERNAME = "Invalid username";
    public static final String INVALID_PASSWORD = "Invalid password";
    public static final String USER_ALREADY_EXISTS = "User already exists";
    public static final String EMAIL_ALREADY_EXISTS = "Email already exists";
    public static final String JWT_TOKEN_TYPE = "Bearer";
    public static final String JWT_USER_ID_NOT_FOUND = "User ID not found in JWT";
    public static final String ACCESS_DENIED = "Access denied. You do not have permission to access this resource";
    public static final String USER_NAME = "username";
    public static final String ROLE = "role";
    public static final String ID_NOT_FOUND = "User not found with ID :";
    public static final String LAST_ADMIN = "Cannot Update the last ADMIN";
    public static final String AUTH_REGISTER = "/api/auth/register";
    public static final String AUTH_LOGIN = "/api/auth/login";
    public static final String ROLE_PREFIX = "ROLE_";
    public static final String VALID_BOOTSTRAP_ADMIN = "Valid bootstrap admin credentials required";
    public static final String BOOTSTRAP_ADMIN_CONFLICT = "Bootstrap username belongs to a non-admin";
    public static final String BOOTSTRAP_EMAIL_CONFLICT = "Bootstrap email already exists";
    public static final String API_ENDPOINT_NOT_FOUND = "API endpoint not found for request : ";
    public static final String AUTH_REGISTER_INVALID_PATH = "/api/auth/register/*";
    public static final String AUTH_LOGIN_INVALID_PATH = "/api/auth/login/*";

}

