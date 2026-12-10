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
package io.gravitee.gateway.reactive.api.context.mqtt;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

class MqttReasonCodeTest {

    @Test
    void should_define_every_mqtt_5_reason_code_once() {
        assertThat(MqttReasonCode.values()).hasSize(43);
        assertThat(Arrays.stream(MqttReasonCode.values()).map(MqttReasonCode::value)).doesNotHaveDuplicates();
    }

    @ParameterizedTest
    @EnumSource(MqttReasonCode.class)
    void should_find_a_code_from_its_value(MqttReasonCode code) {
        assertThat(MqttReasonCode.fromValue(code.value())).contains(code);
    }

    @ParameterizedTest
    @ValueSource(ints = { 0x03, 0x05, 0x12, 0x7f, 0xa3, 0xff, -1, 256 })
    void should_find_no_code_for_an_undefined_value(int value) {
        assertThat(MqttReasonCode.fromValue(value)).isEmpty();
    }

    @Test
    void should_carry_the_wire_values_used_by_the_gateway() {
        assertThat(MqttReasonCode.SUCCESS.value()).isEqualTo(0x00);
        assertThat(MqttReasonCode.NO_MATCHING_SUBSCRIBERS.value()).isEqualTo(0x10);
        assertThat(MqttReasonCode.CONTINUE_AUTHENTICATION.value()).isEqualTo(0x18);
        assertThat(MqttReasonCode.UNSPECIFIED_ERROR.value()).isEqualTo(0x80);
        assertThat(MqttReasonCode.BAD_USER_NAME_OR_PASSWORD.value()).isEqualTo(0x86);
        assertThat(MqttReasonCode.NOT_AUTHORIZED.value()).isEqualTo(0x87);
        assertThat(MqttReasonCode.SERVER_UNAVAILABLE.value()).isEqualTo(0x88);
        assertThat(MqttReasonCode.SERVER_SHUTTING_DOWN.value()).isEqualTo(0x8b);
        assertThat(MqttReasonCode.BAD_AUTHENTICATION_METHOD.value()).isEqualTo(0x8c);
        assertThat(MqttReasonCode.QUOTA_EXCEEDED.value()).isEqualTo(0x97);
        assertThat(MqttReasonCode.MAXIMUM_CONNECT_TIME.value()).isEqualTo(0xa0);
        assertThat(MqttReasonCode.WILDCARD_SUBSCRIPTIONS_NOT_SUPPORTED.value()).isEqualTo(0xa2);
    }

    @Test
    void should_report_codes_from_0x80_as_errors() {
        assertThat(MqttReasonCode.SUCCESS.isError()).isFalse();
        assertThat(MqttReasonCode.NO_MATCHING_SUBSCRIBERS.isError()).isFalse();
        assertThat(MqttReasonCode.REAUTHENTICATE.isError()).isFalse();
        assertThat(MqttReasonCode.UNSPECIFIED_ERROR.isError()).isTrue();
        assertThat(MqttReasonCode.WILDCARD_SUBSCRIPTIONS_NOT_SUPPORTED.isError()).isTrue();
    }
}
