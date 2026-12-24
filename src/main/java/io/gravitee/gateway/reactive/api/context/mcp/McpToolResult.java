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
import java.util.List;
import java.util.Optional;

/**
 * What the MCP server answered to a {@code tools/call}: a tool result, or a JSON-RPC error.
 * <p>
 * A streamed answer (server-sent events) is read once complete: the result is that of the event answering the call.
 *
 * @author GraviteeSource Team
 */
public interface McpToolResult {
    /**
     * @return the JSON-RPC error the server answered, empty when it answered a result.
     */
    Optional<McpError> error();

    /**
     * The {@code content} items of the result ({@code text}, {@code image}, {@code resource}...), in order.
     * <p>
     * Read-only: mutating the returned items has no effect on the result. Rewrite them through {@link #content(List)}.
     *
     * @return copies of the content items, empty when the server answered an error. Never {@code null}.
     */
    List<JsonNode> content();

    /**
     * Replaces the {@code content} items of the result.
     *
     * @param content the new items, each a JSON object.
     * @throws IllegalStateException if the server answered an error.
     */
    void content(List<JsonNode> content);

    /**
     * @return a copy of the {@code structuredContent} of the result, empty when it has none.
     */
    Optional<JsonNode> structuredContent();

    /**
     * Replaces the {@code structuredContent} of the result.
     *
     * @param structuredContent the new structured content, {@code null} to remove it.
     * @throws IllegalStateException if the server answered an error.
     */
    void structuredContent(JsonNode structuredContent);

    /**
     * @return whether the tool reported that it failed ({@code isError: true}). A JSON-RPC error is not a tool result,
     *         and reads {@code false}: see {@link #error()}.
     */
    boolean isError();
}
