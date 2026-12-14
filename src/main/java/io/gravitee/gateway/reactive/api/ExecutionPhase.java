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
package io.gravitee.gateway.reactive.api;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * An execution phase allows knowing in which phase of the whole request processing a given action occurs.
 * The execution phase is mainly useful during the flow and policy chain executions.
 *
 *
 * <pre>
 *                                          ____________________________________________________
 *      ______________       request       |                       GATEWAY                      |      request        ______________
 *     |              |   ------------->   |                                                    |   ------------->   |              |
 *     |  DOWNSTREAM  |                    |  ----------- REQUEST / ASYNC_REQUEST  -----------> |                    |   UPSTREAM   |
 *     |   (client)   |   <-------------   |  <---------- RESPONSE / ASYNC_RESPONSE ----------- |   <-------------   |  (endpoint)  |
 *     |______________|      response      |                                                    |      response      |______________|
 *                                         |____________________________________________________|
 * </pre>
 *
 * @author Jeoffrey HAEYAERT (jeoffrey.haeyaert at graviteesource.com)
 * @author GraviteeSource Team
 */
@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum ExecutionPhase {
    /**
     * This phase represents the actions occurring from the downstream to the upstream in a sync execution context.
     *
     * <pre>
     *                                          ______________________________
     *      ______________                     |            GATEWAY           |                     ______________
     *     |              |      request       |                              |      request       |              |
     *     |  DOWNSTREAM  |   ------------->   |  -------- REQUEST ---------> |   ------------->   |   UPSTREAM   |
     *     |   (client)   |                    |                              |                    |  (endpoint)  |
     *     |______________|                    |______________________________|                    |______________|
     *
     * </pre>
     *
     * For an HTTP request, it represents the policies executed <b>before</b> the endpoint is invoked by the gateway.
     */
    REQUEST("request"),

    /**
     * This phase represents the actions occurring from the downstream to the upstream in an async execution context.
     *
     * <pre>
     *                                          ______________________________
     *      ______________                     |            GATEWAY           |                     ______________
     *     |              |      request       |                              |      request       |              |
     *     |  DOWNSTREAM  |   ------------->   |  ----- MESSAGE_REQUEST ----> |   ------------->   |   UPSTREAM   |
     *     |   (client)   |                    |                              |                    |  (endpoint)  |
     *     |______________|                    |______________________________|                    |______________|
     *
     * </pre>
     */
    MESSAGE_REQUEST("message_request"),

    /**
     * This phase represents the actions occurring from the upstream to the downstream in a message execution context.
     *
     * <pre>
     *                                          ______________________________
     *      ______________                     |            GATEWAY           |                     ______________
     *     |              |      response      |                              |      response      |              |
     *     |  DOWNSTREAM  |   <-------------   |  <------- RESPONSE --------- |   <-------------   |   UPSTREAM   |
     *     |   (client)   |                    |                              |                    |  (endpoint)  |
     *     |______________|                    |______________________________|                    |______________|
     *
     * </pre>
     *
     * For an HTTP request, it represents the policies executed <b>after</b> the endpoint has been invoked by the gateway.
     */
    RESPONSE("response"),

    /**
     * This phase represents the actions occurring from the upstream to the downstream in a message execution context.
     *
     * <pre>
     *                                          ______________________________
     *      ______________                     |            GATEWAY           |                     ______________
     *     |              |      response      |                              |      response      |              |
     *     |  DOWNSTREAM  |   <-------------   |  <---- MESSAGE_RESPONSE----- |   <-------------   |   UPSTREAM   |
     *     |   (client)   |                    |                              |                    |  (endpoint)  |
     *     |______________|                    |______________________________|                    |______________|
     *
     * </pre>
     */
    MESSAGE_RESPONSE("message_response"),

    /**
     * This phase represents the actions occurring when a client connects to the entrypoint, before any authentication or
     * message flow. It is only applicable to Native APIs, in API flows. A refusal closes the connection.
     * <p>
     * The actions occurring once the client is authenticated belong to {@link #AUTHENTICATED_CONNECT}.
     *
     * <pre>
     *                                          ______________________________
     *      ______________                     |            GATEWAY           |
     *     |              |    connection      |                              |
     *     |  DOWNSTREAM  |   ------------->   |  --- ENTRYPOINT_CONNECT ---> |
     *     |   (client)   |                    |                              |
     *     |______________|                    |______________________________|
     *
     * </pre>
     */
    ENTRYPOINT_CONNECT("entrypoint_connect"),

    /**
     * This phase represents the actions occurring once the client is authenticated: after the plan security chain has
     * identified the plan (keyless plans included), and before the gateway connects to the upstream and answers the
     * connection of the client. It is only applicable to Native APIs.
     * <p>
     * It runs in the plan flow, then in the API flow, as {@link #REQUEST} does for HTTP APIs. A refusal is sent to the
     * client in the protocol's answer to the connection, for example an MQTT CONNACK carrying an error reason code.
     *
     * <pre>
     *                                          ______________________________
     *      ______________                     |            GATEWAY           |                     ______________
     *     |              |   authenticated    |                              |                    |              |
     *     |  DOWNSTREAM  |   ------------->   |  -- AUTHENTICATED_CONNECT -> |   ------------->   |   UPSTREAM   |
     *     |   (client)   |     connection     |                              |     connection     |  (endpoint)  |
     *     |______________|                    |______________________________|                    |______________|
     *
     * </pre>
     */
    AUTHENTICATED_CONNECT("authenticated_connect");

    private final String label;

    @Override
    public String toString() {
        return label;
    }
}
