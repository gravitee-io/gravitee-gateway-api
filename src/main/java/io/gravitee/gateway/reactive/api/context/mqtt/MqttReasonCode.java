/*
 * Copyright © 2015 The Gravitee team (http://gravitee.io)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.gravitee.gateway.reactive.api.context.mqtt;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * The MQTT 5.0 reason codes (OASIS MQTT 5.0, §2.4), one constant per byte value.
 * <p>
 * A policy uses them to refuse or close (CONNACK, SUBACK, UNSUBACK, PUBACK, PUBREC, DISCONNECT). Not every code is valid
 * in every packet (for example {@link #SERVER_UNAVAILABLE} is a CONNACK code and never a DISCONNECT code): the gateway
 * checks the code against the packet it writes, replaces a code that is not valid there by {@link #UNSPECIFIED_ERROR}
 * and logs a warning naming the policy. One exception: a re-authentication failure with
 * {@link #BAD_USER_NAME_OR_PASSWORD}, which is not a DISCONNECT code, is sent as {@link #NOT_AUTHORIZED} (see
 * {@link io.gravitee.gateway.reactive.api.policy.mqtt.MqttAuthResult}).
 * <p>
 * Policies use the same codes for an MQTT 3.1.1 client, which gets what its version allows:
 * <ul>
 *     <li>CONNACK: return code {@code 0x01} for {@link #UNSUPPORTED_PROTOCOL_VERSION}, {@code 0x02} for
 *     {@link #CLIENT_IDENTIFIER_NOT_VALID}, {@code 0x04} for {@link #BAD_USER_NAME_OR_PASSWORD} and
 *     {@link #BAD_AUTHENTICATION_METHOD}, {@code 0x05} (not authorized) for {@link #NOT_AUTHORIZED}, {@link #BANNED}
 *     and the codes about the content of the CONNECT, such as {@link #QOS_NOT_SUPPORTED}, and {@code 0x03} (server
 *     unavailable) for the others, such as {@link #QUOTA_EXCEEDED} and {@link #UNSPECIFIED_ERROR};</li>
 *     <li>SUBACK: {@code 0x80} for every error;</li>
 *     <li>UNSUBACK, PUBACK and PUBREC: no code, the client gets an ordinary acknowledgement;</li>
 *     <li>DISCONNECT: none, the connection is only closed.</li>
 * </ul>
 * The specification gives several names to some byte values; the constant carries the most general one and its
 * Javadoc lists the others.
 *
 * @author GraviteeSource Team
 */
public enum MqttReasonCode {
    /** {@code 0x00} Success. Also "Normal disconnection" (DISCONNECT) and "Granted QoS 0" (SUBACK). */
    SUCCESS(0x00),
    /** {@code 0x01} Granted QoS 1 (SUBACK). */
    GRANTED_QOS_1(0x01),
    /** {@code 0x02} Granted QoS 2 (SUBACK). */
    GRANTED_QOS_2(0x02),
    /** {@code 0x04} Disconnect with Will Message (client DISCONNECT). */
    DISCONNECT_WITH_WILL_MESSAGE(0x04),
    /** {@code 0x10} No matching subscribers (PUBACK, PUBREC). */
    NO_MATCHING_SUBSCRIBERS(0x10),
    /** {@code 0x11} No subscription existed (UNSUBACK). */
    NO_SUBSCRIPTION_EXISTED(0x11),
    /** {@code 0x18} Continue authentication (AUTH). */
    CONTINUE_AUTHENTICATION(0x18),
    /** {@code 0x19} Re-authenticate (AUTH, sent by the client only). */
    REAUTHENTICATE(0x19),
    /** {@code 0x80} Unspecified error. */
    UNSPECIFIED_ERROR(0x80),
    /** {@code 0x81} Malformed Packet. */
    MALFORMED_PACKET(0x81),
    /** {@code 0x82} Protocol Error. */
    PROTOCOL_ERROR(0x82),
    /** {@code 0x83} Implementation specific error. */
    IMPLEMENTATION_SPECIFIC_ERROR(0x83),
    /** {@code 0x84} Unsupported Protocol Version (CONNACK). */
    UNSUPPORTED_PROTOCOL_VERSION(0x84),
    /** {@code 0x85} Client Identifier not valid (CONNACK). */
    CLIENT_IDENTIFIER_NOT_VALID(0x85),
    /** {@code 0x86} Bad User Name or Password (CONNACK). */
    BAD_USER_NAME_OR_PASSWORD(0x86),
    /** {@code 0x87} Not authorized. */
    NOT_AUTHORIZED(0x87),
    /** {@code 0x88} Server unavailable (CONNACK only, not a DISCONNECT code). */
    SERVER_UNAVAILABLE(0x88),
    /** {@code 0x89} Server busy. */
    SERVER_BUSY(0x89),
    /** {@code 0x8A} Banned (CONNACK). */
    BANNED(0x8a),
    /** {@code 0x8B} Server shutting down (DISCONNECT). */
    SERVER_SHUTTING_DOWN(0x8b),
    /** {@code 0x8C} Bad authentication method. */
    BAD_AUTHENTICATION_METHOD(0x8c),
    /** {@code 0x8D} Keep Alive timeout (DISCONNECT). */
    KEEP_ALIVE_TIMEOUT(0x8d),
    /** {@code 0x8E} Session taken over (DISCONNECT). */
    SESSION_TAKEN_OVER(0x8e),
    /** {@code 0x8F} Topic Filter invalid. */
    TOPIC_FILTER_INVALID(0x8f),
    /** {@code 0x90} Topic Name invalid. */
    TOPIC_NAME_INVALID(0x90),
    /** {@code 0x91} Packet Identifier in use. */
    PACKET_IDENTIFIER_IN_USE(0x91),
    /** {@code 0x92} Packet Identifier not found. */
    PACKET_IDENTIFIER_NOT_FOUND(0x92),
    /** {@code 0x93} Receive Maximum exceeded (DISCONNECT). */
    RECEIVE_MAXIMUM_EXCEEDED(0x93),
    /** {@code 0x94} Topic Alias invalid (DISCONNECT). */
    TOPIC_ALIAS_INVALID(0x94),
    /** {@code 0x95} Packet too large. */
    PACKET_TOO_LARGE(0x95),
    /** {@code 0x96} Message rate too high (DISCONNECT). */
    MESSAGE_RATE_TOO_HIGH(0x96),
    /** {@code 0x97} Quota exceeded. */
    QUOTA_EXCEEDED(0x97),
    /** {@code 0x98} Administrative action (DISCONNECT). */
    ADMINISTRATIVE_ACTION(0x98),
    /** {@code 0x99} Payload format invalid. */
    PAYLOAD_FORMAT_INVALID(0x99),
    /** {@code 0x9A} Retain not supported. */
    RETAIN_NOT_SUPPORTED(0x9a),
    /** {@code 0x9B} QoS not supported. */
    QOS_NOT_SUPPORTED(0x9b),
    /** {@code 0x9C} Use another server. */
    USE_ANOTHER_SERVER(0x9c),
    /** {@code 0x9D} Server moved. */
    SERVER_MOVED(0x9d),
    /** {@code 0x9E} Shared Subscriptions not supported. */
    SHARED_SUBSCRIPTIONS_NOT_SUPPORTED(0x9e),
    /** {@code 0x9F} Connection rate exceeded. */
    CONNECTION_RATE_EXCEEDED(0x9f),
    /** {@code 0xA0} Maximum connect time (DISCONNECT): used when a credential reaches its deadline. */
    MAXIMUM_CONNECT_TIME(0xa0),
    /** {@code 0xA1} Subscription Identifiers not supported. */
    SUBSCRIPTION_IDENTIFIERS_NOT_SUPPORTED(0xa1),
    /** {@code 0xA2} Wildcard Subscriptions not supported. */
    WILDCARD_SUBSCRIPTIONS_NOT_SUPPORTED(0xa2);

    private static final Map<Integer, MqttReasonCode> BY_VALUE = Arrays.stream(values()).collect(
        Collectors.toUnmodifiableMap(MqttReasonCode::value, Function.identity())
    );

    private final int value;

    MqttReasonCode(int value) {
        this.value = value;
    }

    /**
     * The byte value MQTT 5.0 gives to the code, as an unsigned int ({@code 0x00} to {@code 0xFF}).
     *
     * @return the byte value of the reason code.
     */
    public int value() {
        return value;
    }

    /**
     * Whether the code reports a failure: every code from {@code 0x80} on is an error [MQTT 5.0 §2.4].
     *
     * @return {@code true} if the code is an error code.
     */
    public boolean isError() {
        return value >= 0x80;
    }

    /**
     * Find the reason code carrying a byte value.
     *
     * @param value the byte value, as an unsigned int.
     * @return the reason code, or an empty optional if MQTT 5.0 defines none for that value.
     */
    public static Optional<MqttReasonCode> fromValue(int value) {
        return Optional.ofNullable(BY_VALUE.get(value));
    }
}
