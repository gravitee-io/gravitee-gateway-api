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
package io.gravitee.gateway.reactive.api.policy.mqtt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.gravitee.gateway.api.buffer.Buffer;
import io.gravitee.gateway.reactive.api.context.mqtt.MqttReasonCode;
import io.gravitee.gateway.reactive.api.policy.mqtt.MqttAuthResult.Continue;
import io.gravitee.gateway.reactive.api.policy.mqtt.MqttAuthResult.Failure;
import io.gravitee.gateway.reactive.api.policy.mqtt.MqttAuthResult.Success;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class MqttAuthResultTest {

    private static final Buffer DATA = Buffer.buffer("server-data");

    @Test
    void should_build_a_success_without_data() {
        assertThat(MqttAuthResult.success()).isEqualTo(new Success(Optional.empty()));
    }

    @Test
    void should_build_a_success_with_final_data() {
        assertThat(MqttAuthResult.success(DATA)).isInstanceOfSatisfying(Success.class, success ->
            assertThat(success.authenticationData()).containsSame(DATA)
        );
    }

    @Test
    void should_read_null_final_data_as_none() {
        assertThat(MqttAuthResult.success(null)).isEqualTo(MqttAuthResult.success());
    }

    @Test
    void should_build_a_continue() {
        assertThat(MqttAuthResult.continueWith(DATA)).isInstanceOfSatisfying(Continue.class, next ->
            assertThat(next.authenticationData()).isSameAs(DATA)
        );
    }

    @Test
    void should_refuse_a_continue_without_data() {
        assertThatThrownBy(() -> MqttAuthResult.continueWith(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void should_build_a_failure_with_a_reason() {
        assertThat(MqttAuthResult.failure(MqttReasonCode.NOT_AUTHORIZED)).isEqualTo(
            new Failure(Optional.of(MqttReasonCode.NOT_AUTHORIZED))
        );
    }

    @Test
    void should_build_a_failure_leaving_the_reason_to_the_gateway() {
        assertThat(MqttAuthResult.failure()).isInstanceOfSatisfying(Failure.class, failure -> assertThat(failure.reasonCode()).isEmpty());
    }

    @Test
    void should_refuse_a_success_built_with_a_null_optional() {
        assertThatThrownBy(() -> new Success(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void should_refuse_a_failure_with_a_null_reason() {
        assertThatThrownBy(() -> MqttAuthResult.failure(null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void should_refuse_a_failure_with_a_success_code() {
        assertThatThrownBy(() -> MqttAuthResult.failure(MqttReasonCode.SUCCESS))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("SUCCESS");
        assertThatThrownBy(() -> MqttAuthResult.failure(MqttReasonCode.CONTINUE_AUTHENTICATION)).isInstanceOf(
            IllegalArgumentException.class
        );
    }

    @Test
    void should_be_handled_exhaustively_by_a_switch() {
        assertThat(describe(MqttAuthResult.success())).isEqualTo("success");
        assertThat(describe(MqttAuthResult.continueWith(DATA))).isEqualTo("continue");
        assertThat(describe(MqttAuthResult.failure(MqttReasonCode.BAD_AUTHENTICATION_METHOD))).isEqualTo("failure 140");
        assertThat(describe(MqttAuthResult.failure())).isEqualTo("failure gateway");
    }

    private static String describe(MqttAuthResult result) {
        // No default branch: this compiles only while the switch covers every permitted result.
        return switch (result) {
            case Success success -> "success";
            case Continue next -> "continue";
            case Failure failure -> "failure " +
            failure
                .reasonCode()
                .map(code -> String.valueOf(code.value()))
                .orElse("gateway");
        };
    }
}
