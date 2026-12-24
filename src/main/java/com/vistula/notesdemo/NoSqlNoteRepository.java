package com.vistula.notesdemo;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface NoSqlNoteRepository extends MongoRepository<NoSqlNote, String> {
}