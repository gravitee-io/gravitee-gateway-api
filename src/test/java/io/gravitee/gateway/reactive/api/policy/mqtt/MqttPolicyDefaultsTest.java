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

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import io.gravitee.gateway.reactive.api.context.EntrypointConnectContext;
import io.gravitee.gateway.reactive.api.context.mqtt.MqttAuthContext;
import io.gravitee.gateway.reactive.api.context.mqtt.MqttCloseInfo;
import io.gravitee.gateway.reactive.api.context.mqtt.MqttConnectContext;
import io.gravitee.gateway.reactive.api.context.mqtt.MqttInteractContext;
import io.gravitee.gateway.reactive.api.context.mqtt.MqttMessageExecutionContext;
import io.gravitee.gateway.reactive.api.policy.SecurityToken;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import org.junit.jupiter.api.Test;

class MqttPolicyDefaultsTest {

    private final MqttConnectContext connectContext = mock(MqttConnectContext.class);
    private final MqttInteractContext interactContext = mock(MqttInteractContext.class);
    private final MqttMessageExecutionContext messageContext = mock(MqttMessageExecutionContext.class);

    @Test
    void should_do_nothing_by_default_in_every_phase_of_a_policy() {
        MqttPolicy policy = () -> "test";

        policy.onEntrypointConnect(mock(EntrypointConnectContext.class)).test().assertComplete();
        policy.onConnect(connectContext).test().assertComplete();
        policy.onInteract(interactContext).test().assertComplete();
        policy.onMessageRequest(messageContext).test().assertComplete();
        policy.onMessageResponse(messageContext).test().assertComplete();
        verifyNoInteractions(connectContext, interactContext, messageContext);
    }

    @Test
    void should_refuse_flow_phases_on_a_security_policy() {
        MqttSecurityPolicy policy = new MqttSecurityPolicy() {
            @Override
            public String id() {
                return "test-security";
            }

            @Override
            public Maybe<SecurityToken> extractSecurityToken(MqttAuthContext ctx) {
                return Maybe.empty();
            }

            @Override
            public Single<MqttAuthResult> authenticate(MqttAuthContext ctx) {
                return Single.just(MqttAuthResult.success());
            }
        };

        policy.onConnect(connectContext).test().assertError(UnsupportedOperationException.class);
        policy.onInteract(interactContext).test().assertError(UnsupportedOperationException.class);
        policy.onMessageRequest(messageContext).test().assertError(UnsupportedOperationException.class);
        policy.onMessageResponse(messageContext).test().assertError(UnsupportedOperationException.class);
        policy.onEntrypointConnect(mock(EntrypointConnectContext.class)).test().assertComplete();
    }

    @Test
    void should_do_nothing_by_default_in_every_connection_hook() {
        MqttConnectionHooks hooks = new MqttConnectionHooks() {};
        MqttCloseInfo closeInfo = mock(MqttCloseInfo.class);

        hooks.onInteract(interactContext).test().assertComplete();
        hooks.onMessageRequest(messageContext).test().assertComplete();
        hooks.onMessageResponse(messageContext).test().assertComplete();
        hooks.onClose(closeInfo).test().assertComplete();
        verifyNoInteractions(interactContext, messageContext, closeInfo);
    }
}
