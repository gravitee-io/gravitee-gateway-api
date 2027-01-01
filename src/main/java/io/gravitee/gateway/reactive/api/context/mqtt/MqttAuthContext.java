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

import io.gravitee.gateway.api.buffer.Buffer;
import io.gravitee.gateway.reactive.api.policy.mqtt.MqttAuthResult;
import io.gravitee.gateway.reactive.api.policy.mqtt.MqttSecurityPolicy;
import java.time.Instant;
import java.util.Optional;

/**
 * The context given to an {@link MqttSecurityPolicy}, at CONNECT and on re-authentication. It is the only context that
 * carries credentials.
 * <p>
 * Authentication runs in rounds: {@link MqttSecurityPolicy#authenticate(MqttAuthContext)} is called once per round,
 * and a {@link MqttAuthResult#continueWith(Buffer) continue} result makes the gateway send an AUTH packet to the client
 * and call it again with the client's answer in {@link #authenticationData()}.
 * <p>
 * Rounds and re-authentication belong to the enhanced authentication of MQTT 5.0. An MQTT 3.1.1 client, which has no
 * AUTH packet, authenticates once, with the {@link #username() user name} and the {@link #password() password} of its
 * CONNECT: {@link #authenticationMethod()} and {@link #authenticationData()} are empty and {@link #round()} is 1.
 * <p>
 * One exchange (the CONNECT, or one re-authentication) uses the same context, with the same attributes, for all its
 * rounds, so a policy can keep its state between rounds in the attributes. The plan is chosen on round 1: later rounds
 * of the exchange go to the same security policy. A re-authentication is a new exchange that starts again at round 1.
 * <p>
 * A re-authentication runs the security policy of the plan of the connection only. Its context starts from a copy of
 * the attributes of the connection, and its attribute writes are discarded at the end of the exchange: a
 * re-authentication does not refresh the attributes of the connection, only the credential deadline
 * ({@link #credentialExpiresAt(Instant)}).
 * <p>
 * A re-authentication must prove the identity the connection was opened with. When its security token resolves to
 * another subscription or application than the connection's, the gateway refuses it like a failure: DISCONNECT
 * {@link MqttReasonCode#NOT_AUTHORIZED}. So does an empty
 * {@link MqttSecurityPolicy#extractSecurityToken(MqttAuthContext)}, since there is no other plan to try.
 * <p>
 * Errors: an error in {@link MqttSecurityPolicy#extractSecurityToken(MqttAuthContext)} or
 * {@link MqttSecurityPolicy#authenticate(MqttAuthContext)} refuses the connection, without trying the next plan: CONNACK
 * {@link MqttReasonCode#UNSPECIFIED_ERROR} at CONNECT, DISCONNECT on re-authentication.
 *
 * @author GraviteeSource Team
 */
public interface MqttAuthContext extends MqttConnectionContext {
    /**
     * @return whether this is the authentication of the CONNECT or a re-authentication started by the client.
     */
    MqttAuthPhase authPhase();

    /**
     * The Password of the CONNECT packet. Only present during the {@link MqttAuthPhase#CONNECT} phase; the gateway
     * drops it once the exchange ends.
     *
     * @return the password bytes, empty when absent.
     */
    Optional<byte[]> password();

    /**
     * @return the Authentication Method of MQTT 5.0 enhanced authentication (for example {@code OAUTHBEARER}), empty
     * when the client uses none.
     */
    Optional<String> authenticationMethod();

    /**
     * @return the Authentication Data of this round: from the CONNECT packet on the first round, from the client's AUTH
     * packet on later rounds and on re-authentication; empty when absent. The gateway drops it once the exchange ends.
     */
    Optional<Buffer> authenticationData();

    /**
     * @return the round number within the current exchange, starting at 1.
     */
    int round();

    /**
     * Set the instant the credential stops being valid, for example the expiry of a token. The gateway closes the
     * connection with DISCONNECT {@link MqttReasonCode#MAXIMUM_CONNECT_TIME} at that instant, or without a DISCONNECT
     * on MQTT 3.1.1. A successful re-authentication that calls it sets a new deadline; one that does not keeps the
     * previous deadline.
     *
     * @param expiry the instant the connection must end.
     */
    void credentialExpiresAt(Instant expiry);
}
