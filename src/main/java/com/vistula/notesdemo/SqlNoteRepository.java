package com.vistula.notesdemo;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SqlNoteRepository extends JpaRepository<SqlNote, Long> {
}