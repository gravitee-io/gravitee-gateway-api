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
package io.gravitee.gateway.reactive.api.context.mcp;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * A {@code tools/call} request as an MCP proxy API forwards it to the MCP server.
 * <p>
 * The tool and the server it routes to are fixed before the flows run: only the arguments can be rewritten.
 *
 * @author GraviteeSource Team
 */
public interface McpToolCall {
    /**
     * @return the JSON-RPC id of the request, a string or a number.
     */
    JsonNode id();

    /**
     * @return the tool as the client named it: its alias or its prefixed name when the API exposes it under one.
     */
    String toolName();

    /**
     * @return the tool as the MCP server knows it, the same as {@link #toolName()} when the API does not rename it.
     */
    String upstreamToolName();

    /**
     * @return the server the call routes to, as the API names it (its endpoint group), or {@code null} when the API
     *         does not tell.
     */
    String server();

    /**
     * The arguments of the call: {@code params.arguments}, or the member the tool is run with when the API reads
     * another one. An empty object when the call has none.
     * <p>
     * Read-only: mutating the returned tree has no effect on the call. Rewrite them through {@link #arguments(JsonNode)}.
     *
     * @return a copy of the arguments of the call. Never {@code null}.
     */
    JsonNode arguments();

    /**
     * Replaces the arguments of the call, in the member they were read from.
     *
     * @param arguments the new arguments, a JSON object.
     * @throws IllegalArgumentException if {@code arguments} is not a JSON object.
     */
    void arguments(JsonNode arguments);
}
