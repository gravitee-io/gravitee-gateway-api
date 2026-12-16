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

import io.gravitee.gateway.reactive.api.context.llm.ContentBlock.Modality;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * @author GraviteeSource Team
 */
class TurnTest {

    private static final ContentBlock PDF = new ContentBlock(Modality.FILE, "application/pdf");
    private static final ContentBlock IMAGE = new ContentBlock(Modality.IMAGE, "image/png");

    @Nested
    class A_text_turn {

        @Test
        void should_be_the_turn_built_with_its_text_block_and_nothing_else() {
            assertThat(Turn.text(Role.USER, "hello")).isEqualTo(
                new Turn(Role.USER, "hello", null, null, List.of(), Map.of(), List.of(ContentBlock.text()))
            );
        }

        @Test
        void should_carry_no_block_when_it_has_no_content() {
            assertThat(Turn.text(Role.ASSISTANT, null).blocks()).isEmpty();
            assertThat(Turn.text(Role.ASSISTANT, "").blocks()).isEmpty();
        }
    }

    @Nested
    class A_turn_built_without_blocks {

        @Test
        void should_carry_one_text_block_when_it_has_a_content() {
            Turn cut = new Turn(Role.USER, "hello", null, null, List.of(), Map.of(), null);

            assertThat(cut.blocks()).containsExactly(ContentBlock.text());
        }

        @Test
        void should_carry_no_block_when_it_has_no_content() {
            assertThat(new Turn(Role.ASSISTANT, null, null, null, List.of(), Map.of(), null).blocks()).isEmpty();
            assertThat(new Turn(Role.ASSISTANT, "", null, null, List.of(), Map.of(), null).blocks()).isEmpty();
        }

        @Test
        void should_be_equal_to_the_same_turn_built_with_its_text_block() {
            Turn withoutBlocks = new Turn(Role.USER, "hello", null, null, List.of(), Map.of(), null);
            Turn withBlocks = new Turn(Role.USER, "hello", null, null, List.of(), Map.of(), List.of(ContentBlock.text()));

            assertThat(withoutBlocks).isEqualTo(withBlocks);
        }
    }

    @Nested
    class A_turn_built_with_blocks {

        @Test
        void should_carry_them_in_order() {
            Turn cut = new Turn(Role.USER, "What is the total?", null, null, List.of(), Map.of(), List.of(ContentBlock.text(), PDF, IMAGE));

            assertThat(cut.blocks()).containsExactly(ContentBlock.text(), PDF, IMAGE);
        }

        @Test
        void should_carry_a_block_without_any_text() {
            Turn cut = new Turn(Role.USER, null, null, null, List.of(), Map.of(), List.of(IMAGE));

            assertThat(cut.blocks()).containsExactly(IMAGE);
            assertThat(cut.textContent()).as("the text view does not show the image").isEmpty();
        }

        @Test
        void should_keep_an_explicitly_empty_list_of_blocks() {
            Turn cut = new Turn(Role.USER, "hello", null, null, List.of(), Map.of(), List.of());

            assertThat(cut.blocks()).isEmpty();
        }

        @Test
        void should_not_be_affected_by_a_mutation_of_the_given_blocks() {
            var blocks = new ArrayList<>(List.of(ContentBlock.text()));
            Turn cut = new Turn(Role.USER, "hello", null, null, List.of(), Map.of(), blocks);

            blocks.add(IMAGE);

            assertThat(cut.blocks()).containsExactly(ContentBlock.text());
        }

        @Test
        void should_lose_its_non_text_blocks_when_rebuilt_from_its_text_only() {
            Turn original = new Turn(Role.USER, "my card is 4111", null, null, List.of(), Map.of(), List.of(ContentBlock.text(), IMAGE));

            Turn textOnly = new Turn(original.role(), "my card is ****", null, null, List.of(), Map.of(), null);
            Turn rewritten = new Turn(original.role(), "my card is ****", null, null, List.of(), Map.of(), original.blocks());

            assertThat(textOnly.blocks()).containsExactly(ContentBlock.text());
            assertThat(rewritten.blocks()).as("passing the blocks along keeps them").containsExactly(ContentBlock.text(), IMAGE);
        }
    }
}
