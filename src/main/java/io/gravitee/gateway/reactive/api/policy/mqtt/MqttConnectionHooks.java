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
 * Hooks a policy registers from the plan-flow CONNECT ({@link MqttConnectContext#registerHooks(MqttConnectionHooks)})
 * so that one step applies one rule set to every phase of the connection, for example a topic access control list
 * that checks subscriptions, client publishes and broker deliveries.
 * <p>
 * Order: hooks run in registration order, which is the step order of the plan-flow CONNECT. For SUBSCRIBE / UNSUBSCRIBE
 * and client PUBLISH, they run after the flow chains of the phase; for broker deliveries, before them.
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
     * Called on every SUBSCRIBE or UNSUBSCRIBE packet of the connection.
     *
     * @param ctx the INTERACT context of the packet.
     * @return a {@link Completable} that completes when the hook is done.
     */
    default Completable onInteract(MqttInteractContext ctx) {
        return Completable.complete();
    }

    /**
     * Called on every PUBLISH the client sends.
     *
     * @param ctx the message context.
     * @return a {@link Completable} that completes when the hook is done.
     */
    default Completable onMessageRequest(MqttMessageExecutionContext ctx) {
        return Completable.complete();
    }

    /**
     * Called on every PUBLISH the broker delivers to the client.
     *
     * @param ctx the message context.
     * @return a {@link Completable} that completes when the hook is done.
     */
    default Completable onMessageResponse(MqttMessageExecutionContext ctx) {
        return Completable.complete();
    }

    /**
     * Called exactly once per registered hook when the connection closes, whatever the path: client DISCONNECT, network
     * loss, keep-alive timeout, credential revoked or expired, policy, broker, redeploy. That includes a refusal of the
     * CONNECT after the hook was registered, whether by the step that registered it, by a later step of the plan-flow
     * CONNECT or by the broker when the gateway connects to it. The gateway subscribes to the returned
     * {@link Completable} and logs its error, if any.
     *
     * @param info who closed the connection and why.
     * @return a {@link Completable} that completes when the hook is done.
     */
    default Completable onClose(MqttCloseInfo info) {
        return Completable.complete();
    }
}
