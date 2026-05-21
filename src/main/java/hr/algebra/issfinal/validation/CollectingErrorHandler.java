package hr.algebra.issfinal.validation;

import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import java.util.List;

public class CollectingErrorHandler implements ErrorHandler {

    private final List<String> errors;

    public CollectingErrorHandler(List<String> errors) {
        this.errors = errors;
    }

    @Override
    public void warning(SAXParseException exception) {
        errors.add(messageOrFallback(exception, "XML warning"));
    }

    @Override
    public void error(SAXParseException exception) {
        errors.add(messageOrFallback(exception, "XML validation error"));
    }

    @Override
    public void fatalError(SAXParseException exception) throws SAXException {
        errors.add(messageOrFallback(exception, "XML fatal validation error"));
        throw exception;
    }

    private static String messageOrFallback(SAXParseException exception, String fallback) {
        String message = exception.getMessage();
        return message == null || message.isBlank() ? fallback : message;
    }
}