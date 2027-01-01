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
import io.gravitee.gateway.reactive.api.context.mqtt.MqttConnectionContext;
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
 *     <li>{@link ExecutionPhase#ENTRYPOINT_CONNECT} ("Connect — before authentication", API flow only):
 *     {@link #onEntrypointConnect(io.gravitee.gateway.reactive.api.context.EntrypointConnectContext)}, when the client
 *     opens the connection, before the CONNECT packet is read. A refusal or an error closes the connection without
 *     CONNACK.</li>
 *     <li>{@link ExecutionPhase#AUTHENTICATED_CONNECT} ("Connect — after authentication", plan flow then API flow):
 *     {@link #onAuthenticatedConnect(MqttConnectContext)}, once the plan security chain has authenticated the client
 *     (keyless plans included) and before the gateway connects to the broker. A refusal is sent in the CONNACK with its
 *     reason code; an error gives CONNACK {@code 0x80}.</li>
 *     <li>{@link ExecutionPhase#REQUEST} (INTERACT): {@link #onInteract(MqttInteractContext)}, on every SUBSCRIBE or
 *     UNSUBSCRIBE packet.</li>
 *     <li>{@link ExecutionPhase#MESSAGE_REQUEST} (PUBLISH): {@link #onMessageRequest(MqttMessageExecutionContext)}, on
 *     every PUBLISH from the client to the broker.</li>
 *     <li>{@link ExecutionPhase#MESSAGE_RESPONSE} (SUBSCRIBE): {@link #onMessageResponse(MqttMessageExecutionContext)},
 *     on every PUBLISH from the broker to the client.</li>
 * </ul>
 * After authentication and before the AUTHENTICATED_CONNECT chain, {@link #onInitialize(MqttConnectionContext)} is
 * called for each connection, once per step of the phases that run after authentication.
 * <p>
 * Concurrency: a policy instance serves every connection of the API, so it must not keep per-connection state in its
 * fields (use the connection attributes). The gateway forwards the packets of one direction in order, but the chains of
 * successive packets of a connection may overlap: a policy must not assume a packet is fully processed before the next
 * one starts, for example when it counts or rate-limits.
 * <p>
 * Errors: an error in the INTERACT, PUBLISH or SUBSCRIBE chain refuses the packet like a policy refusal with
 * {@link io.gravitee.gateway.reactive.api.context.mqtt.MqttReasonCode#UNSPECIFIED_ERROR}: SUBACK / UNSUBACK or PUBACK /
 * PUBREC {@code 0x80}, a client PUBLISH at QoS 0 is dropped, a broker delivery is not delivered.
 * <p>
 * MQTT 3.1.1: the same phases run for an MQTT 3.1.1 client. The reason codes named here are those of MQTT 5.0;
 * {@link io.gravitee.gateway.reactive.api.context.mqtt.MqttReasonCode} describes what an MQTT 3.1.1 client gets
 * instead.
 * <p>
 * As with every policy, nothing must be executed before the returned {@link Completable} is subscribed.
 *
 * @author GraviteeSource Team
 */
public interface MqttPolicy extends NativePolicy {
    /**
     * Define the actions to perform for a connection before the policy runs in any phase of that connection, for
     * example evaluating an expression once instead of on every packet.
     * <p>
     * It is called after the plan security chain, when the plan, the application and the subscription are known, and
     * before the {@link ExecutionPhase#AUTHENTICATED_CONNECT} chain: on every step of the resolved plan flow and API flow
     * in the phases that run after authentication ({@link ExecutionPhase#AUTHENTICATED_CONNECT}, INTERACT, PUBLISH,
     * SUBSCRIBE), phase by phase, plan flow before API flow. It is called once per step and per connection: a policy
     * placed in several steps is called once for each of them. State that must exist once per connection belongs in the
     * connection attributes, not in a field of the policy, whose instance serves every connection.
     * The {@link ExecutionPhase#ENTRYPOINT_CONNECT} steps, which run before authentication, are not called.
     * <p>
     * An error refuses the connection like a failure of the AUTHENTICATED_CONNECT chain: the client gets CONNACK
     * {@code 0x80} and the gateway never connects to the broker.
     *
     * @param ctx the connection context.
     * @return a {@link Completable} that must complete when all the actions have been performed.
     */
    default Completable onInitialize(final MqttConnectionContext ctx) {
        return Completable.complete();
    }

    /**
     * Define the actions to perform during the {@link ExecutionPhase#AUTHENTICATED_CONNECT} phase, after authentication
     * and before the connection to the broker, in a plan flow or an API flow. This is where a policy covering several
     * phases registers its {@link MqttConnectionHooks}.
     *
     * @param ctx the connect context, allowing to read the connection, refuse it, adjust the CONNACK and register hooks.
     * @return a {@link Completable} that must complete when all the actions have been performed.
     */
    default Completable onAuthenticatedConnect(final MqttConnectContext ctx) {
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
