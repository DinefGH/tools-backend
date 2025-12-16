package com.dinef.toolsbackend.graphql;

import graphql.GraphQLError;
import graphql.GraphqlErrorBuilder;
import graphql.schema.DataFetchingEnvironment;
import org.springframework.graphql.execution.DataFetcherExceptionResolverAdapter;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class GraphQlExceptionHandler extends DataFetcherExceptionResolverAdapter {

    @Override
    protected GraphQLError resolveToSingleError(
            Throwable ex,
            DataFetchingEnvironment env
    ) {

        if (ex instanceof IllegalArgumentException iae) {
            return GraphqlErrorBuilder.newError(env)
                    .message(iae.getMessage())
                    .extensions(Map.of(
                            "code", "NOT_FOUND"))
                    .build();
        }

        return null; // → Default = INTERNAL_ERROR
    }


}
