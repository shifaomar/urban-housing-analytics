package com.example.cis4900.spring.template.notes.dao;

import com.example.cis4900.spring.template.notes.models.Note;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NotesDao extends CrudRepository<Note, Integer> {

    @Query("SELECT COUNT(*) FROM Note")
    Integer getCount();

    List<Note> findAllByOrderByDueDateAsc();

    List<Note> findAllByOrderByDueDateDesc();

    List<Note> findAllByOrderByProgressAsc();

    List<Note> findAllByOrderByProgressDesc();
}
