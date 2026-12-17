package dk.ek.delivery.rest.common;

import org.springframework.web.util.HtmlUtils;

// XSS protection: text from clients is HTML-escaped before it is stored.
// "<script>" becomes "&lt;script&gt;", so a browser will never run it.
public class Sanitizer {

    // "UTF-8" = only escape the characters that matter in HTML (< > & " ').
    // Without it, Spring also escapes Danish letters: "ø" would be stored as "&oslash;".
    public static String clean(String input) {
        return HtmlUtils.htmlEscape(input.trim(), "UTF-8");
    }
}
