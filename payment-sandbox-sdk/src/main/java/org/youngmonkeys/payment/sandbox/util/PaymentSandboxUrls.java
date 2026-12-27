/*
 * Copyright 2026 youngmonkeys.org
 *
 * Licensed under the ezyplatform, Version 1.0.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://youngmonkeys.org/licenses/ezyplatform-1.0.0.txt
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.youngmonkeys.payment.sandbox.util;

import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.URI;

import static com.tvd12.ezyfox.io.EzyStrings.isBlank;

public final class PaymentSandboxUrls {

    private static final int UNIQUE_LOCAL_MASK = 0xfe;
    private static final int UNIQUE_LOCAL_PREFIX = 0xfc;
    private static final int CARRIER_NAT_FIRST_BYTE = 100;
    private static final int CARRIER_NAT_MASK = 0xc0;
    private static final int CARRIER_NAT_PREFIX = 64;
    private static final int BYTE_MASK = 0xff;

    private PaymentSandboxUrls() {}

    public static boolean isHttpUrl(String url) {
        return toHttpUri(url) != null;
    }

    public static boolean isAllowedWebhookUrl(String url, String webUrl) {
        URI uri = toHttpUri(url);
        if (uri == null) {
            return false;
        }
        URI webUri = toHttpUri(webUrl);
        if (webUri != null
            && (isInternalHost(webUri.getHost()) || isSameOrigin(uri, webUri))
        ) {
            return true;
        }
        return !isInternalHost(uri.getHost());
    }

    private static URI toHttpUri(String url) {
        if (isBlank(url)) {
            return null;
        }
        try {
            URI uri = new URI(url.trim());
            String scheme = uri.getScheme();
            return uri.getHost() != null
                && ("http".equalsIgnoreCase(scheme)
                || "https".equalsIgnoreCase(scheme))
                ? uri
                : null;
        } catch (Exception e) {
            return null;
        }
    }

    private static boolean isSameOrigin(URI a, URI b) {
        return a.getScheme().equalsIgnoreCase(b.getScheme())
            && a.getHost().equalsIgnoreCase(b.getHost())
            && a.getPort() == b.getPort();
    }

    private static boolean isInternalHost(String host) {
        try {
            for (InetAddress address : InetAddress.getAllByName(host)) {
                if (isInternalAddress(address)) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            return true;
        }
    }

    private static boolean isInternalAddress(InetAddress address) {
        byte[] bytes = address.getAddress();
        int firstByte = bytes[0] & BYTE_MASK;
        boolean uniqueLocal = address instanceof Inet6Address
            && (firstByte & UNIQUE_LOCAL_MASK) == UNIQUE_LOCAL_PREFIX;
        boolean carrierNat = !(address instanceof Inet6Address)
            && firstByte == CARRIER_NAT_FIRST_BYTE
            && (bytes[1] & CARRIER_NAT_MASK) == CARRIER_NAT_PREFIX;
        return uniqueLocal
            || carrierNat
            || address.isLoopbackAddress()
            || address.isAnyLocalAddress()
            || address.isLinkLocalAddress()
            || address.isSiteLocalAddress()
            || address.isMulticastAddress();
    }
}
