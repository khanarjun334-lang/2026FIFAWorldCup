package com.worldcup.dataplatform.openapi;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import org.yaml.snakeyaml.Yaml;

@SpringBootTest
@ActiveProfiles("test")
class OpenApiContractTests {

    private static final Set<String> HTTP_METHODS = Set.of("get", "post", "put", "delete", "patch");

    @Autowired
    private RequestMappingHandlerMapping requestMappingHandlerMapping;

    @Test
    void documentedApiOperationsAreImplemented() throws IOException {
        Set<ApiOperation> documentedOperations = documentedOperations();
        Set<ApiOperation> implementedOperations = implementedOperations();

        assertThat(documentedOperations)
                .isNotEmpty()
                .isSubsetOf(implementedOperations);
    }

    private Set<ApiOperation> documentedOperations() throws IOException {
        Path openApiPath = Path.of("..", "docs", "openapi", "openapi-v1.yaml");
        try (InputStream inputStream = Files.newInputStream(openApiPath)) {
            Map<String, Object> openApi = new Yaml().load(inputStream);
            Map<String, Object> paths = typedMap(openApi.get("paths"));
            return paths.entrySet().stream()
                    .flatMap(pathEntry -> documentedOperations(pathEntry.getKey(), typedMap(pathEntry.getValue())))
                    .collect(Collectors.toSet());
        }
    }

    private Stream<ApiOperation> documentedOperations(String path, Map<String, Object> pathItem) {
        return pathItem.keySet().stream()
                .map(method -> method.toLowerCase(Locale.ROOT))
                .filter(HTTP_METHODS::contains)
                .map(method -> new ApiOperation(method, path));
    }

    private Set<ApiOperation> implementedOperations() {
        return requestMappingHandlerMapping.getHandlerMethods().keySet().stream()
                .flatMap(this::implementedOperations)
                .filter(operation -> operation.path().startsWith("/api/"))
                .collect(Collectors.toSet());
    }

    private Stream<ApiOperation> implementedOperations(RequestMappingInfo mappingInfo) {
        Set<String> paths = mappingInfo.getPathPatternsCondition() == null
                ? mappingInfo.getPatternsCondition().getPatterns()
                : mappingInfo.getPathPatternsCondition().getPatterns().stream()
                        .map(pattern -> pattern.getPatternString())
                        .collect(Collectors.toSet());
        return paths.stream()
                .flatMap(path -> mappingInfo.getMethodsCondition().getMethods().stream()
                        .map(method -> new ApiOperation(method.name().toLowerCase(Locale.ROOT), path)));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> typedMap(Object value) {
        return (Map<String, Object>) value;
    }

    private record ApiOperation(String method, String path) {
    }
}
