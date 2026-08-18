package br.vcsaude.oncoia.core.shared.domain;

import org.springframework.http.HttpStatus;

public class DomainException extends RuntimeException {

    private final HttpStatus status;
    private final String code;

    public DomainException(HttpStatus status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public HttpStatus status() {
        return status;
    }

    public String code() {
        return code;
    }

    public static DomainException notFound(String message) {
        return new DomainException(HttpStatus.NOT_FOUND, "not-found", message);
    }

    public static DomainException forbidden(String message) {
        return new DomainException(HttpStatus.FORBIDDEN, "forbidden", message);
    }

    public static DomainException conflict(String message) {
        return new DomainException(HttpStatus.CONFLICT, "conflict", message);
    }

    public static DomainException unprocessable(String code, String message) {
        return new DomainException(HttpStatus.UNPROCESSABLE_ENTITY, code, message);
    }

    public static DomainException badRequest(String code, String message) {
        return new DomainException(HttpStatus.BAD_REQUEST, code, message);
    }

    public static DomainException tooManyRequests(String message) {
        return new DomainException(HttpStatus.TOO_MANY_REQUESTS, "rate-limit", message);
    }
}
