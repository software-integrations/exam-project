package dk.ek.delivery.graphql;

import org.springframework.boot.autoconfigure.graphql.GraphQlSourceBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Fails startup when schema.graphqls and the Java model/resolvers do not match.
// Spring Boot already compares the schema to the Java code (SchemaReport) and logs
// the result, but by default it only logs. This turns the same report into an error.
@Configuration
public class SchemaContractCheck {

    @Bean
    GraphQlSourceBuilderCustomizer failOnUnmappedSchemaMappings() {
        return builder -> builder.inspectSchemaMappings(report -> {
            if (report.unmappedFields().isEmpty()
                    && report.unmappedRegistrations().isEmpty()
                    && report.unmappedArguments().isEmpty()) {
                return;
            }
            throw new IllegalStateException("""
                    GraphQL schema and Java code do not match.
                    Unmapped fields: %s
                    Unmapped registrations: %s
                    Unmapped arguments: %s
                    """.formatted(report.unmappedFields(), report.unmappedRegistrations(), report.unmappedArguments()));
        });
    }
}
