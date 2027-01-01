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

import io.gravitee.gateway.api.buffer.Buffer;
import io.gravitee.gateway.reactive.api.context.mqtt.MqttAuthContext;
import io.gravitee.gateway.reactive.api.context.mqtt.MqttReasonCode;
import java.util.Objects;
import java.util.Optional;

/**
 * The outcome of one authentication round, returned by {@link MqttSecurityPolicy#authenticate(MqttAuthContext)}.
 * <p>
 * Sealed on purpose: the gateway must handle the three outcomes of an MQTT 5.0 authentication exchange, and a
 * challenge-response method (for example SCRAM) fits without another contract:
 * <ul>
 *     <li>{@link Success}: authenticated; the client gets CONNACK {@code 0x00} (or AUTH {@code 0x00} on
 *     re-authentication), with the final Authentication Data if any;</li>
 *     <li>{@link Continue}: the client gets an AUTH {@code 0x18 Continue authentication} packet with the given data,
 *     and {@code authenticate} is called again with the client's answer. Only for a client that uses enhanced
 *     authentication ({@link MqttAuthContext#authenticationMethod()}), never an MQTT 3.1.1 one;</li>
 *     <li>{@link Failure}: refused with the given reason code.</li>
 * </ul>
 * At CONNECT, a failure is sent in the CONNACK (see {@link MqttReasonCode} for MQTT 3.1.1); without a reason code, the
 * gateway picks {@link MqttReasonCode#BAD_USER_NAME_OR_PASSWORD} for a bad credential and
 * {@link MqttReasonCode#NOT_AUTHORIZED} for an invalid subscription. On re-authentication, a failure closes the
 * connection with a DISCONNECT, {@link MqttReasonCode#NOT_AUTHORIZED} by default;
 * {@link MqttReasonCode#BAD_USER_NAME_OR_PASSWORD}, which is not a DISCONNECT code, is sent as
 * {@link MqttReasonCode#NOT_AUTHORIZED}.
 *
 * @author GraviteeSource Team
 */
public sealed interface MqttAuthResult permits MqttAuthResult.Success, MqttAuthResult.Continue, MqttAuthResult.Failure {
    /**
     * @return a success with no final Authentication Data.
     */
    static MqttAuthResult success() {
        return new Success(Optional.empty());
    }

    /**
     * @param finalAuthenticationData the Authentication Data to send with the success, or {@code null} for none.
     * @return a success.
     */
    static MqttAuthResult success(Buffer finalAuthenticationData) {
        return new Success(Optional.ofNullable(finalAuthenticationData));
    }

    /**
     * @param authenticationData the Authentication Data to send to the client in the AUTH packet.
     * @return a request for another round.
     */
    static MqttAuthResult continueWith(Buffer authenticationData) {
        return new Continue(authenticationData);
    }

    /**
     * @return a failure for which the gateway picks the reason code.
     */
    static MqttAuthResult failure() {
        return new Failure(Optional.empty());
    }

    /**
     * @param reason the error reason code to send to the client, for example {@link MqttReasonCode#NOT_AUTHORIZED}.
     * @return a failure.
     * @throws NullPointerException if {@code reason} is {@code null}; use {@link #failure()} to let the gateway pick it.
     * @throws IllegalArgumentException if {@code reason} is not an error code ({@link MqttReasonCode#isError()}).
     * Like any error thrown by {@link MqttSecurityPolicy#authenticate(MqttAuthContext)}, it refuses the connection with
     * {@link MqttReasonCode#UNSPECIFIED_ERROR}.
     */
    static MqttAuthResult failure(MqttReasonCode reason) {
        Objects.requireNonNull(reason, "reason must not be null, use failure() to let the gateway pick it");
        return new Failure(Optional.of(reason));
    }

    /**
     * The client is authenticated.
     *
     * @param authenticationData the final Authentication Data sent with the success, empty for none.
     */
    record Success(Optional<Buffer> authenticationData) implements MqttAuthResult {
        public Success {
            Objects.requireNonNull(authenticationData, "authenticationData must not be null, use Optional.empty()");
        }
    }

    /**
     * Another round is needed.
     *
     * @param authenticationData the Authentication Data sent to the client, never {@code null}.
     */
    record Continue(Buffer authenticationData) implements MqttAuthResult {
        public Continue {
            Objects.requireNonNull(authenticationData, "authenticationData must not be null");
        }
    }

    /**
     * The client is refused.
     * <p>
     * The constructor throws a {@link NullPointerException} when {@code reasonCode} is {@code null} and an
     * {@link IllegalArgumentException} when the code is not an error code ({@link MqttReasonCode#isError()}).
     *
     * @param reasonCode the error reason code sent to the client, empty to let the gateway pick it.
     */
    record Failure(Optional<MqttReasonCode> reasonCode) implements MqttAuthResult {
        public Failure {
            Objects.requireNonNull(reasonCode, "reasonCode must not be null, use Optional.empty()");
            reasonCode.ifPresent(code -> {
                if (!code.isError()) {
                    throw new IllegalArgumentException("A failure needs an error reason code, got " + code);
                }
            });
        }
    }
}
