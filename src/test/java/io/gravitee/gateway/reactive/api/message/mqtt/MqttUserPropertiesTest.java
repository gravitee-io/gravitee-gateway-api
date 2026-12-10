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
package io.gravitee.gateway.reactive.api.message.mqtt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class MqttUserPropertiesTest {

    @Test
    void should_start_empty() {
        MqttUserProperties properties = MqttUserProperties.empty();

        assertThat(properties.isEmpty()).isTrue();
        assertThat(properties.size()).isZero();
        assertThat(properties.isReadOnly()).isFalse();
        assertThat(properties.first("a")).isEmpty();
        assertThat(properties.all("a")).isEmpty();
        assertThat(properties.contains("a")).isFalse();
    }

    @Test
    void should_keep_duplicate_names_in_order() {
        MqttUserProperties properties = MqttUserProperties.empty().add("region", "eu").add("tenant", "t1").add("region", "us");

        assertThat(properties.asList()).containsExactly(
            new MqttUserProperty("region", "eu"),
            new MqttUserProperty("tenant", "t1"),
            new MqttUserProperty("region", "us")
        );
        assertThat(properties.first("region")).contains("eu");
        assertThat(properties.all("region")).containsExactly("eu", "us");
        assertThat(properties.contains("tenant")).isTrue();
        assertThat(properties.contains("missing")).isFalse();
        assertThat(MqttUserProperties.empty().add("a", "1").add("a", "1").all("a")).containsExactly("1", "1");
        assertThat(properties.size()).isEqualTo(3);
    }

    @Test
    void should_remove_every_property_of_a_name() {
        MqttUserProperties properties = MqttUserProperties.empty().add("a", "1").add("b", "2").add("a", "3");

        properties.remove("a");

        assertThat(properties.asList()).containsExactly(new MqttUserProperty("b", "2"));
        properties.remove("missing");
        assertThat(properties.size()).isEqualTo(1);
    }

    @Test
    void should_replace_every_property_of_a_name_at_the_first_position() {
        MqttUserProperties properties = MqttUserProperties.empty().add("x", "0").add("a", "1").add("b", "2").add("a", "3");

        properties.replace("a", "new");

        assertThat(properties.asList()).containsExactly(
            new MqttUserProperty("x", "0"),
            new MqttUserProperty("a", "new"),
            new MqttUserProperty("b", "2")
        );
    }

    @Test
    void should_replace_at_the_first_position_when_it_is_the_head() {
        MqttUserProperties properties = MqttUserProperties.empty().add("a", "1").add("b", "2").add("a", "3");

        properties.replace("a", "new");

        assertThat(properties.asList()).containsExactly(new MqttUserProperty("a", "new"), new MqttUserProperty("b", "2"));
    }

    @Test
    void should_append_on_replace_when_the_name_is_absent() {
        MqttUserProperties properties = MqttUserProperties.empty().add("a", "1");

        properties.replace("b", "2");

        assertThat(properties.asList()).containsExactly(new MqttUserProperty("a", "1"), new MqttUserProperty("b", "2"));
    }

    @Test
    void should_copy_the_given_list() {
        List<MqttUserProperty> source = new ArrayList<>(List.of(new MqttUserProperty("a", "1")));

        MqttUserProperties properties = MqttUserProperties.of(source);
        source.add(new MqttUserProperty("b", "2"));
        properties.add("c", "3");

        assertThat(properties.all("b")).isEmpty();
        assertThat(source).hasSize(2);
        assertThat(properties.asList()).containsExactly(new MqttUserProperty("a", "1"), new MqttUserProperty("c", "3"));
    }

    @Test
    void should_refuse_null_names_values_and_entries() {
        MqttUserProperties properties = MqttUserProperties.empty();
        List<MqttUserProperty> withNull = new ArrayList<>();
        withNull.add(null);

        assertThatThrownBy(() -> properties.add(null, "v")).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> properties.add("n", null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> MqttUserProperties.of(null)).isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> MqttUserProperties.of(withNull)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void should_not_expose_a_mutable_list() {
        MqttUserProperties properties = MqttUserProperties.empty().add("a", "1");

        assertThatThrownBy(() -> properties.asList().add(new MqttUserProperty("b", "2"))).isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void should_refuse_every_mutation_on_a_read_only_view() {
        MqttUserProperties readOnly = MqttUserProperties.empty().add("a", "1").readOnly();

        assertThat(readOnly.isReadOnly()).isTrue();
        assertThatThrownBy(() -> readOnly.add("b", "2")).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> readOnly.remove("a")).isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> readOnly.replace("a", "2")).isInstanceOf(UnsupportedOperationException.class);
        assertThat(readOnly.asList()).containsExactly(new MqttUserProperty("a", "1"));
        assertThat(readOnly.readOnly()).isSameAs(readOnly);
    }

    @Test
    void should_reflect_changes_of_the_source_in_a_read_only_view() {
        MqttUserProperties source = MqttUserProperties.empty();
        MqttUserProperties readOnly = source.readOnly();

        source.add("a", "1");

        assertThat(readOnly.first("a")).contains("1");
    }

    @Test
    void should_compare_by_content_and_order() {
        MqttUserProperties first = MqttUserProperties.empty().add("a", "1").add("b", "2");

        assertThat(first)
            .isEqualTo(MqttUserProperties.empty().add("a", "1").add("b", "2"))
            .isEqualTo(first.readOnly())
            .hasSameHashCodeAs(first.readOnly())
            .isNotEqualTo(MqttUserProperties.empty().add("b", "2").add("a", "1"));
        assertThat(first.toString()).contains("a", "1", "b", "2");
    }

    @Test
    void should_derive_the_lookups_of_another_implementation_and_compare_equal_to_it() {
        List<MqttUserProperty> backing = List.of(new MqttUserProperty("a", "1"), new MqttUserProperty("a", "2"));
        MqttUserProperties other = new ReadOnlyListProperties(backing);

        assertThat(other.first("a")).contains("1");
        assertThat(other.all("a")).containsExactly("1", "2");
        assertThat(other.contains("a")).isTrue();
        assertThat(other.contains("b")).isFalse();
        assertThat(other.size()).isEqualTo(2);
        assertThat(other.isEmpty()).isFalse();
        assertThat(MqttUserProperties.of(backing)).isEqualTo(other).hasSameHashCodeAs(other);
        assertThat(other).isEqualTo(MqttUserProperties.of(backing));
        assertThat(MqttUserProperties.of(backing)).hasSameHashCodeAs(backing);
    }

    private record ReadOnlyListProperties(List<MqttUserProperty> asList) implements MqttUserProperties {
        @Override
        public boolean equals(Object o) {
            return o instanceof MqttUserProperties other && asList.equals(other.asList());
        }

        @Override
        public int hashCode() {
            return asList.hashCode();
        }

        @Override
        public MqttUserProperties readOnly() {
            return this;
        }

        @Override
        public boolean isReadOnly() {
            return true;
        }

        @Override
        public MqttUserProperties add(String name, String value) {
            throw new UnsupportedOperationException();
        }

        @Override
        public MqttUserProperties remove(String name) {
            throw new UnsupportedOperationException();
        }

        @Override
        public MqttUserProperties replace(String name, String value) {
            throw new UnsupportedOperationException();
        }
    }
}
