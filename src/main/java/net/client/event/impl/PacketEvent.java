package net.client.event.impl;

import net.client.event.Event;
import net.minecraft.network.Packet;

/**
 * Fired for incoming and outgoing network packets.
 * Can be cancelled to prevent packet processing or dispatch.
 */
public final class PacketEvent extends Event {

    public enum Direction {
        SEND,
        RECEIVE
    }

    private Packet<?> packet;
    private Direction direction;

    public PacketEvent(Packet<?> packet, Direction direction) {
        this.packet = packet;
        this.direction = direction;
    }

    public Packet<?> getPacket() {
        return this.packet;
    }

    public void setPacket(Packet<?> packet) {
        this.packet = packet;
    }

    public Direction getDirection() {
        return this.direction;
    }

    public boolean isSending() {
        return this.direction == Direction.SEND;
    }

    public boolean isReceiving() {
        return this.direction == Direction.RECEIVE;
    }
}
