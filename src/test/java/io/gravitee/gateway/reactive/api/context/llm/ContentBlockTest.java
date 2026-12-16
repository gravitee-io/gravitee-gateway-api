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
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.gravitee.gateway.reactive.api.context.llm.ContentBlock.Modality;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * @author GraviteeSource Team
 */
class ContentBlockTest {

    @Test
    void should_tell_what_the_block_is_and_the_media_type_the_client_stated() {
        var cut = new ContentBlock(Modality.FILE, "application/pdf");

        assertThat(cut.modality()).isEqualTo(Modality.FILE);
        assertThat(cut.mediaType()).isEqualTo("application/pdf");
    }

    @Test
    void should_cover_text_image_audio_video_and_file_and_keep_a_place_for_what_fits_none() {
        assertThat(Modality.values()).containsExactly(
            Modality.TEXT,
            Modality.IMAGE,
            Modality.AUDIO,
            Modality.VIDEO,
            Modality.FILE,
            Modality.OTHER
        );
    }

    @Test
    void should_build_a_text_block_with_no_media_type() {
        assertThat(ContentBlock.text()).isEqualTo(new ContentBlock(Modality.TEXT, null));
    }

    @Test
    void should_build_a_block_of_a_given_modality_with_no_media_type() {
        assertThat(ContentBlock.of(Modality.IMAGE)).isEqualTo(new ContentBlock(Modality.IMAGE, null));
    }

    @Test
    void should_be_text_when_its_modality_is_text() {
        assertThat(ContentBlock.text().isText()).isTrue();
    }

    @ParameterizedTest
    @EnumSource(value = Modality.class, names = "TEXT", mode = EnumSource.Mode.EXCLUDE)
    void should_not_be_text_for_any_other_modality_including_the_one_that_fits_none(Modality modality) {
        assertThat(ContentBlock.of(modality).isText()).isFalse();
    }

    @ParameterizedTest
    @CsvSource(
        delimiter = '|',
        value = {
            "application/pdf                | application/pdf",
            "Application/PDF                | application/pdf",
            "'  image/png  '                | image/png",
            "text/csv; charset=utf-8        | text/csv",
            "audio/wav;codecs=1             | audio/wav",
        }
    )
    void should_keep_the_stated_media_type_as_a_lower_case_type_and_subtype(String stated, String expected) {
        assertThat(new ContentBlock(Modality.FILE, stated).mediaType()).isEqualTo(expected);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = { "", "   ", ";charset=utf-8" })
    void should_report_no_media_type_when_the_client_stated_none(String stated) {
        assertThat(new ContentBlock(Modality.FILE, stated).mediaType()).isNull();
    }

    @Test
    void should_tell_a_pdf_from_another_file() {
        var pdf = new ContentBlock(Modality.FILE, "application/pdf");
        var csv = new ContentBlock(Modality.FILE, "text/csv");

        assertThat(pdf.hasMediaType("application/pdf")).isTrue();
        assertThat(pdf.hasMediaType("APPLICATION/PDF; version=1.7")).as("case and parameters are ignored").isTrue();
        assertThat(csv.hasMediaType("application/pdf")).isFalse();
    }

    @Test
    void should_not_claim_a_media_type_the_client_did_not_state() {
        var cut = ContentBlock.of(Modality.FILE);

        assertThat(cut.hasMediaType("application/pdf")).isFalse();
        assertThat(cut.hasMediaType(null)).isFalse();
    }

    @Test
    void should_tell_the_name_the_client_stated_for_a_file() {
        var cut = new ContentBlock(Modality.FILE, null, "  notes.docx ");

        assertThat(cut.name()).isEqualTo("notes.docx");
        assertThat(cut.mediaType()).isNull();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = { "", "   " })
    void should_report_no_name_when_the_client_stated_none(String stated) {
        assertThat(new ContentBlock(Modality.FILE, "application/pdf", stated).name()).isNull();
    }

    @Test
    void should_have_no_name_unless_one_is_given() {
        assertThat(new ContentBlock(Modality.FILE, "application/pdf").name()).isNull();
        assertThat(ContentBlock.of(Modality.FILE).name()).isNull();
        assertThat(ContentBlock.text().name()).isNull();
    }

    @Test
    void should_reject_a_null_modality_and_point_at_other() {
        assertThatThrownBy(() -> new ContentBlock(null, "image/png"))
            .isInstanceOf(NullPointerException.class)
            .hasMessageContaining("Modality.OTHER");
    }

    @Test
    void should_be_equal_to_a_block_stated_with_another_spelling_of_the_same_media_type() {
        assertThat(new ContentBlock(Modality.IMAGE, "IMAGE/PNG")).isEqualTo(new ContentBlock(Modality.IMAGE, "image/png"));
    }
}
