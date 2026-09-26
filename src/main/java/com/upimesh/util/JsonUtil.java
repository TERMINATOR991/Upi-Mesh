package com.upimesh.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.upimesh.model.Transaction;
import com.fasterxml.jackson.core.type.TypeReference;


import java.util.List;

public class JsonUtil {

    private final ObjectMapper objectMapper =
            new ObjectMapper().registerModule(new JavaTimeModule());

    public String toJson(Object object) throws Exception {
        return objectMapper.writeValueAsString(object);
    }

    public Transaction fromJson(String json) throws Exception {
        return objectMapper.readValue(json, Transaction.class);
    }

    public List<Transaction> fromJsonList(String json) throws Exception {

        return objectMapper.readValue(
                json,
                new TypeReference<List<Transaction>>() {}
        );
    }


}