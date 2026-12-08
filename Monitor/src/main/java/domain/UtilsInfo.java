package domain;

import java.net.InetAddress;

public record UtilsInfo(Protocol protocol, InetAddress address, int port) {
}
