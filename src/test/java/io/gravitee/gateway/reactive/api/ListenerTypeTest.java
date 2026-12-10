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
package io.gravitee.gateway.reactive.api;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ListenerTypeTest {

    @ParameterizedTest
    @EnumSource(ListenerType.class)
    void should_find_every_listener_type_from_its_label(ListenerType type) {
        assertThat(ListenerType.fromLabel(type.getLabel())).isSameAs(type);
    }

    @Test
    void should_find_the_mqtt_listener_type() {
        assertThat(ListenerType.fromLabel("mqtt")).isSameAs(ListenerType.MQTT);
    }

    @Test
    void should_find_nothing_for_an_unknown_or_null_label() {
        assertThat(ListenerType.fromLabel("amqp")).isNull();
        assertThat(ListenerType.fromLabel(null)).isNull();
    }
}
