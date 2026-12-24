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
 * A JSON-RPC error answered by an MCP server.
 *
 * @param code the error code.
 * @param message the error message, {@code null} when the server gave none.
 * @param data the additional information of the error, {@code null} when the server gave none.
 * @author GraviteeSource Team
 */
public record McpError(int code, String message, JsonNode data) {}
