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

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * @author GraviteeSource Team
 */
class LlmParametersTest {

    private final LlmParameters cut = new LegacyParameters();

    @Test
    void should_not_ask_for_reasoning_by_default() {
        assertThat(cut.reasoningRequested()).isFalse();
    }

    @Test
    void should_continue_no_previous_response_by_default() {
        assertThat(cut.previousResponseId()).isEmpty();
    }

    /**
     * What an implementation compiled against the previous version of the interface looks like: it implements
     * the abstract methods and nothing else.
     */
    private static class LegacyParameters implements LlmParameters {

        @Override
        public Optional<String> model() {
            return Optional.empty();
        }

        @Override
        public LlmParameters model(String model) {
            return this;
        }

        @Override
        public List<JsonNode> tools() {
            return List.of();
        }

        @Override
        public LlmParameters tools(List<JsonNode> tools) {
            return this;
        }

        @Override
        public Map<String, Object> vendorExtras() {
            return Map.of();
        }
    }
}
