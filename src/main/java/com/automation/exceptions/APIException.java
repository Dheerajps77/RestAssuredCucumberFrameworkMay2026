package com.automation.exceptions;

public class APIException extends RuntimeException {

    private final int statusCode;
    private final String responseBody;

    /**
     * Constructor with message.
     *
     * @param message Exception message
     */
    public APIException(String message) {
        super(message);
        this.statusCode = 0;
        this.responseBody = null;
    }

    /**
     * Constructor with message and cause.
     *
     * @param message Exception message
     * @param cause Root cause exception
     */
    public APIException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = 0;
        this.responseBody = null;
    }

    /**
     * Constructor with status code and response body.
     *
     * @param statusCode HTTP status code
     * @param responseBody Response body content
     */
    public APIException(int statusCode, String responseBody) {
        super(String.format("API Error - Status Code: %d", statusCode));
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    /**
     * Constructor with message, status code, and response body.
     *
     * @param message Exception message
     * @param statusCode HTTP status code
     * @param responseBody Response body content
     */
    public APIException(String message, int statusCode, String responseBody) {
        super(message);
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    /**
     * Gets HTTP status code.
     *
     * @return Status code
     */
    public int getStatusCode() {
        return statusCode;
    }

    /**
     * Gets response body.
     *
     * @return Response body
     */
    public String getResponseBody() {
        return responseBody;
    }

    @Override
    public String toString() {
        return "APIException{" +
                "statusCode=" + statusCode +
                ", message='" + getMessage() + '\'' +
                ", responseBody='" + responseBody + '\'' +
                '}';
    }
}