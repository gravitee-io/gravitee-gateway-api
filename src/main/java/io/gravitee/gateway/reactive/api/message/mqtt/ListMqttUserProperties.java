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

import java.util.Collections;
import java.util.List;

/**
 * The list-based {@link MqttUserProperties}, built by {@link MqttUserProperties#empty()} and
 * {@link MqttUserProperties#of(List)}.
 *
 * @author GraviteeSource Team
 */
final class ListMqttUserProperties implements MqttUserProperties {

    private final List<MqttUserProperty> properties;
    private final boolean readOnly;

    ListMqttUserProperties(List<MqttUserProperty> properties, boolean readOnly) {
        this.properties = properties;
        this.readOnly = readOnly;
    }

    @Override
    public MqttUserProperties readOnly() {
        return readOnly ? this : new ListMqttUserProperties(properties, true);
    }

    @Override
    public boolean isReadOnly() {
        return readOnly;
    }

    @Override
    public List<MqttUserProperty> asList() {
        return Collections.unmodifiableList(properties);
    }

    @Override
    public MqttUserProperties add(String name, String value) {
        checkWritable();
        properties.add(new MqttUserProperty(name, value));
        return this;
    }

    @Override
    public MqttUserProperties remove(String name) {
        checkWritable();
        properties.removeIf(property -> property.name().equals(name));
        return this;
    }

    @Override
    public MqttUserProperties replace(String name, String value) {
        checkWritable();
        MqttUserProperty replacement = new MqttUserProperty(name, value);
        int position = -1;
        for (int i = 0; i < properties.size(); i++) {
            if (properties.get(i).name().equals(name)) {
                position = i;
                break;
            }
        }
        if (position < 0) {
            properties.add(replacement);
        } else {
            properties.removeIf(property -> property.name().equals(name));
            properties.add(position, replacement);
        }
        return this;
    }

    private void checkWritable() {
        if (readOnly) {
            throw new UnsupportedOperationException("These MQTT user properties are read-only");
        }
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof MqttUserProperties other && properties.equals(other.asList());
    }

    @Override
    public int hashCode() {
        return properties.hashCode();
    }

    @Override
    public String toString() {
        return "MqttUserProperties" + properties;
    }
}
