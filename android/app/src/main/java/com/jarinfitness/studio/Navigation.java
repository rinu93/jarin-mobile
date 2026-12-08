package com.jarinfitness.studio;

import java.net.URI;

final class Navigation {
    enum Kind { EMBED, EXTERNAL, BLOCK }

    static Kind classify(String address) {
        if (address == null) return Kind.BLOCK;
        try {
            URI uri = URI.create(address);
            String scheme = uri.getScheme();
            if ("https".equalsIgnoreCase(scheme)) {
                String host = uri.getHost();
                if (host == null || uri.getUserInfo() != null) return Kind.BLOCK;
                if (uri.getPort() == -1 || uri.getPort() == 443) {
                    if ("jarin-website.vercel.app".equalsIgnoreCase(host)
                            || "jarin-dashboard.vercel.app".equalsIgnoreCase(host)) {
                        return Kind.EMBED;
                    }
                }
                return Kind.EXTERNAL;
            }
            if ("tel".equalsIgnoreCase(scheme) || "mailto".equalsIgnoreCase(scheme)
                    || "geo".equalsIgnoreCase(scheme) || "whatsapp".equalsIgnoreCase(scheme)) {
                return Kind.EXTERNAL;
            }
        } catch (IllegalArgumentException ignored) {
            return Kind.BLOCK;
        }
        return Kind.BLOCK;
    }

    private Navigation() { }
}
