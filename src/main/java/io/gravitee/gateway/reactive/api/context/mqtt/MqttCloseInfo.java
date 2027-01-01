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

import io.gravitee.gateway.reactive.api.policy.mqtt.MqttConnectionHooks;
import java.util.Optional;

/**
 * Why and by whom a client connection was closed, given to {@link MqttConnectionHooks#onClose(MqttCloseInfo)}.
 *
 * @author GraviteeSource Team
 */
public interface MqttCloseInfo {
    /**
     * @return the side that ended the connection.
     */
    Initiator initiator();

    /**
     * The reason code of the packet that ended the client connection, as sent to or received from the client: the
     * DISCONNECT, or the CONNACK that refused the connection.
     * <p>
     * On MQTT 3.1.1 it is the code an MQTT 5.0 client would have got, which the client did not see: a CONNACK has
     * return codes of its own, and the gateway closes the connection without a DISCONNECT. A DISCONNECT of the client,
     * which has no code, gives {@link MqttReasonCode#SUCCESS}.
     *
     * @return the reason code, or an empty optional when the connection ended without one (network loss).
     */
    Optional<MqttReasonCode> reasonCode();

    /**
     * The side that ended a client connection. Constants may be added later: a {@code switch} on it must keep a
     * {@code default} branch.
     */
    enum Initiator {
        /** The client sent a DISCONNECT or closed its socket. */
        CLIENT,
        /** The gateway closed it: keep-alive, credential revoked or expired, policy, redeploy, shutdown. */
        GATEWAY,
        /** The broker sent a DISCONNECT or closed the upstream connection. */
        BROKER,
    }
}
