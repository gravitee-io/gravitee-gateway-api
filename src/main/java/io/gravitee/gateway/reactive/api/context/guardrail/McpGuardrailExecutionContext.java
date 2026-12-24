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
package io.gravitee.gateway.reactive.api.context.guardrail;

import io.gravitee.gateway.reactive.api.context.mcp.McpToolCall;
import io.gravitee.gateway.reactive.api.context.mcp.McpToolResult;
import java.util.Optional;

/**
 * Execution context of a guardrail running for an MCP proxy API, on a {@code tools/call}.
 * <p>
 * On the request phase, the guardrail judges the call before it reaches the MCP server; on the response phase, the
 * result the server answered before it reaches the client. Other MCP methods do not run guardrails.
 *
 * @author GraviteeSource Team
 */
public non-sealed interface McpGuardrailExecutionContext extends GuardrailExecutionContext {
    /**
     * @return the tool call, on both phases.
     */
    McpToolCall toolCall();

    /**
     * @return what the server answered, empty on the request phase.
     */
    Optional<McpToolResult> toolResult();
}
