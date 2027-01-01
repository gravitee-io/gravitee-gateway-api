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

import java.util.Optional;

/**
 * One topic filter of a SUBSCRIBE or UNSUBSCRIBE packet, see {@link MqttInteractContext#subscriptions()}.
 * <p>
 * A policy can refuse this filter alone with {@link #deny(MqttReasonCode)}: the other filters of the packet proceed. On
 * an UNSUBSCRIBE, the subscription options ({@link #qos()}, {@link #maximumQos()}, {@link #noLocal()},
 * {@link #retainAsPublished()}, {@link #retainHandling()}) are 0 / {@code false} and {@link #maximumQos(int)} has no
 * effect. On MQTT 3.1.1, a SUBSCRIBE has no other option than the QoS: the last three are 0 / {@code false}.
 *
 * @author GraviteeSource Team
 */
public interface MqttSubscriptionRequest {
    /**
     * @return the topic filter as the client sent it, without the {@code $share/<group>/} prefix of a shared
     * subscription.
     */
    String topicFilter();

    /**
     * @return the share name of a shared subscription, as the client sent it; empty for a non-shared one.
     */
    Optional<String> shareName();

    /**
     * @return the maximum QoS the client requested for this subscription (0, 1 or 2). It never changes: see
     * {@link #maximumQos()} for the value sent to the broker.
     */
    int qos();

    /**
     * @return the No Local subscription option.
     */
    boolean noLocal();

    /**
     * @return the Retain As Published subscription option.
     */
    boolean retainAsPublished();

    /**
     * @return the Retain Handling subscription option: 0, 1 or 2.
     */
    int retainHandling();

    /**
     * Refuse this filter only: the client gets {@code reason} for it in the SUBACK or UNSUBACK, and it is not sent to the
     * broker. The other filters of the packet proceed. Once a filter is denied, later calls keep the first reason. A
     * non-error code is replaced by {@link MqttReasonCode#UNSPECIFIED_ERROR}.
     * <p>
     * An MQTT 3.1.1 client gets {@code 0x80} in the SUBACK, whatever the reason. Its UNSUBACK has no code: it cannot
     * tell that the filter was refused.
     *
     * @param reason an error reason code, for example {@link MqttReasonCode#NOT_AUTHORIZED}.
     */
    void deny(MqttReasonCode reason);

    /**
     * @return the reason given to {@link #deny(MqttReasonCode)}, empty while the filter is not denied.
     */
    Optional<MqttReasonCode> denial();

    /**
     * @return the maximum QoS of this subscription in the SUBSCRIBE sent to the broker: {@link #qos()}, as lowered by
     * {@link #maximumQos(int)} so far.
     */
    int maximumQos();

    /**
     * Lower the maximum QoS of this subscription in the SUBSCRIBE sent to the broker. A value above the current
     * {@link #maximumQos()} has no effect.
     *
     * @param qos 0, 1 or 2.
     * @throws IllegalArgumentException if {@code qos} is not 0, 1 or 2.
     */
    void maximumQos(int qos);
}
