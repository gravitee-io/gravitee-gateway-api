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

/**
 * What the AUTHENTICATED_CONNECT phase adds to the CONNACK the client will receive, see
 * {@link MqttConnectContext#connAck()}.
 * <p>
 * The policies run before the gateway connects to the broker, so these values are caps, not the final ones: the
 * CONNACK sent to the client carries, for each feature, the lowest of what the broker announces and what the policies
 * set. The setters are <b>lower-only</b>: a call that would raise a value another policy lowered has no effect.
 * <p>
 * An MQTT 3.1.1 CONNACK carries none of these values, User Properties included: the client is not told. A policy that
 * must restrict such a client refuses its packets, in the INTERACT and PUBLISH phases.
 *
 * @author GraviteeSource Team
 */
public interface MqttConnAck {
    /**
     * @return {@code false} once a policy announced that retained messages are not available.
     */
    boolean retainAvailable();

    /**
     * @param available {@code false} to announce that retained messages are not available; {@code true} has no effect
     * once a policy set {@code false}.
     * @return this CONNACK, for chained calls.
     */
    MqttConnAck retainAvailable(boolean available);

    /**
     * @return {@code false} once a policy announced that wildcard subscriptions are not available.
     */
    boolean wildcardSubscriptionAvailable();

    /**
     * @param available {@code false} to announce that wildcard subscriptions are not available; {@code true} has no
     * effect once a policy set {@code false}.
     * @return this CONNACK, for chained calls.
     */
    MqttConnAck wildcardSubscriptionAvailable(boolean available);

    /**
     * @return {@code false} once a policy announced that shared subscriptions are not available.
     */
    boolean sharedSubscriptionAvailable();

    /**
     * @param available {@code false} to announce that shared subscriptions are not available; {@code true} has no
     * effect once a policy set {@code false}.
     * @return this CONNACK, for chained calls.
     */
    MqttConnAck sharedSubscriptionAvailable(boolean available);

    /**
     * @return the Maximum QoS cap set by the policies so far: 2 when none set one.
     */
    int maximumQos();

    /**
     * @param maximumQos 0 or 1 to cap the QoS the client may use; a value above the current cap has no effect.
     * @return this CONNACK, for chained calls.
     * @throws IllegalArgumentException if {@code maximumQos} is not 0 or 1.
     */
    MqttConnAck maximumQos(int maximumQos);

    /**
     * Add a User Property to the CONNACK, for example {@code retry-after} when a quota refuses the connection.
     *
     * @param name the property name.
     * @param value the property value.
     * @return this CONNACK, for chained calls.
     */
    MqttConnAck addUserProperty(String name, String value);
}
