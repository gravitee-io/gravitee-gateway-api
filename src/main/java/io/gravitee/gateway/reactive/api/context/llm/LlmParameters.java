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
package io.gravitee.gateway.reactive.api.context.llm;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Vendor-agnostic view over an llm request's parameters.
 * <p>
 * Common parameters are exposed as typed accessors, normalized regardless of the provider's actual wire field
 * names. Anything not covered by a typed accessor remains reachable through {@link #vendorExtras()}.
 *
 * @author GraviteeSource Team
 */
public interface LlmParameters {
    Optional<String> model();

    LlmParameters model(String model);

    /**
     * @return the tool/function definitions made available to the model, in their provider-specific shape.
     */
    List<JsonNode> tools();

    LlmParameters tools(List<JsonNode> tools);

    /**
     * Escape hatch for provider-specific parameters that don't have a normalized accessor.
     *
     * @return a read-write map of the raw, non-normalized parameters.
     */
    Map<String, Object> vendorExtras();

    /**
     * Tells whether this request asks the model to reason before answering.
     * <p>
     * Normalized across providers: OpenAI {@code reasoning} / {@code reasoning_effort}, Anthropic
     * {@code thinking}, Gemini {@code thinkingConfig}. {@code true} for any reasoning configuration that does
     * not turn it off: an effort, a budget (including a dynamic one), a request for a reasoning summary.
     * {@code false} when the request does not mention reasoning <b>or explicitly turns it off</b> (an effort of
     * {@code none}, a {@code disabled} thinking, a thinking budget of {@code 0}): a request that turns reasoning
     * off is not asking for it.
     * <p>
     * This is what the request asks, not what the model will do: a model that reasons by default does so
     * whether or not it is asked. How much reasoning is asked (effort, budget) is not normalized and stays in
     * {@link #vendorExtras()}.
     * <p>
     * Read-only: there is no mutator. The default implementation returns {@code false}, which is what an
     * implementation that does not normalize the reasoning parameters reports.
     *
     * @return {@code true} if the request asks the model to reason.
     */
    default boolean reasoningRequested() {
        return false;
    }

    /**
     * The id of the stored response this request continues, as the client sent it: the
     * {@code previous_response_id} of an OpenAI Responses call.
     * <p>
     * A request that carries one asks the provider to prepend a conversation it stored earlier. Such a request
     * can only be served where that response is stored, and {@link LlmRequest#messages()} is then <b>not</b>
     * everything the model will receive.
     * <p>
     * Empty for every other request, including every request of a client format that has no such notion.
     * Other references to context stored at the provider (an OpenAI {@code conversation} or stored
     * {@code prompt}, a Gemini {@code cachedContent}) are not reported here and stay in
     * {@link #vendorExtras()}.
     * <p>
     * Read-only: there is no mutator. The default implementation returns an empty optional.
     *
     * @return the id of the response this request continues, if any. Never {@code null}.
     */
    default Optional<String> previousResponseId() {
        return Optional.empty();
    }
}
