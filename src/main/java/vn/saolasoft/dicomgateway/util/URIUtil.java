package vn.saolasoft.dicomgateway.util;

import java.net.URI;

public class URIUtil {

    public static String ensureTrailingSlash(String uri) {
        return (uri.charAt(uri.length() - 1) == '/') ? uri : uri + '/';
    }

    public static URI ensureTrailingSlash(URI uri) {
        String s = uri.toString();
        return (s.charAt(s.length() - 1) == '/') ? uri : URI.create(s + '/');
    }

}
