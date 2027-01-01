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
import io.reactivex.rxjava3.core.Completable;
import java.util.List;

/**
 * The context of the INTERACT phase: one SUBSCRIBE or UNSUBSCRIBE packet sent by the client.
 * <p>
 * Attributes: it reads the attributes of the connection (plan, application, subscription, those set by the security
 * policy and those set in the AUTHENTICATED_CONNECT phase). An attribute written here stays local to this packet.
 *
 * @author GraviteeSource Team
 */
public interface MqttInteractContext extends NativeExecutionContext {
    /**
     * @return the connection the packet was received on.
     */
    MqttConnectionContext connection();

    /**
     * @return {@link MqttPacketType#SUBSCRIBE} or {@link MqttPacketType#UNSUBSCRIBE}.
     */
    MqttPacketType packetType();

    /**
     * @return one entry per topic filter of the packet, in packet order.
     */
    List<MqttSubscriptionRequest> subscriptions();

    /**
     * Refuse the whole packet: every topic filter gets {@code reason} in the SUBACK or UNSUBACK, and nothing is sent to
     * the broker. A non-error code is replaced by {@link MqttReasonCode#UNSPECIFIED_ERROR}.
     * <p>
     * An MQTT 3.1.1 client gets {@code 0x80} for every topic filter of a SUBSCRIBE, whatever the reason. Its UNSUBACK
     * has no code: it cannot tell that its UNSUBSCRIBE was refused.
     *
     * @param reason an error reason code, for example {@link MqttReasonCode#NOT_AUTHORIZED}.
     * @return a {@link Completable} ending the INTERACT chain.
     */
    Completable interruptWith(MqttReasonCode reason);
}
