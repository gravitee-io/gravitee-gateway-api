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
package io.gravitee.gateway.reactive.api.policy.mqtt;

import io.gravitee.gateway.reactive.api.ExecutionPhase;
import io.gravitee.gateway.reactive.api.context.mqtt.MqttConnectContext;
import io.gravitee.gateway.reactive.api.context.mqtt.MqttInteractContext;
import io.gravitee.gateway.reactive.api.context.mqtt.MqttMessageExecutionContext;
import io.gravitee.gateway.reactive.api.policy.NativePolicy;
import io.reactivex.rxjava3.core.Completable;

/**
 * A {@link MqttPolicy} defines the actions to apply on a Native MQTT API. A policy overrides the default behavior (doing
 * nothing) of the phases it acts on.
 * <p>
 * The implemented methods are called depending on the flow and the execution phase:
 * <ul>
 *     <li>{@link ExecutionPhase#ENTRYPOINT_CONNECT} in an API flow ("Connect — before authentication"):
 *     {@link #onEntrypointConnect(io.gravitee.gateway.reactive.api.context.EntrypointConnectContext)}, when the client
 *     opens the connection, before the CONNECT packet is read. A refusal or an error closes the connection without
 *     CONNACK.</li>
 *     <li>{@link ExecutionPhase#ENTRYPOINT_CONNECT} in a plan flow ("Connect — after authentication"):
 *     {@link #onConnect(MqttConnectContext)}, once the client is authenticated and before the gateway connects to the
 *     broker. A refusal is sent in the CONNACK; an error gives CONNACK {@code 0x80}.</li>
 *     <li>{@link ExecutionPhase#REQUEST} (INTERACT): {@link #onInteract(MqttInteractContext)}, on every SUBSCRIBE or
 *     UNSUBSCRIBE packet.</li>
 *     <li>{@link ExecutionPhase#MESSAGE_REQUEST} (PUBLISH): {@link #onMessageRequest(MqttMessageExecutionContext)}, on
 *     every PUBLISH from the client to the broker.</li>
 *     <li>{@link ExecutionPhase#MESSAGE_RESPONSE} (SUBSCRIBE): {@link #onMessageResponse(MqttMessageExecutionContext)},
 *     on every PUBLISH from the broker to the client.</li>
 * </ul>
 * As with every policy, nothing must be executed before the returned {@link Completable} is subscribed.
 *
 * @author GraviteeSource Team
 */
public interface MqttPolicy extends NativePolicy {
    /**
     * Define the actions to perform in the plan-flow CONNECT, after authentication and before the connection to the
     * broker. This is where a policy covering several phases registers its {@link MqttConnectionHooks}.
     *
     * @param ctx the connect context, allowing to read the connection, refuse it, adjust the CONNACK and register hooks.
     * @return a {@link Completable} that must complete when all the actions have been performed.
     */
    default Completable onConnect(final MqttConnectContext ctx) {
        return Completable.complete();
    }

    /**
     * Define the actions to perform on a SUBSCRIBE or UNSUBSCRIBE packet (INTERACT phase).
     *
     * @param ctx the interact context, allowing to read and refuse the topic filters of the packet.
     * @return a {@link Completable} that must complete when all the actions have been performed.
     */
    default Completable onInteract(final MqttInteractContext ctx) {
        return Completable.complete();
    }

    /**
     * Define the actions to perform on a PUBLISH from the client to the broker (PUBLISH phase).
     *
     * @param ctx the message context, allowing to read and change the message, filter it out or refuse it.
     * @return a {@link Completable} that must complete when all the actions have been performed.
     */
    default Completable onMessageRequest(final MqttMessageExecutionContext ctx) {
        return Completable.complete();
    }

    /**
     * Define the actions to perform on a PUBLISH from the broker to the client (SUBSCRIBE phase).
     *
     * @param ctx the message context, allowing to read and change the message, filter it out or refuse it.
     * @return a {@link Completable} that must complete when all the actions have been performed.
     */
    default Completable onMessageResponse(final MqttMessageExecutionContext ctx) {
        return Completable.complete();
    }
}
