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

import java.util.Locale;
import java.util.Objects;

/**
 * One block of the content of a {@link Turn}: a piece of text, an image, an audio clip, a video, a file.
 * <p>
 * Providers send the content of a message as a list of typed blocks. {@link Turn#blocks()} is that list,
 * normalized: one entry per block, in the order the client sent them. It tells what a message is made of
 * without re-parsing the provider's wire body.
 * <p>
 * Deliberately absent from this type:
 * <ul>
 *   <li><b>the payload</b>: neither the text, nor the bytes, nor the url or file id a block is referenced by.
 *       The {@link #name() name} of a file is not its payload: it is what the client called it;
 *       The text of a turn is {@link Turn#content()}. For the rest, a consumer that picks a model or that
 *       decides whether a text-only verdict covers the whole message needs the modality and the media type, and
 *       an API that hands out the payload invites buffering megabytes of base64 per request. The raw body
 *       remains reachable through the http view of {@link LlmRequest} for whoever really needs it;</li>
 *   <li><b>how it was sent</b> (inline, by url, by file id): a wire detail that differs per provider and that
 *       changes nothing to what the model receives;</li>
 *   <li><b>tool calls and tool results</b>: a turn already models them, see {@link Turn#toolCalls()} and
 *       {@link Turn#toolCallId()}. What a tool result <i>contains</i> (text, an image) is made of blocks like
 *       any other content;</li>
 *   <li><b>what it takes to serve it</b> ("vision", "audio input", ...): that is a reading of a block by a
 *       consumer, against a catalog this API knows nothing about.</li>
 * </ul>
 *
 * @param modality what the block is, never {@code null}.
 * @param mediaType the media type the client stated for this block (ex: {@code application/pdf},
 *                  {@code image/png}), as {@code type/subtype} in lower case and without parameters, or
 *                  {@code null} when the client did not state one, which is the common case for text and for
 *                  content referenced by url or by id. It is never guessed from the bytes.
 * @param name the file name the client stated for this block (ex: {@code report.pdf}), trimmed, or {@code null}
 *             when the client did not state one, which is the case for text, and for content sent with no name
 *             or referenced by url or by id. It is never derived from a url. A consumer may read a file's kind
 *             off its extension when no {@link #mediaType()} was stated; that reading is the consumer's, the
 *             name is only what the client wrote.
 *
 * @see Turn#blocks()
 * @author GraviteeSource Team
 */
public record ContentBlock(Modality modality, String mediaType, String name) {
    private static final ContentBlock TEXT = new ContentBlock(Modality.TEXT, null, null);

    public ContentBlock {
        Objects.requireNonNull(modality, "modality must not be null: use Modality.OTHER for a block that fits no other value");
        mediaType = normalized(mediaType);
        name = name == null || name.isBlank() ? null : name.trim();
    }

    /**
     * A block with no stated name.
     *
     * @param modality what the block is.
     * @param mediaType the media type the client stated, or {@code null}.
     */
    public ContentBlock(Modality modality, String mediaType) {
        this(modality, mediaType, null);
    }

    /**
     * @return a block of text, with no stated media type.
     */
    public static ContentBlock text() {
        return TEXT;
    }

    /**
     * @param modality what the block is.
     * @return a block of the given modality, with no stated media type.
     */
    public static ContentBlock of(Modality modality) {
        return new ContentBlock(modality, null, null);
    }

    /**
     * @return {@code true} if this block is text, {@code false} for anything else, which
     *         {@link LlmContextPart#textContent()} does not show.
     */
    public boolean isText() {
        return modality == Modality.TEXT;
    }

    /**
     * Tells whether the client stated the given media type for this block.
     * <p>
     * {@code false} when no media type was stated: a file sent without one is not known to be a pdf.
     *
     * @param mediaType the media type to compare to, case-insensitive, parameters ignored
     *                  (ex: {@code application/pdf}).
     * @return {@code true} if a media type was stated and it is the given one.
     */
    public boolean hasMediaType(String mediaType) {
        return this.mediaType != null && this.mediaType.equals(normalized(mediaType));
    }

    private static String normalized(String mediaType) {
        if (mediaType == null) {
            return null;
        }
        int parameters = mediaType.indexOf(';');
        String essence = (parameters < 0 ? mediaType : mediaType.substring(0, parameters)).trim().toLowerCase(Locale.ROOT);
        return essence.isEmpty() ? null : essence;
    }

    /**
     * What a block is.
     * <p>
     * Classified by the type of block the client used, not by the {@link ContentBlock#mediaType()}: a pdf sent
     * as a file is a {@link #FILE} whose media type is {@code application/pdf}, there is no value per document
     * format.
     */
    public enum Modality {
        /** Text. */
        TEXT,
        /** A picture. */
        IMAGE,
        /** A sound recording. */
        AUDIO,
        /** A moving picture, with or without sound. */
        VIDEO,
        /** A document handed over as a file (pdf, spreadsheet, ...), told apart by its media type. */
        FILE,
        /**
         * A block that fits none of the values above, including a block type a provider shipped after this API
         * was written.
         * <p>
         * A choice of failure direction, the same one {@link LlmPartCriteria.Source#of(Role)} makes: a block
         * that cannot be classified is reported as {@code OTHER} rather than left out, so that it still counts
         * as content that is not text.
         */
        OTHER,
    }
}
