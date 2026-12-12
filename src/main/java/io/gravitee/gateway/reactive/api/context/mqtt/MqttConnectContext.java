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

import io.gravitee.gateway.reactive.api.context.EntrypointConnectContext;
import io.gravitee.gateway.reactive.api.policy.mqtt.MqttConnectionHooks;
import io.gravitee.gateway.reactive.api.policy.mqtt.MqttPolicy;
import io.reactivex.rxjava3.core.Completable;

/**
 * The context of the plan-flow CONNECT ("Connect — after authentication"), given to
 * {@link MqttPolicy#onConnect(MqttConnectContext)}. It runs once the client is authenticated, before the gateway
 * connects to the broker.
 * <p>
 * It is also an {@link EntrypointConnectContext}, so a protocol-neutral native policy placed in a plan flow runs with it
 * too; {@link #interrupt(String)} then refuses the connection like {@link #interruptWith(MqttReasonCode)} with
 * {@link MqttReasonCode#NOT_AUTHORIZED}.
 *
 * @author GraviteeSource Team
 */
public interface MqttConnectContext extends MqttConnectionContext, EntrypointConnectContext {
    /**
     * @return the lower-only values this CONNECT adds to the CONNACK sent to the client.
     */
    MqttConnAck connAck();

    /**
     * Refuse the connection: the client gets a CONNACK with {@code reason} and the gateway never connects to the broker.
     *
     * @param reason an error reason code valid in a CONNACK, for example {@link MqttReasonCode#QUOTA_EXCEEDED}.
     * @return a {@link Completable} ending the CONNECT chain.
     */
    Completable interruptWith(MqttReasonCode reason);

    /**
     * Register hooks the gateway calls for the rest of the connection: on every SUBSCRIBE or UNSUBSCRIBE, client
     * PUBLISH and broker delivery, and once when it closes. Hooks run in registration order, which is the step order of
     * the plan-flow CONNECT.
     *
     * @param hooks the hooks to register.
     */
    void registerHooks(MqttConnectionHooks hooks);
}
