package cn.firco.base;

import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.UnknownHostException;
import java.util.Set;
import java.util.regex.Pattern;

public final class HttpStringUtil {
    private HttpStringUtil() {
    }


    private static final Pattern PRIVATE_IPV4_PATTERN = Pattern.compile(
            "^10\\..*|^172\\.(1[6-9]|2[0-9]|3[0-1])\\..*|^192\\.168\\..*|^127\\.0\\.0\\.1$");

    private static final Pattern PRIVATE_IPV6_PATTERN = Pattern.compile(
            "^(::1|fc00:|fd00:|fe80:)");

    private static final Set<String> VALID_SCHEMES = Set.of(
            "http", "https", "ftp", "ws", "wss", "file", "mailto", "data", "tel"
    );

    public static String getUrlScheme(String domain) {
        if (domain == null || domain.trim().isEmpty()) {
            return "https://";
        }
        domain = domain.trim();
        String ipv6;
        if (domain.startsWith("[") && domain.endsWith("]")) {
            ipv6 = domain.substring(1, domain.length() - 1);
        } else {
            ipv6 = domain;
        }
        if (hasAddressType(ipv6, Inet6Address.class)) {
            int port = domain.indexOf("]:");
            if ((port >= 0 && port + 2 < domain.length()) || isLocalDomain(ipv6)) {
                return "http://";
            }
            return "https://";
        }
        int colon = domain.indexOf(':');
        String ipv4;
        if (colon >= 0 && colon == domain.lastIndexOf(':')) {
            ipv4 = domain.substring(0, colon);
        } else {
            ipv4 = domain;
        }
        if (hasAddressType(ipv4, Inet4Address.class)) {
            int port = domain.lastIndexOf(':');
            if ((port >= 0 && isNumeric(domain.substring(port + 1))) || isLocalDomain(ipv4)) {
                return "http://";
            }
            return "https://";
        }
        int schemeEnd = domain.indexOf("://");
        if (schemeEnd > 0) {
            String scheme = domain.substring(0, schemeEnd).toLowerCase();
            if (VALID_SCHEMES.contains(scheme)) {
                return scheme + "://";
            }
        }
        String host = null;
        boolean hasPort = false;

        try {

            URI uri = new URI("http://" + domain);
            host = uri.getHost();
            hasPort = uri.getPort() != -1;
        } catch (URISyntaxException e) {

            if (domain.startsWith("[")) {
                int end = domain.indexOf(']');
                if (end != -1) {
                    host = domain.substring(1, end);
                    if (domain.length() > end + 1 && domain.charAt(end + 1) == ':') {
                        hasPort = true;
                    }
                }
            } else {

                String[] parts = domain.split("@");
                String hostPortPart;
                if (parts.length > 1) {
                    hostPortPart = parts[1];
                } else {
                    hostPortPart = parts[0];
                }

                int colonIndex = hostPortPart.lastIndexOf(':');
                if (colonIndex != -1 && isNumeric(hostPortPart.substring(colonIndex + 1))) {
                    host = hostPortPart.substring(0, colonIndex);
                    hasPort = true;
                } else {
                    host = hostPortPart;
                }
            }
        }
        if (host == null || host.isEmpty()) {
            return "https://";
        }
        if (hasPort || isLocalDomain(host)) {
            return "http://";
        }
        return "https://";
    }

    private static boolean hasAddressType(String host, Class<? extends InetAddress> family) {
        try {
            return family.isInstance(InetAddress.getByName(host));
        } catch (UnknownHostException exception) {
            return false;
        }
    }

    private static boolean isNumeric(String str) {
        if (str == null || str.isEmpty()) {
            return false;
        }
        for (char c : str.toCharArray()) {
            if (!Character.isDigit(c)) {
                return false;
            }
        }
        return true;
    }

    private static boolean isLocalDomain(String host) {
        if (host == null) {
            return false;
        }

        try {
            InetAddress inetAddress = InetAddress.getByName(host);
            if (inetAddress.isAnyLocalAddress() ||
                    inetAddress.isLoopbackAddress() ||
                    inetAddress.isSiteLocalAddress()) {
                return true;
            }
        } catch (UnknownHostException e) {

        }

        if (PRIVATE_IPV4_PATTERN.matcher(host).matches()) {
            return true;
        }

        if (PRIVATE_IPV6_PATTERN.matcher(host).find()) {
            return true;
        }

        if ("localhost".equalsIgnoreCase(host)) {
            return true;
        }

        return false;
    }
}
