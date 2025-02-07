package com.example.cis4900.spring.template.notes;

import com.example.cis4900.spring.template.notes.models.Note;
import java.util.List;

public interface NotesService {
    public String addNote(Note newNote);

    public Note getNote(Integer id);
    
    public String updateNote(Note updatedNote);

    public String deleteNote(Integer id);

    public Iterable<Note> allNotes();

    public Integer count();

    public String updateProgress(Integer id, String progress);

    public List<Note> getNotesSortedByDueDateAsc();
    public List<Note> getNotesSortedByDueDateDesc();
    public List<Note> getNotesSortedByProgressAsc();
    public List<Note> getNotesSortedByProgressDesc();

}
