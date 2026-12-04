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
import static org.mockito.Answers.CALLS_REAL_METHODS;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

import io.gravitee.gateway.reactive.api.context.llm.ContentBlock.Modality;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * @author GraviteeSource Team
 */
class LlmRequestTest {

    private static final ContentBlock PDF = new ContentBlock(Modality.FILE, "application/pdf");
    private static final ContentBlock IMAGE = new ContentBlock(Modality.IMAGE, "image/png");

    private final LlmRequest cut = mock(LlmRequest.class, CALLS_REAL_METHODS);

    @Test
    void should_report_the_blocks_of_every_message_in_order() {
        doReturn(
            List.of(
                new Turn(Role.SYSTEM, "You read invoices.", null, null, List.of(), Map.of(), null),
                new Turn(Role.USER, "What is the total?", null, null, List.of(), Map.of(), List.of(ContentBlock.text(), PDF)),
                new Turn(Role.TOOL, null, "screenshot", "call_1", List.of(), Map.of(), List.of(IMAGE))
            )
        )
            .when(cut)
            .messages();

        assertThat(cut.contentBlocks()).containsExactly(ContentBlock.text(), ContentBlock.text(), PDF, IMAGE);
    }

    @Test
    void should_let_a_consumer_tell_what_the_request_carries() {
        doReturn(List.of(new Turn(Role.USER, "What is the total?", null, null, List.of(), Map.of(), List.of(ContentBlock.text(), PDF))))
            .when(cut)
            .messages();

        assertThat(cut.contentBlocks()).anyMatch(block -> block.hasMediaType("application/pdf"));
        assertThat(cut.contentBlocks()).noneMatch(block -> block.modality() == Modality.IMAGE);
        assertThat(cut.contentBlocks().stream().allMatch(ContentBlock::isText)).as("text is not the whole content").isFalse();
    }

    @Test
    void should_report_text_blocks_only_for_messages_built_without_blocks() {
        doReturn(List.of(new Turn(Role.USER, "hello", null, null, List.of(), Map.of(), null))).when(cut).messages();

        assertThat(cut.contentBlocks()).containsExactly(ContentBlock.text());
    }

    @Test
    void should_report_no_block_for_an_empty_conversation() {
        doReturn(List.of()).when(cut).messages();

        assertThat(cut.contentBlocks()).isEmpty();
    }
}
