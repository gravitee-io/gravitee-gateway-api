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

import io.gravitee.gateway.reactive.api.context.mqtt.MqttAuthContext;
import io.gravitee.gateway.reactive.api.context.mqtt.MqttConnectContext;
import io.gravitee.gateway.reactive.api.context.mqtt.MqttInteractContext;
import io.gravitee.gateway.reactive.api.context.mqtt.MqttMessageExecutionContext;
import io.gravitee.gateway.reactive.api.policy.SecurityToken;
import io.gravitee.gateway.reactive.api.policy.base.BaseSecurityPolicy;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;

/**
 * {@link MqttSecurityPolicy} is a {@link MqttPolicy} that secures a plan of a Native MQTT API, which can require a
 * subscription. The gateway uses it in the security chain that identifies the plan of a connection:
 * <ul>
 *     <li>{@link #order()}: the priority compared to other security policies;</li>
 *     <li>{@link #requireSubscription()}: whether a valid subscription is required;</li>
 *     <li>{@link #extractSecurityToken(MqttAuthContext)}: the {@link SecurityToken} of the connection, from the
 *     CONNECT password or the enhanced authentication data;</li>
 *     <li>{@link #authenticate(MqttAuthContext)}: the validation of that credential, round by round.</li>
 * </ul>
 * The same methods run when the client re-authenticates ({@link MqttAuthContext#authPhase()}), for the plan of the
 * connection only; the re-authentication must resolve the same subscription and application as the connection (see
 * {@link MqttAuthContext}).
 * <p>
 * The flow phases are not called on a security policy: {@link #onAuthenticatedConnect(MqttConnectContext)},
 * {@link #onInteract(MqttInteractContext)}, {@link #onMessageRequest(MqttMessageExecutionContext)} and
 * {@link #onMessageResponse(MqttMessageExecutionContext)} fail with {@link UnsupportedOperationException}.
 *
 * @author GraviteeSource Team
 */
public interface MqttSecurityPolicy extends MqttPolicy, BaseSecurityPolicy {
    /**
     * Extracts the {@link SecurityToken} from the authentication context. If no relevant token is found, it returns an
     * empty {@link Maybe}: this plan does not apply to the connection and the next security policy is tried. On
     * re-authentication there is no other plan to try: an empty result refuses it like a failure, with a DISCONNECT
     * {@link io.gravitee.gateway.reactive.api.context.mqtt.MqttReasonCode#NOT_AUTHORIZED}.
     * <p>
     * Called on round 1 of an exchange only: the plan chosen there handles the later rounds.
     *
     * @param ctx the authentication context.
     * @return the {@link SecurityToken} found in the context.
     */
    Maybe<SecurityToken> extractSecurityToken(final MqttAuthContext ctx);

    /**
     * Validate the credential of the connection. Called once per authentication round, at CONNECT and on
     * re-authentication, while it returns {@link MqttAuthResult#continueWith(io.gravitee.gateway.api.buffer.Buffer)}.
     *
     * @param ctx the authentication context of the current round.
     * @return the outcome of the round.
     */
    Single<MqttAuthResult> authenticate(final MqttAuthContext ctx);

    @Override
    default Completable onAuthenticatedConnect(final MqttConnectContext ctx) {
        return Completable.error(new UnsupportedOperationException("onAuthenticatedConnect method is not supported by a security policy"));
    }

    @Override
    default Completable onInteract(final MqttInteractContext ctx) {
        return Completable.error(new UnsupportedOperationException("onInteract method is not supported by a security policy"));
    }

    @Override
    default Completable onMessageRequest(final MqttMessageExecutionContext ctx) {
        return Completable.error(new UnsupportedOperationException("onMessageRequest method is not supported by a security policy"));
    }

    @Override
    default Completable onMessageResponse(final MqttMessageExecutionContext ctx) {
        return Completable.error(new UnsupportedOperationException("onMessageResponse method is not supported by a security policy"));
    }
}
