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
package io.gravitee.gateway.reactive.api.message.mqtt;

import io.gravitee.gateway.api.buffer.Buffer;
import io.gravitee.gateway.api.http.HttpHeaders;
import io.gravitee.gateway.reactive.api.message.Message;
import java.util.List;
import java.util.Optional;

/**
 * An MQTT PUBLISH packet, as seen by a policy in the PUBLISH (client to broker) or SUBSCRIBE (broker to client) phase.
 * <p>
 * {@link #content()} and {@link #content(Buffer)} are the payload. What a policy may change:
 * <ul>
 *     <li>writable: the payload, the {@link #userProperties() user properties} and the MQTT 5.0 message properties
 *     (payload format indicator, content type, message expiry interval, response topic, correlation data);</li>
 *     <li>read-only: the {@link #topic() topic}, the {@link #qos() QoS}, the {@link #retain() retain} and
 *     {@link #dup() DUP} flags, the {@link #subscriptionIdentifiers() subscription identifiers}.</li>
 * </ul>
 * A setter given {@code null} removes the property from the packet.
 * <p>
 * An MQTT 3.1.1 PUBLISH has no properties, in either direction: they are all empty, and the gateway ignores those a
 * policy sets, with a warning in its logs. The payload can be changed.
 *
 * @author GraviteeSource Team
 */
public interface MqttMessage extends Message {
    /**
     * @return the topic name of the PUBLISH, as the broker sees it.
     */
    String topic();

    /**
     * @return the QoS of the PUBLISH: 0, 1 or 2.
     */
    int qos();

    /**
     * @return the RETAIN flag of the PUBLISH.
     */
    boolean retain();

    /**
     * @return the DUP flag of the PUBLISH.
     */
    boolean dup();

    /**
     * @return the Payload Format Indicator: 0 (unspecified bytes) or 1 (UTF-8 data), empty when absent.
     */
    Optional<Integer> payloadFormatIndicator();

    /**
     * @param payloadFormatIndicator 0, 1, or {@code null} to remove it.
     * @return this message, for chained calls.
     * @throws IllegalArgumentException if {@code payloadFormatIndicator} is neither {@code null}, 0 nor 1.
     */
    MqttMessage payloadFormatIndicator(Integer payloadFormatIndicator);

    /**
     * @return the Content Type, empty when absent.
     */
    Optional<String> contentType();

    /**
     * @param contentType the new Content Type, or {@code null} to remove it.
     * @return this message, for chained calls.
     */
    MqttMessage contentType(String contentType);

    /**
     * @return the Message Expiry Interval in seconds, empty when absent.
     */
    Optional<Long> messageExpiryInterval();

    /**
     * @param messageExpiryInterval the new Message Expiry Interval in seconds, or {@code null} to remove it.
     * @return this message, for chained calls.
     * @throws IllegalArgumentException if {@code messageExpiryInterval} is not {@code null} and not between 0 and
     * 4294967295.
     */
    MqttMessage messageExpiryInterval(Long messageExpiryInterval);

    /**
     * @return the Response Topic, empty when absent.
     */
    Optional<String> responseTopic();

    /**
     * @param responseTopic the new Response Topic, or {@code null} to remove it.
     * @return this message, for chained calls.
     */
    MqttMessage responseTopic(String responseTopic);

    /**
     * @return the Correlation Data, empty when absent.
     */
    Optional<Buffer> correlationData();

    /**
     * @param correlationData the new Correlation Data, or {@code null} to remove it.
     * @return this message, for chained calls.
     */
    MqttMessage correlationData(Buffer correlationData);

    /**
     * The User Properties of the PUBLISH, which a policy may add, remove or replace.
     *
     * @return the mutable user properties of this message.
     */
    MqttUserProperties userProperties();

    /**
     * The Subscription Identifiers the broker attached to a delivery. Always empty on a client PUBLISH.
     *
     * @return the read-only list of subscription identifiers.
     */
    List<Integer> subscriptionIdentifiers();

    /**
     * The size of the payload in bytes, as used for rates and volume quotas.
     *
     * @return the payload size in bytes.
     */
    int sizeInBytes();

    /**
     * Not supported: the reactor acknowledges MQTT messages according to the outcome of the policies.
     */
    @Override
    @Deprecated
    default void ack() {
        throw new IllegalStateException("Ack not supported for MQTT messages");
    }

    /**
     * Not supported: use {@link #userProperties()}.
     */
    @Override
    @Deprecated
    default HttpHeaders headers() {
        throw new IllegalStateException("HttpHeaders not supported for MQTT messages, use userProperties()");
    }

    /**
     * Not supported: use {@link #userProperties()}.
     */
    @Override
    @Deprecated
    default Message headers(HttpHeaders headers) {
        throw new IllegalStateException("HttpHeaders not supported for MQTT messages, use userProperties()");
    }
}
