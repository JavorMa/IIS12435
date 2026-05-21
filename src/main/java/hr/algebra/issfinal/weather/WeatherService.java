package hr.algebra.issfinal.weather;

import org.springframework.stereotype.Service;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class WeatherService {

    private static final String SOURCE_URL = "https://vrijeme.hr/hrvatska_n.xml";

    public List<WeatherLocation> searchTemperature(String cityQuery) {
        List<WeatherLocation> results = new ArrayList<>();

        String normalizedQuery = cityQuery == null ? "" : cityQuery.toLowerCase(Locale.ROOT).trim();
        try {
            Document document = readDocument();
            NodeList cities = document.getElementsByTagName("Grad");

            for (int index = 0; index < cities.getLength(); index++) {
                Node node = cities.item(index);
                if (!(node instanceof Element cityElement)) {
                    continue;
                }

                toWeatherLocation(cityElement, normalizedQuery).ifPresent(results::add);
            }
            return results;
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to read DHMZ weather feed: " + messageOrFallback(exception, "Weather lookup failed"), exception);
        }
    }

    private Document readDocument() {
        try {
            URL url = URI.create(SOURCE_URL).toURL();
            try (var inputStream = url.openStream()) {
                DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
                factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
                factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
                factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
                factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
                factory.setXIncludeAware(false);
                factory.setExpandEntityReferences(false);
                factory.setNamespaceAware(false);
                return factory.newDocumentBuilder().parse(inputStream);
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to read DHMZ weather feed: " + messageOrFallback(exception, "Weather feed parsing failed"), exception);
        }
    }

    private Optional<WeatherLocation> toWeatherLocation(Element cityElement, String normalizedQuery) {
        String cityName = normalizeText(childText(cityElement, "GradIme").orElse(null)).orElse(null);
        if (cityName == null || !cityName.toLowerCase(Locale.ROOT).contains(normalizedQuery)) {
            return Optional.empty();
        }

        String temperatureText = childText(cityElement, "Temp").orElse(null);
        if (temperatureText == null || temperatureText.isBlank()) {
            return Optional.empty();
        }

        double temperature = Double.parseDouble(temperatureText.trim());
        String description = normalizeText(childText(cityElement, "Vrijeme").orElse(null)).orElse("");
        return Optional.of(new WeatherLocation(cityName.trim(), temperature, description.trim()));
    }

    private Optional<String> childText(Element element, String childName) {
        NodeList children = element.getElementsByTagName(childName);
        if (children.getLength() == 0) {
            return Optional.empty();
        }

        Node child = children.item(0);
        return Optional.ofNullable(child)
                .map(Node::getTextContent)
                .map(String::trim)
                .filter(value -> !value.isBlank());
    }

    private Optional<String> normalizeText(String value) {
        if (value == null) {
            return Optional.empty();
        }

        String normalized = value;
        if (value.contains("Å") || value.contains("Ã") || value.contains("Ä") || value.contains("Æ")) {
            normalized = new String(value.getBytes(StandardCharsets.ISO_8859_1), StandardCharsets.UTF_8);
        }

        return Optional.of(normalized.trim()).filter(text -> !text.isBlank());
    }

    private static String messageOrFallback(Exception exception, String fallback) {
        String message = exception.getMessage();
        return message == null || message.isBlank() ? fallback : message;
    }
}