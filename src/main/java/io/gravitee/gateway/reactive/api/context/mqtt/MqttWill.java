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

import io.gravitee.gateway.api.buffer.Buffer;
import io.gravitee.gateway.reactive.api.message.mqtt.MqttUserProperties;
import java.util.Optional;

/**
 * The Will Message a client declared in its CONNECT packet. Read-only.
 * <p>
 * On MQTT 3.1.1 it has neither delay nor properties: {@link #willDelayInterval()} is 0 and the properties are empty.
 *
 * @author GraviteeSource Team
 */
public interface MqttWill {
    /**
     * @return the Will Topic.
     */
    String topic();

    /**
     * @return the Will QoS: 0, 1 or 2.
     */
    int qos();

    /**
     * @return the Will Retain flag.
     */
    boolean retain();

    /**
     * @return the Will Payload.
     */
    Buffer payload();

    /**
     * @return the Will Delay Interval in seconds, 0 when absent.
     */
    long willDelayInterval();

    /**
     * @return the Payload Format Indicator: 0 or 1, empty when absent.
     */
    Optional<Integer> payloadFormatIndicator();

    /**
     * @return the Content Type, empty when absent.
     */
    Optional<String> contentType();

    /**
     * @return the Message Expiry Interval in seconds, empty when absent.
     */
    Optional<Long> messageExpiryInterval();

    /**
     * @return the Response Topic, empty when absent.
     */
    Optional<String> responseTopic();

    /**
     * @return the Correlation Data, empty when absent.
     */
    Optional<Buffer> correlationData();

    /**
     * @return the read-only Will User Properties.
     */
    MqttUserProperties userProperties();
}
