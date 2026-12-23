package studio.java.api.maven.exception;

public class MavenException extends RuntimeException {
    public MavenException(String message) {
        super(message);
    }

    public MavenException(String message, Throwable cause) {
        super(message, cause);
    }

    public MavenException() {
        super();
    }

    public MavenException(Throwable cause) {
        super(cause);
    }
}
