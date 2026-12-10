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

/**
 * When the security chain runs, see {@link MqttAuthContext#authPhase()}. Constants may be added later: a
 * {@code switch} on it must keep a {@code default} branch.
 *
 * @author GraviteeSource Team
 */
public enum MqttAuthPhase {
    /**
     * The client's CONNECT packet, followed by the AUTH packets of an enhanced authentication exchange if any.
     */
    CONNECT,
    /**
     * A re-authentication the client started with an AUTH packet ({@code 0x19 Re-authenticate}) on an open connection.
     * Traffic keeps flowing while it runs.
     */
    REAUTHENTICATION,
}
