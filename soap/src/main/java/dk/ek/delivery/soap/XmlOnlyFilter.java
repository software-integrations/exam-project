package dk.ek.delivery.soap;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Locale;

// CSRF protection: a POST must have the content type text/xml, otherwise 415.
// CXF itself does not check this. A form on another website can send an XML text
// as text/plain, but a browser never lets a form send text/xml.
@Component
public class XmlOnlyFilter extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (request.getMethod().equals("POST") && !isXml(request.getContentType())) {
            response.sendError(HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE, "Content-Type must be text/xml");
            return; // stop here, the request never reaches CXF
        }
        chain.doFilter(request, response);
    }

    // True for "text/xml" and "text/xml; charset=utf-8". Null means the header is missing.
    private static boolean isXml(String contentType) {
        return contentType != null && contentType.toLowerCase(Locale.ROOT).startsWith("text/xml");
    }
}
