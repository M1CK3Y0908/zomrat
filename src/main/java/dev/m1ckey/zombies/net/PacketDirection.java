package dev.m1ckey.zombies.net;

/**
 * Direction of a packet relative to the client.
 */
public enum PacketDirection {

    /** Server to client (received). Dispatched from the network thread in 1.8.9. */
    RECEIVE,
    /** Client to server (sent). Dispatched from the client thread. */
    SEND
}
