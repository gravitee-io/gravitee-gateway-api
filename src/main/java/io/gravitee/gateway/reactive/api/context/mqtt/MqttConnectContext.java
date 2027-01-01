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

import io.gravitee.gateway.reactive.api.ExecutionPhase;
import io.gravitee.gateway.reactive.api.policy.mqtt.MqttConnectionHooks;
import io.gravitee.gateway.reactive.api.policy.mqtt.MqttPolicy;
import io.reactivex.rxjava3.core.Completable;

/**
 * The context of the {@link ExecutionPhase#AUTHENTICATED_CONNECT} phase ("Connect — after authentication"), given to
 * {@link MqttPolicy#onAuthenticatedConnect(MqttConnectContext)}. It runs once the plan security chain has authenticated
 * the client, before the gateway connects to the broker: in the plan flow, then in the API flow.
 * <p>
 * A refusal ({@link #interruptWith(MqttReasonCode)}) is sent to the client in the CONNACK with its reason code; an error
 * in the chain gives CONNACK {@link MqttReasonCode#UNSPECIFIED_ERROR}. An MQTT 3.1.1 client gets the return code that
 * {@link MqttReasonCode} gives for it. In all cases the gateway never connects to the broker.
 *
 * @author GraviteeSource Team
 */
public interface MqttConnectContext extends MqttConnectionContext {
    /**
     * @return the lower-only values this CONNECT adds to the CONNACK sent to the client.
     */
    MqttConnAck connAck();

    /**
     * Refuse the connection: the client gets a CONNACK with {@code reason}, or the matching return code on MQTT 3.1.1
     * (see {@link MqttReasonCode}), and the gateway never connects to the broker. A non-error code is replaced by
     * {@link MqttReasonCode#UNSPECIFIED_ERROR}.
     *
     * @param reason an error reason code valid in a CONNACK, for example {@link MqttReasonCode#QUOTA_EXCEEDED}.
     * @return a {@link Completable} ending the AUTHENTICATED_CONNECT chain.
     */
    Completable interruptWith(MqttReasonCode reason);

    /**
     * Register hooks the gateway calls for the rest of the connection: before and after the flow chains of every
     * SUBSCRIBE or UNSUBSCRIBE, client PUBLISH and broker delivery, and once when it closes. At each moment, hooks run in
     * registration order, which is the order of the {@link ExecutionPhase#AUTHENTICATED_CONNECT} steps: plan flow steps,
     * then API flow steps.
     *
     * @param hooks the hooks to register.
     */
    void registerHooks(MqttConnectionHooks hooks);
}
