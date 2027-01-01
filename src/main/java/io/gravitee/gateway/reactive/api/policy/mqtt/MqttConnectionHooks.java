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

import io.gravitee.gateway.reactive.api.context.mqtt.MqttCloseInfo;
import io.gravitee.gateway.reactive.api.context.mqtt.MqttConnectContext;
import io.gravitee.gateway.reactive.api.context.mqtt.MqttInteractContext;
import io.gravitee.gateway.reactive.api.context.mqtt.MqttMessageExecutionContext;
import io.reactivex.rxjava3.core.Completable;

/**
 * Hooks a policy registers from the AUTHENTICATED_CONNECT phase
 * ({@link MqttConnectContext#registerHooks(MqttConnectionHooks)}) so that one step applies one rule set to every phase of
 * the connection, for example a topic access control list that checks subscriptions, client publishes and broker
 * deliveries.
 * <p>
 * Moments: for each packet of a phase (SUBSCRIBE / UNSUBSCRIBE, client PUBLISH, broker delivery), the {@code before}
 * methods run before the flow chains of the phase and the {@code after} methods run after them, in both directions. A
 * refusal or an error in a {@code before} method ends the packet: the flow chains and the {@code after} methods do not
 * run. A refusal or an error in the flow chains ends it too: the {@code after} methods do not run. A {@code drop()} or a
 * {@code disconnect()} ends the packet the same way. A per-filter
 * {@link io.gravitee.gateway.reactive.api.context.mqtt.MqttSubscriptionRequest#deny deny} does not: the flow chains and
 * the {@code after} methods still run and see the filter's {@code denial()}.
 * <p>
 * The {@code after} methods run before the packet is forwarded (to the broker for SUBSCRIBE / UNSUBSCRIBE and client
 * PUBLISH, to the client for a broker delivery), so they can still refuse it.
 * <p>
 * Order: at each moment, hooks run in registration order, which is the order of the AUTHENTICATED_CONNECT steps (plan
 * flow steps, then API flow steps).
 * <p>
 * Errors: an error in a hook refuses the packet like a policy refusal with
 * {@link io.gravitee.gateway.reactive.api.context.mqtt.MqttReasonCode#UNSPECIFIED_ERROR}: SUBACK / UNSUBACK or PUBACK /
 * PUBREC {@code 0x80}, a client PUBLISH at QoS 0 is dropped, a broker delivery is not delivered. What an MQTT 3.1.1
 * client gets instead is described in {@link io.gravitee.gateway.reactive.api.context.mqtt.MqttReasonCode}.
 * <p>
 * Threading: every call for a connection happens on the event loop of that connection, never on two threads at once,
 * and the messages of one direction are handled in order. A hook may be called again for another packet before the
 * {@link Completable} it returned for the previous one has completed.
 * <p>
 * Only registered hooks are called: a hook that was never registered never gets {@link #onClose(MqttCloseInfo)}.
 *
 * @author GraviteeSource Team
 */
public interface MqttConnectionHooks {
    /**
     * Called on every SUBSCRIBE or UNSUBSCRIBE packet of the connection, before the INTERACT flow chains.
     *
     * @param ctx the INTERACT context of the packet.
     * @return a {@link Completable} that completes when the hook is done.
     */
    default Completable beforeInteract(MqttInteractContext ctx) {
        return Completable.complete();
    }

    /**
     * Called on every SUBSCRIBE or UNSUBSCRIBE packet of the connection, after the INTERACT flow chains and before the
     * packet is sent to the broker.
     *
     * @param ctx the INTERACT context of the packet.
     * @return a {@link Completable} that completes when the hook is done.
     */
    default Completable afterInteract(MqttInteractContext ctx) {
        return Completable.complete();
    }

    /**
     * Called on every PUBLISH the client sends, before the PUBLISH flow chains.
     *
     * @param ctx the message context.
     * @return a {@link Completable} that completes when the hook is done.
     */
    default Completable beforeMessageRequest(MqttMessageExecutionContext ctx) {
        return Completable.complete();
    }

    /**
     * Called on every PUBLISH the client sends, after the PUBLISH flow chains and before the message is sent to the
     * broker.
     *
     * @param ctx the message context.
     * @return a {@link Completable} that completes when the hook is done.
     */
    default Completable afterMessageRequest(MqttMessageExecutionContext ctx) {
        return Completable.complete();
    }

    /**
     * Called on every PUBLISH the broker delivers to the client, before the SUBSCRIBE flow chains.
     *
     * @param ctx the message context.
     * @return a {@link Completable} that completes when the hook is done.
     */
    default Completable beforeMessageResponse(MqttMessageExecutionContext ctx) {
        return Completable.complete();
    }

    /**
     * Called on every PUBLISH the broker delivers to the client, after the SUBSCRIBE flow chains and before the message
     * is delivered to the client.
     *
     * @param ctx the message context.
     * @return a {@link Completable} that completes when the hook is done.
     */
    default Completable afterMessageResponse(MqttMessageExecutionContext ctx) {
        return Completable.complete();
    }

    /**
     * Called exactly once per registered hook when the connection closes, whatever the path: client DISCONNECT, network
     * loss, keep-alive timeout, credential revoked or expired, policy, broker, redeploy. That includes a refusal or an
     * error in the CONNECT after the hook was registered, whether by the step that registered it, by a later
     * AUTHENTICATED_CONNECT step or by the broker when the gateway connects to it. The gateway subscribes to the returned
     * {@link Completable} and logs its error, if any.
     * <p>
     * No other method of the hook is called after it. Packets still in flight when the connection closes are abandoned:
     * their pending hook calls are not awaited.
     *
     * @param info who closed the connection and why.
     * @return a {@link Completable} that completes when the hook is done.
     */
    default Completable onClose(MqttCloseInfo info) {
        return Completable.complete();
    }
}
