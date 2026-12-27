package com.hicc.article.config;

import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import tools.jackson.databind.cfg.CoercionAction;
import tools.jackson.databind.cfg.CoercionInputShape;

// JSON 데이터 변환 규칙 설정
@Configuration
public class JacksonConfig {

    @Bean
    public JsonMapperBuilderCustomizer strictJsonCustomizer() {

        return builder -> builder.withCoercionConfig(
                String.class,
                config -> {
                    config.setCoercion(
                            CoercionInputShape.Integer,
                            CoercionAction.Fail);

                    config.setCoercion(
                            CoercionInputShape.Float,
                            CoercionAction.Fail);

                    config.setCoercion(
                            CoercionInputShape.Boolean,
                            CoercionAction.Fail);
                }
        );
    }
}