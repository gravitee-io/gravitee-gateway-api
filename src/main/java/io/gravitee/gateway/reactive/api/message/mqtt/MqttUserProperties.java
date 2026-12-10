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

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * The MQTT 5.0 User Properties of a packet: an ordered list of {@link MqttUserProperty name/value pairs}.
 * <p>
 * Not a map: the same name may appear more than once, and the order is kept [MQTT 5.0 §3.1.2.11.8, §3.3.2.3.7].
 * <p>
 * An instance is either mutable (the properties of a {@link MqttMessage}) or a read-only view (the CONNECT and will
 * properties): on a read-only view, every mutator throws {@link UnsupportedOperationException}. A read-only view
 * reflects later changes made through the instance it was taken from.
 * <p>
 * Instances are not thread-safe. Two instances are equal when {@link #asList()} returns equal lists, whatever their
 * implementation and whether they are read-only, and the hash code of an instance is {@code asList().hashCode()}, as
 * for {@link java.util.List}: every implementation must follow both rules.
 *
 * @author GraviteeSource Team
 */
public interface MqttUserProperties {
    /**
     * Create an empty, mutable list of properties.
     *
     * @return a new empty instance.
     */
    static MqttUserProperties empty() {
        return new ListMqttUserProperties(new ArrayList<>(), false);
    }

    /**
     * Create a mutable list of properties holding a copy of the given ones, in the same order.
     *
     * @param properties the properties to copy.
     * @return a new instance.
     */
    static MqttUserProperties of(List<MqttUserProperty> properties) {
        Objects.requireNonNull(properties, "properties must not be null");
        List<MqttUserProperty> copy = new ArrayList<>(properties.size());
        properties.forEach(property -> copy.add(Objects.requireNonNull(property, "property must not be null")));
        return new ListMqttUserProperties(copy, false);
    }

    /**
     * A read-only view of these properties.
     *
     * @return a view on which every mutator throws {@link UnsupportedOperationException}.
     */
    MqttUserProperties readOnly();

    /**
     * @return {@code true} if the mutators of this instance throw {@link UnsupportedOperationException}.
     */
    boolean isReadOnly();

    /**
     * Every property, in order.
     *
     * @return an unmodifiable list of the properties.
     */
    List<MqttUserProperty> asList();

    /**
     * The value of the first property carrying that name.
     *
     * @param name the property name.
     * @return the first value, or an empty optional if no property has that name.
     */
    default Optional<String> first(String name) {
        return asList()
            .stream()
            .filter(property -> property.name().equals(name))
            .map(MqttUserProperty::value)
            .findFirst();
    }

    /**
     * Every value carried under that name, in order.
     *
     * @param name the property name.
     * @return the values, empty if no property has that name.
     */
    default List<String> all(String name) {
        return asList()
            .stream()
            .filter(property -> property.name().equals(name))
            .map(MqttUserProperty::value)
            .toList();
    }

    /**
     * @param name the property name.
     * @return {@code true} if at least one property has that name.
     */
    default boolean contains(String name) {
        return asList()
            .stream()
            .anyMatch(property -> property.name().equals(name));
    }

    /**
     * @return the number of properties, duplicates included.
     */
    default int size() {
        return asList().size();
    }

    /**
     * @return {@code true} if there is no property.
     */
    default boolean isEmpty() {
        return asList().isEmpty();
    }

    /**
     * Append a property, keeping any other property of the same name.
     *
     * @param name the property name.
     * @param value the property value.
     * @return this instance, for chained calls.
     */
    MqttUserProperties add(String name, String value);

    /**
     * Remove every property carrying that name.
     *
     * @param name the property name.
     * @return this instance, for chained calls.
     */
    MqttUserProperties remove(String name);

    /**
     * Replace every property carrying that name by a single one, at the position of the first of them. Append it if no
     * property has that name.
     *
     * @param name the property name.
     * @param value the new value.
     * @return this instance, for chained calls.
     */
    MqttUserProperties replace(String name, String value);
}
