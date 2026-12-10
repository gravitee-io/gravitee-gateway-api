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

import io.gravitee.gateway.reactive.api.context.base.NativeExecutionContext;
import io.gravitee.gateway.reactive.api.message.mqtt.MqttUserProperties;
import io.reactivex.rxjava3.core.Completable;
import java.util.Optional;

/**
 * An MQTT client connection, as declared by the client in its CONNECT packet and identified by the gateway. Valid in
 * every phase after the CONNECT packet is read; the values are read-only.
 * <p>
 * Credentials are not part of it: only {@link MqttAuthContext}, given to security policies, exposes them through its
 * getters. Attributes set by security policies stay readable by flow policies, as for HTTP and Kafka APIs. Flow
 * policies and hooks never receive the {@link MqttAuthContext} object itself.
 * <p>
 * Threading: every call for a connection, in every phase and hook, happens on the event loop of that connection, never
 * on two threads at once. The messages of one direction are handled in order.
 *
 * @author GraviteeSource Team
 */
public interface MqttConnectionContext extends NativeExecutionContext {
    /**
     * Name under which the connection is exposed to the expression language. It offers the fields the Native Kafka
     * gateway exposes under the same name ({@code id}, {@code remoteAddress}, {@code localAddress}) plus
     * {@code clientId}, {@code username}, {@code protocolVersion} and {@code upstreamClientId}, for example
     * {@code {#connection.clientId}}. {@code username} is the value the client declared, not a verified identity: never
     * base an access decision on it.
     */
    String TEMPLATE_ATTRIBUTE_CONNECTION = "connection";

    /**
     * @return the gateway connection id, as used in logs and metrics.
     */
    String id();

    /**
     * @return the MQTT protocol level of the CONNECT packet. Always 5 (MQTT 5.0) for now: the gateway refuses other
     * versions before any policy runs. Later versions may accept other levels, so a {@code switch} on it must keep a
     * {@code default} branch.
     */
    int protocolVersion();

    /**
     * @return the client identifier: the one the client sent, or the one the gateway assigned when the client sent
     * none (see {@link #clientIdAssigned()}).
     */
    String clientId();

    /**
     * @return {@code true} if the client sent an empty client identifier and the gateway assigned {@link #clientId()}.
     */
    boolean clientIdAssigned();

    /**
     * @return the client identifier used on the broker connection, empty before the client is authenticated.
     */
    Optional<String> upstreamClientId();

    /**
     * The User Name of the CONNECT packet, as the client declared it. It is not a verified identity: never base an
     * access decision on it.
     *
     * @return the declared user name, empty when absent.
     */
    Optional<String> username();

    /**
     * @return the Keep Alive of the CONNECT packet, in seconds.
     */
    int keepAliveSeconds();

    /**
     * @return the Clean Start flag of the CONNECT packet.
     */
    boolean cleanStart();

    /**
     * @return the Session Expiry Interval of the CONNECT packet, in seconds (0 when absent).
     */
    long sessionExpiryInterval();

    /**
     * @return the Receive Maximum of the CONNECT packet (65535 when absent).
     */
    int receiveMaximum();

    /**
     * @return the Maximum Packet Size of the CONNECT packet, in bytes (0 when absent, meaning no limit).
     */
    long maximumPacketSize();

    /**
     * @return the Will Message of the CONNECT packet, empty when the client declared none.
     */
    Optional<MqttWill> will();

    /**
     * @return the read-only User Properties of the CONNECT packet.
     */
    MqttUserProperties connectUserProperties();

    /**
     * Close the connection on a policy's decision, for example when a quota is exceeded: the client gets a DISCONNECT
     * with {@code reason}, then the client and broker connections are closed. It ends the current chain: the packet
     * being handled is not forwarded. Before the CONNACK is sent, it refuses the connection with a CONNACK carrying
     * {@code reason} instead.
     * <p>
     * {@link MqttReasonCode#SUCCESS} (normal disconnection) is accepted only once the CONNACK is sent; before it, and for
     * any other non-error code, the gateway uses {@link MqttReasonCode#UNSPECIFIED_ERROR}.
     *
     * @param reason a reason code valid in a server DISCONNECT, for example {@link MqttReasonCode#QUOTA_EXCEEDED}.
     * @return a {@link Completable} ending the current chain.
     */
    Completable disconnect(MqttReasonCode reason);
}
