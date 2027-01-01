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

import io.gravitee.gateway.reactive.api.context.base.NativeMessageExecutionContext;
import io.gravitee.gateway.reactive.api.message.mqtt.MqttMessage;
import io.reactivex.rxjava3.core.Completable;

/**
 * The context of the PUBLISH phase (client to broker) and of the SUBSCRIBE phase (broker to client): one PUBLISH packet.
 * <p>
 * Back-pressure: while a chain or a hook has not completed, the gateway holds the message and, for a client PUBLISH,
 * its acknowledgement. It keeps reading the connection meanwhile, until the packets it holds reach a size limit, and
 * forwards held messages in order. A policy has no way to pause the connection.
 * <p>
 * Concurrency: only the forwarding order is guaranteed. The chain of a message may start before the chain of the
 * previous message of the connection has completed, so a policy must not assume a message is fully processed before
 * the next one starts.
 * <p>
 * Attributes: it reads the attributes of the connection (plan, application, subscription, those set by the security
 * policy and those set in the AUTHENTICATED_CONNECT phase). An attribute written here stays local to this packet.
 *
 * @author GraviteeSource Team
 */
public interface MqttMessageExecutionContext extends NativeMessageExecutionContext {
    /**
     * Name under which the message is exposed to the expression language: {@code {#message.topic}},
     * {@code {#message.qos}}, {@code {#message.retain}}, {@code {#message.size}} and the user properties.
     */
    String TEMPLATE_ATTRIBUTE_MESSAGE = "message";

    /**
     * @return the connection the message travels on.
     */
    MqttConnectionContext connection();

    /**
     * @return {@link MqttMessageDirection#CLIENT_TO_BROKER} in the PUBLISH phase, {@link MqttMessageDirection#BROKER_TO_CLIENT}
     * in the SUBSCRIBE phase.
     */
    MqttMessageDirection direction();

    /**
     * @return the message.
     */
    MqttMessage message();

    /**
     * Filter the message out, without error: it is not forwarded and is counted as filtered. A client PUBLISH at QoS 1
     * or 2 is acknowledged as a success. A broker delivery completes its exchange with the broker and is not
     * delivered to the client.
     *
     * @return a {@link Completable} ending the chain for this message.
     */
    Completable drop();

    /**
     * Refuse the message: it is not forwarded and is counted as denied. A client PUBLISH at QoS 1 or 2 gets {@code reason}
     * in its PUBACK or PUBREC, a QoS 0 one is dropped. A broker delivery completes its exchange with the broker and is
     * not delivered to the client. A non-error code is replaced by {@link MqttReasonCode#UNSPECIFIED_ERROR}.
     * <p>
     * An MQTT 3.1.1 acknowledgement has no code: the client gets an ordinary one and cannot tell that its message was
     * refused. A policy that must let it know closes the connection, with
     * {@link MqttConnectionContext#disconnect(MqttReasonCode)}.
     *
     * @param reason an error reason code, for example {@link MqttReasonCode#NOT_AUTHORIZED}.
     * @return a {@link Completable} ending the chain for this message.
     */
    Completable deny(MqttReasonCode reason);
}
